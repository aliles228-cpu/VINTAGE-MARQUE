package com.example.data

import com.example.model.MovieFeature
import com.example.model.TrailerSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

data class LookedUpMovie(
    val title: String,
    val releaseYear: String,
    val genre: String,
    val rating: String,
    val runtime: String,
    val director: String,
    val tagline: String,
    val synopsis: String,
    val posterUrl: String?,
    val trailerUrl: String?,
    val trailerProvider: String = if (!trailerUrl.isNullOrBlank()) "iTunes" else "None"
) {
    val hasPoster: Boolean get() = !posterUrl.isNullOrBlank()
    val hasTrailer: Boolean get() = !trailerUrl.isNullOrBlank()
    val isArchiveTrailer: Boolean get() = trailerProvider == "Archive.org"
}

/**
 * Automatic movie poster and trailer lookup powered by two free, keyless public APIs:
 * 1) iTunes Search API (high-res 600x900 posters + metadata + direct HTTPS .m4v trailers)
 * 2) Internet Archive API (archive.org advanced search + metadata API for direct HTTPS .mp4 trailers)
 *
 * Both sources return direct HTTPS video files playable natively by Media3 ExoPlayer with zero API keys.
 */
class MovieLookupService {
    suspend fun searchMovies(
        rawQuery: String,
        source: TrailerSource = TrailerSource.AUTO,
        maxResults: Int = 8
    ): List<LookedUpMovie> = withContext(Dispatchers.IO) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        // Pull optional 4-digit year hint from end of query (e.g., "Jaws 1975")
        val yearRegex = Regex("""\b(19\d{2}|20\d{2})\b$""")
        val yearMatch = yearRegex.find(trimmed)
        val yearHint = yearMatch?.value
        val cleanQuery = yearMatch?.let { trimmed.removeRange(it.range).trim() }
            ?.takeIf { it.isNotEmpty() } ?: trimmed

        when (source) {
            TrailerSource.ITUNES -> {
                searchItunes(cleanQuery, yearHint, maxResults)
            }

            TrailerSource.ARCHIVE -> {
                val archiveResults = searchArchiveTrailers(cleanQuery, yearHint, maxResults.coerceAtMost(6))
                if (archiveResults.isEmpty()) return@withContext emptyList()
                // Enrich top result with a crisp movie poster from iTunes when available
                val bestItunes = searchItunes(cleanQuery, yearHint, maxResults = 1).firstOrNull()
                if (bestItunes != null && bestItunes.hasPoster) {
                    archiveResults.mapIndexed { idx, item ->
                        if (idx == 0) {
                            item.copy(
                                posterUrl = bestItunes.posterUrl,
                                rating = bestItunes.rating,
                                runtime = bestItunes.runtime,
                                genre = bestItunes.genre,
                                director = if (item.director == "Internet Archive") bestItunes.director else item.director,
                                synopsis = if (item.synopsis.startsWith("Trailer stream")) bestItunes.synopsis else item.synopsis,
                                tagline = bestItunes.tagline
                            )
                        } else {
                            item
                        }
                    }
                } else {
                    archiveResults
                }
            }

            TrailerSource.AUTO -> {
                val itunesResults = searchItunes(cleanQuery, yearHint, maxResults)
                if (itunesResults.isEmpty()) {
                    return@withContext searchArchiveTrailers(cleanQuery, yearHint, maxResults.coerceAtMost(5))
                }

                // Automatically fill missing iTunes trailers using Internet Archive (cap at 2 fallback lookups)
                var archiveLookupsRemaining = 2
                itunesResults.map { item ->
                    if (item.hasTrailer || archiveLookupsRemaining <= 0) {
                        item
                    } else {
                        archiveLookupsRemaining--
                        val fallbackTrailer = findBestArchiveTrailerUrl(
                            title = item.title,
                            year = item.releaseYear.ifBlank { yearHint }
                        )
                        if (fallbackTrailer != null) {
                            item.copy(trailerUrl = fallbackTrailer, trailerProvider = "Archive.org")
                        } else {
                            item
                        }
                    }
                }
            }
        }
    }

    suspend fun findBestMatch(
        rawQuery: String,
        source: TrailerSource = TrailerSource.AUTO
    ): LookedUpMovie? {
        return searchMovies(rawQuery, source = source, maxResults = 1).firstOrNull()
    }

    private fun searchItunes(
        cleanQuery: String,
        yearHint: String?,
        maxResults: Int
    ): List<LookedUpMovie> {
        val encoded = URLEncoder.encode(cleanQuery, StandardCharsets.UTF_8.name())
        val endpoint = "https://itunes.apple.com/search?term=$encoded&country=US&media=all&limit=40"
        val jsonText = fetchUrl(endpoint) ?: return emptyList()
        return parseAndRankItunesMovies(
            jsonText = jsonText,
            cleanQuery = cleanQuery,
            yearHint = yearHint,
            maxResults = maxResults
        )
    }

    private fun findBestArchiveTrailerUrl(title: String, year: String?): String? {
        return searchArchiveTrailers(title, year, maxResults = 1).firstOrNull()?.trailerUrl
    }

    private fun searchArchiveTrailers(
        cleanQuery: String,
        yearHint: String?,
        maxResults: Int
    ): List<LookedUpMovie> {
        val safeQuery = cleanQuery
            .replace(Regex("""["\\():\[\]{}]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (safeQuery.isEmpty()) return emptyList()

        val lucene = "title:($safeQuery) AND (trailer OR preview OR theatrical) AND mediatype:movies"
        val encodedQ = URLEncoder.encode(lucene, StandardCharsets.UTF_8.name())
        val endpoint = "https://archive.org/advancedsearch.php" +
            "?q=$encodedQ" +
            "&fl[]=identifier&fl[]=title&fl[]=year&fl[]=creator&fl[]=description" +
            "&rows=15&page=1&output=json"

        val searchJson = fetchUrl(endpoint) ?: return emptyList()
        val root = try {
            JSONObject(searchJson)
        } catch (_: Exception) {
            return emptyList()
        }
        val docs = root.optJSONObject("response")?.optJSONArray("docs") ?: return emptyList()
        if (docs.length() == 0) return emptyList()

        val queryLower = safeQuery.lowercase(Locale.US)
        val rankedDocs = mutableListOf<Pair<Int, JSONObject>>()

        for (i in 0 until docs.length()) {
            val doc = docs.optJSONObject(i) ?: continue
            val identifier = doc.optString("identifier").trim()
            val title = doc.optString("title").trim()
            if (identifier.isEmpty() || title.isEmpty()) continue
            if (!identifier.matches(Regex("^[A-Za-z0-9._-]+$"))) continue

            val titleLower = title.lowercase(Locale.US)
            val year = doc.optString("year").take(4).filter { it.isDigit() }
            var score = 0
            when {
                titleLower.startsWith(queryLower) -> score += 80
                titleLower.contains(queryLower) -> score += 50
            }
            if (titleLower.contains("theatrical trailer") || titleLower.contains("official trailer")) score += 45
            else if (titleLower.contains("trailer")) score += 30
            else if (titleLower.contains("preview") || titleLower.contains("teaser")) score += 15
            if (yearHint != null && year == yearHint) score += 40
            if (titleLower.contains("full movie") || titleLower.contains("review") || titleLower.contains("reaction")) score -= 60
            if (titleLower.contains("soundtrack") || titleLower.contains("audio")) score -= 50

            rankedDocs += score to doc
        }

        val candidates = rankedDocs
            .sortedByDescending { it.first }
            .take((maxResults * 2).coerceIn(2, 8))

        val results = mutableListOf<LookedUpMovie>()
        for ((_, doc) in candidates) {
            if (results.size >= maxResults) break
            val identifier = doc.optString("identifier").trim()
            val mp4Url = resolveArchiveMp4Url(identifier) ?: continue

            val rawTitle = doc.optString("title").trim().take(120)
            val year = doc.optString("year").take(4).filter { it.isDigit() }
                .ifEmpty { yearHint.orEmpty() }
            val creator = extractStringOrFirst(doc.opt("creator")).ifEmpty { "Internet Archive" }
            val rawDesc = stripHtmlTags(extractStringOrFirst(doc.opt("description"))).trim()
            val synopsis = rawDesc.ifEmpty {
                "Trailer stream sourced from the free public Internet Archive collection."
            }.take(1150)
            val tagline = rawDesc.substringBefore(". ").trim()
                .ifEmpty { "Vintage archive trailer reel at Bijou '77." }
                .take(220)
            val thumbUrl = "https://archive.org/services/img/$identifier".take(800)

            results += LookedUpMovie(
                title = rawTitle,
                releaseYear = year.take(10),
                genre = "Archive Trailer",
                rating = "AR",
                runtime = "Trailer",
                director = creator.take(100),
                tagline = tagline,
                synopsis = synopsis,
                posterUrl = thumbUrl,
                trailerUrl = mp4Url,
                trailerProvider = "Archive.org"
            )
        }
        return results
    }

    private fun resolveArchiveMp4Url(identifier: String): String? {
        val metaJson = fetchUrl("https://archive.org/metadata/$identifier") ?: return null
        val root = try {
            JSONObject(metaJson)
        } catch (_: Exception) {
            return null
        }
        val files = root.optJSONArray("files") ?: return null

        var bestScore = Int.MIN_VALUE
        var bestFileName: String? = null

        for (i in 0 until files.length()) {
            val file = files.optJSONObject(i) ?: continue
            val name = file.optString("name").trim()
            if (!name.endsWith(".mp4", ignoreCase = true)) continue
            if (name.startsWith("__") || name.contains("/._")) continue

            val sizeBytes = file.optString("size").toLongOrNull() ?: 0L
            // Skip suspiciously tiny broken clips or massive full-length downloads (>250 MB)
            if (sizeBytes in 1L..150_000L || sizeBytes > 250_000_000L) continue

            val format = file.optString("format").lowercase(Locale.US)
            val nameLower = name.lowercase(Locale.US)

            var score = 0
            if (nameLower.contains("trailer")) score += 30
            if (format.contains("h.264") || format.contains("mpeg4")) score += 25
            if (nameLower.endsWith(".ia.mp4")) score += 10
            if (nameLower.contains("512kb")) score -= 8 // Prefer sharper streams when available
            if (sizeBytes in 1_000_000L..80_000_000L) score += 15

            if (score > bestScore) {
                bestScore = score
                bestFileName = name
            }
        }

        val chosen = bestFileName ?: return null
        val encodedPath = chosen.split('/').joinToString("/") { segment ->
            URLEncoder.encode(segment, StandardCharsets.UTF_8.name()).replace("+", "%20")
        }
        return "https://archive.org/download/$identifier/$encodedPath".takeIf { it.length <= 800 }
    }

    private fun extractStringOrFirst(value: Any?): String {
        return when (value) {
            is String -> value.trim()
            is JSONArray -> (0 until value.length())
                .mapNotNull { value.optString(it)?.trim()?.takeIf(String::isNotEmpty) }
                .firstOrNull()
                .orEmpty()
            else -> ""
        }
    }

    private fun stripHtmlTags(input: String): String {
        return input
            .replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun fetchUrl(endpoint: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(endpoint)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 9_000
                readTimeout = 10_000
                setRequestProperty("User-Agent", "Bijou77Cinema/1.0 (Android)")
                setRequestProperty("Accept", "application/json")
            }
            if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseAndRankItunesMovies(
        jsonText: String,
        cleanQuery: String,
        yearHint: String?,
        maxResults: Int
    ): List<LookedUpMovie> {
        val root = try {
            JSONObject(jsonText)
        } catch (_: Exception) {
            return emptyList()
        }
        val array = root.optJSONArray("results") ?: return emptyList()
        val queryLower = cleanQuery.lowercase(Locale.US)
        val seenKeys = mutableSetOf<String>()
        val candidates = mutableListOf<Pair<Int, LookedUpMovie>>()

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            if (obj.optString("kind") != "feature-movie") continue

            val title = obj.optString("trackName").trim()
            if (title.isEmpty()) continue

            val releaseDate = obj.optString("releaseDate")
            val releaseYear = releaseDate.take(4).filter { it.isDigit() }
            val dedupeKey = "${title.lowercase(Locale.US)}_$releaseYear"
            if (!seenKeys.add(dedupeKey)) continue

            val rawArt = obj.optString("artworkUrl100").trim()
            val posterUrl = rawArt
                .takeIf { it.startsWith("https://") }
                ?.replace("100x100bb", "600x900bb")
                ?.replace("100x100", "600x900")
                ?.take(800)

            val trailerUrl = obj.optString("previewUrl").trim()
                .takeIf { it.startsWith("https://") }
                ?.take(800)

            val director = obj.optString("artistName").trim().ifEmpty { "Unknown Director" }
            val genre = obj.optString("primaryGenreName").trim().ifEmpty { "Feature Film" }
            val rating = obj.optString("contentAdvisoryRating").trim().ifEmpty { "NR" }
            val timeMs = obj.optLong("trackTimeMillis", 0L)
            val runtime = if (timeMs > 60_000L) "${(timeMs / 60_000L)} min" else "Feature"

            val longDesc = obj.optString("longDescription").trim()
            val shortDesc = obj.optString("shortDescription").trim()
            val synopsis = (longDesc.ifEmpty { shortDesc }).ifEmpty {
                "Added to your Bijou '77 custom marquee lineup."
            }.take(1150)

            val tagline = shortDesc
                .ifEmpty { longDesc.substringBefore(". ").trim() }
                .ifEmpty { "Special feature presentation at Bijou '77." }
                .take(220)

            val titleLower = title.lowercase(Locale.US)
            var score = 0
            when {
                titleLower == queryLower -> score += 120
                titleLower.startsWith(queryLower) -> score += 75
                titleLower.contains(queryLower) -> score += 45
            }
            if (yearHint != null && releaseYear == yearHint) score += 60
            if (trailerUrl != null) score += 35
            if (posterUrl != null) score += 20
            if (longDesc.isNotEmpty()) score += 5

            candidates += score to LookedUpMovie(
                title = title.take(120),
                releaseYear = releaseYear.take(10),
                genre = genre.take(50),
                rating = rating.take(20),
                runtime = runtime.take(24),
                director = director.take(100),
                tagline = tagline,
                synopsis = synopsis,
                posterUrl = posterUrl,
                trailerUrl = trailerUrl,
                trailerProvider = if (trailerUrl != null) "iTunes" else "None"
            )
        }

        return candidates
            .sortedByDescending { it.first }
            .take(maxResults)
            .map { it.second }
    }
}

fun parseBulkMovieTitles(rawInput: String): List<String> {
    return rawInput
        .split('\n', ';', ',')
        .map { it.trim().trimStart('-', '*', '•', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '.', ')').trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase(Locale.US) }
        .take(20)
}

fun LookedUpMovie.toPreviewFeature(indexLabel: Int): MovieFeature {
    return MovieFeature(
        id = "preview_${title.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_")}",
        title = title.uppercase(Locale.US),
        releaseYear = releaseYear,
        retroEditionLabel = "MARQUEE LOOKUP",
        genre = genre,
        rating = rating,
        runtime = runtime,
        director = director,
        cast = emptyList(),
        tagline = tagline,
        synopsis = synopsis,
        showtimes = listOf("7:00 PM", "9:15 PM"),
        posterRes = null,
        posterUrl = posterUrl,
        trailerUrl = trailerUrl,
        marqueeBlurb = "NOW SHOWING ★ ${title.uppercase(Locale.US)} ★ ",
        reelCode = "LIST %02d".format(indexLabel)
    )
}

package com.example.data

import com.example.model.MovieFeature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
    val trailerUrl: String?
) {
    val hasPoster: Boolean get() = !posterUrl.isNullOrBlank()
    val hasTrailer: Boolean get() = !trailerUrl.isNullOrBlank()
}

/**
 * Automatic movie poster and trailer lookup powered by the keyless public iTunes Search API.
 * Uses media=all filtered to feature-movie records, upgrades artwork URLs to 600x900 posters,
 * and extracts direct HTTPS trailer preview streams playable by Media3 ExoPlayer.
 */
class MovieLookupService {
    suspend fun searchMovies(rawQuery: String, maxResults: Int = 8): List<LookedUpMovie> =
        withContext(Dispatchers.IO) {
            val trimmed = rawQuery.trim()
            if (trimmed.isEmpty()) return@withContext emptyList()

            // Pull optional 4-digit year hint from end of query (e.g., "Jaws 1975")
            val yearRegex = Regex("""\b(19\d{2}|20\d{2})\b$""")
            val yearMatch = yearRegex.find(trimmed)
            val yearHint = yearMatch?.value
            val cleanQuery = yearMatch?.let { trimmed.removeRange(it.range).trim() }
                ?.takeIf { it.isNotEmpty() } ?: trimmed

            val encoded = URLEncoder.encode(cleanQuery, StandardCharsets.UTF_8.name())
            val endpoint =
                "https://itunes.apple.com/search?term=$encoded&country=US&media=all&limit=40"

            val jsonText = fetchUrl(endpoint) ?: return@withContext emptyList()
            parseAndRankMovies(
                jsonText = jsonText,
                cleanQuery = cleanQuery,
                yearHint = yearHint,
                maxResults = maxResults
            )
        }

    suspend fun findBestMatch(rawQuery: String): LookedUpMovie? {
        return searchMovies(rawQuery, maxResults = 1).firstOrNull()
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

    private fun parseAndRankMovies(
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
                trailerUrl = trailerUrl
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

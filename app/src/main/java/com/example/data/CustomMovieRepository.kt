package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.model.MovieFeature
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class CustomMovieDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val releaseYear: String = "",
    val retroEditionLabel: String = "CUSTOM SHOWCASE",
    val genre: String = "Feature Film",
    val rating: String = "NR",
    val runtime: String = "Feature",
    val director: String = "Unknown Director",
    val tagline: String = "",
    val synopsis: String = "",
    val posterUrl: String? = null,
    val trailerUrl: String? = null,
    val reelCode: String = "LIST 01",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toMovieFeature(): MovieFeature {
        val displayTitle = title.uppercase(Locale.US)
        val edition = retroEditionLabel.ifBlank { "CUSTOM SHOWCASE" }
        val yearPart = if (releaseYear.isNotBlank()) " ($releaseYear)" else ""
        return MovieFeature(
            id = "custom_$id",
            firestoreDocId = id,
            title = displayTitle,
            releaseYear = releaseYear,
            retroEditionLabel = edition,
            genre = genre,
            rating = rating,
            runtime = runtime,
            director = director,
            cast = emptyList(),
            tagline = tagline.ifBlank { "Hand-picked for your Bijou '77 marquee." },
            synopsis = synopsis.ifBlank { "Saved in your personal Bijou '77 movie lineup." },
            showtimes = listOf("7:00 PM", "8:45 PM", "10:30 PM"),
            posterRes = null,
            posterUrl = posterUrl?.takeIf { it.startsWith("https://") },
            trailerUrl = trailerUrl?.takeIf { it.startsWith("https://") },
            fallbackTrailerUrl = null,
            marqueeBlurb = "NOW SHOWING ★ $displayTitle$yearPart ★ $edition ★ BIJOU '77 ★ ",
            reelCode = reelCode,
            isUserSaved = true
        )
    }
}

class CustomMovieRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google to manage your movie list.")
        }
        return uid
    }

    fun observeCustomMovies(userId: String): Flow<List<MovieFeature>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/customMovies"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("customMovies")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomMovieDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toMovieFeature() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addLookedUpMovie(movie: LookedUpMovie, reelNumber: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customMovies"
        return try {
            val uid = requireUserId()
            val safeTitle = movie.title.trim().take(120)
            require(safeTitle.isNotEmpty()) { "Movie title must not be empty" }

            val docRef = db.collection("users").document(uid).collection("customMovies").document()
            docPath = docRef.path

            val safePoster = movie.posterUrl?.trim()?.takeIf { it.startsWith("https://") }?.take(800)
            val safeTrailer = movie.trailerUrl?.trim()?.takeIf { it.startsWith("https://") }?.take(800)

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to safeTitle,
                "releaseYear" to movie.releaseYear.trim().take(10),
                "retroEditionLabel" to if (safeTrailer != null) "CUSTOM MARQUEE REEL" else "POSTER SHOWCASE",
                "genre" to movie.genre.trim().ifEmpty { "Feature Film" }.take(50),
                "rating" to movie.rating.trim().ifEmpty { "NR" }.take(20),
                "runtime" to movie.runtime.trim().ifEmpty { "Feature" }.take(24),
                "director" to movie.director.trim().ifEmpty { "Unknown Director" }.take(100),
                "tagline" to movie.tagline.trim().take(240),
                "synopsis" to movie.synopsis.trim().take(1200),
                "posterUrl" to safePoster,
                "trailerUrl" to safeTrailer,
                "reelCode" to "LIST %02d".format(reelNumber.coerceIn(1, 999)),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMovie(firestoreDocId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customMovies/$firestoreDocId"
        return try {
            val uid = requireUserId()
            require(firestoreDocId.isNotBlank()) { "Movie ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("customMovies").document(firestoreDocId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}

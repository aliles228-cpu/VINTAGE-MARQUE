package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CustomMovieRepository
import com.example.data.LookedUpMovie
import com.example.data.MovieLookupService
import com.example.data.parseBulkMovieTitles
import com.example.model.MarqueeSpeed
import com.example.model.MovieFeature
import com.example.model.RetroFilter
import com.example.model.TrailerSource
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

enum class PlaybackPhase {
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR,
    NO_TRAILER
}

enum class BulkLookupStatus {
    PENDING,
    LOOKING_UP,
    ADDED,
    DUPLICATE,
    NOT_FOUND,
    SAVE_ERROR
}

data class BulkLookupEntry(
    val queryTitle: String,
    val matchedTitle: String? = null,
    val hasPoster: Boolean = false,
    val hasTrailer: Boolean = false,
    val status: BulkLookupStatus = BulkLookupStatus.PENDING
)

data class BijouUiState(
    val customMovies: List<MovieFeature> = emptyList(),
    val selectedMovieId: String = "",
    val isPlayingRequested: Boolean = false,
    val isMuted: Boolean = true,
    val playbackPhase: PlaybackPhase = PlaybackPhase.NO_TRAILER,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val activeFilter: RetroFilter = RetroFilter.KODACHROME_74,
    val marqueeSpeed: MarqueeSpeed = MarqueeSpeed.CRUISE,
    val isFullscreenTheater: Boolean = false,
    val showTicketInfoSheet: Boolean = false,
    val showListBuilderDialog: Boolean = false,
    val searchQuery: String = "",
    val searchSource: TrailerSource = TrailerSource.AUTO,
    val isSearching: Boolean = false,
    val searchResults: List<LookedUpMovie> = emptyList(),
    val searchMessage: String? = null,
    val bulkInput: String = "",
    val isBulkRunning: Boolean = false,
    val bulkProgress: List<BulkLookupEntry> = emptyList(),
    val savedError: String? = null,
    val isLoadingSavedList: Boolean = true,
    val replayToken: Int = 0
) {
    val movies: List<MovieFeature>
        get() = customMovies

    val selectedIndex: Int
        get() = if (movies.isEmpty()) -1 else movies.indexOfFirst { it.id == selectedMovieId }.takeIf { it >= 0 } ?: 0

    val selectedMovie: MovieFeature?
        get() = movies.getOrNull(selectedIndex)

    val savedTitleKeys: Set<String>
        get() = customMovies.map { "${it.title.lowercase(Locale.US)}_${it.releaseYear}" }.toSet()

    val combinedMarqueeLine: String
        get() {
            val movie = selectedMovie ?: return "★ BIJOU '77 ★ YOUR MARQUEE IS READY ★ TAP MY LIST TO ADD MOVIES, POSTERS & TRAILERS ★ ADMIT ONE • "
            return buildString {
                append("★ BIJOU '77 ★ ")
                append(movie.marqueeBlurb)
                append("DIRECTED BY ")
                append(movie.director.uppercase(Locale.US))
                append(" • SHOWTIMES ")
                append(movie.showtimes.joinToString(" / "))
                append(" • ")
                append(movie.tagline.uppercase(Locale.US))
                append(" • ")
            }
        }
}

class BijouViewModel(
    private val userId: String,
    private val repository: CustomMovieRepository,
    private val lookupService: MovieLookupService = MovieLookupService()
) : ViewModel() {
    private val _uiState = MutableStateFlow(BijouUiState())
    val uiState: StateFlow<BijouUiState> = _uiState.asStateFlow()

    init {
        observeUserMovies()
    }

    private fun observeUserMovies() {
        viewModelScope.launch {
            repository.observeCustomMovies(userId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    _uiState.update {
                        it.copy(
                            isLoadingSavedList = false,
                            savedError = rootError.localizedMessage ?: "Failed to sync saved movie list."
                        )
                    }
                }
                .collect { saved ->
                    _uiState.update { state ->
                        val resolvedMovie = saved.firstOrNull { it.id == state.selectedMovieId }
                            ?: saved.firstOrNull()
                        val resolvedId = resolvedMovie?.id ?: ""
                        val selectionChanged = resolvedId != state.selectedMovieId
                        state.copy(
                            customMovies = saved,
                            selectedMovieId = resolvedId,
                            isPlayingRequested = if (selectionChanged) {
                                resolvedMovie?.hasTrailer == true
                            } else {
                                state.isPlayingRequested
                            },
                            playbackPhase = when {
                                resolvedMovie == null -> PlaybackPhase.NO_TRAILER
                                selectionChanged -> if (resolvedMovie.hasTrailer) {
                                    PlaybackPhase.BUFFERING
                                } else {
                                    PlaybackPhase.NO_TRAILER
                                }
                                else -> state.playbackPhase
                            },
                            positionMs = if (selectionChanged) 0L else state.positionMs,
                            durationMs = if (selectionChanged) 0L else state.durationMs,
                            showTicketInfoSheet = if (resolvedMovie == null) false else state.showTicketInfoSheet,
                            isLoadingSavedList = false,
                            savedError = null
                        )
                    }
                }
        }
    }

    fun selectMovie(index: Int) {
        val list = _uiState.value.movies
        if (list.isEmpty()) return
        val wrapped = ((index % list.size) + list.size) % list.size
        selectMovieById(list[wrapped].id)
    }

    fun selectMovieById(movieId: String) {
        _uiState.update { state ->
            val target = state.customMovies.firstOrNull { it.id == movieId }
                ?: return@update state
            if (state.selectedMovieId == target.id) return@update state
            state.copy(
                selectedMovieId = target.id,
                isPlayingRequested = target.hasTrailer,
                playbackPhase = if (target.hasTrailer) PlaybackPhase.BUFFERING else PlaybackPhase.NO_TRAILER,
                positionMs = 0L,
                durationMs = 0L
            )
        }
    }

    fun selectNextMovie() {
        val state = _uiState.value
        if (state.movies.isEmpty()) return
        selectMovie(state.selectedIndex + 1)
    }

    fun selectPreviousMovie() {
        val state = _uiState.value
        if (state.movies.isEmpty()) return
        selectMovie(state.selectedIndex - 1)
    }

    fun togglePlayPause() {
        _uiState.update { state ->
            val movie = state.selectedMovie ?: return@update state
            if (!movie.hasTrailer) return@update state
            if (state.playbackPhase == PlaybackPhase.ERROR) {
                state.copy(
                    isPlayingRequested = true,
                    playbackPhase = PlaybackPhase.BUFFERING,
                    replayToken = state.replayToken + 1
                )
            } else {
                state.copy(isPlayingRequested = !state.isPlayingRequested)
            }
        }
    }

    fun retryPlayback() {
        _uiState.update { state ->
            val movie = state.selectedMovie ?: return@update state
            if (!movie.hasTrailer) return@update state
            state.copy(
                isPlayingRequested = true,
                playbackPhase = PlaybackPhase.BUFFERING,
                replayToken = state.replayToken + 1
            )
        }
    }

    fun replayFromStart() {
        _uiState.update { state ->
            val movie = state.selectedMovie ?: return@update state
            state.copy(
                isPlayingRequested = movie.hasTrailer,
                playbackPhase = if (movie.hasTrailer) PlaybackPhase.BUFFERING else PlaybackPhase.NO_TRAILER,
                positionMs = 0L,
                showTicketInfoSheet = false,
                replayToken = state.replayToken + 1
            )
        }
    }

    fun toggleMute() = _uiState.update { it.copy(isMuted = !it.isMuted) }

    fun cycleRetroFilter() = _uiState.update { it.copy(activeFilter = it.activeFilter.next()) }

    fun cycleMarqueeSpeed() = _uiState.update { it.copy(marqueeSpeed = it.marqueeSpeed.next()) }

    fun toggleFullscreenTheater() = _uiState.update { it.copy(isFullscreenTheater = !it.isFullscreenTheater) }

    fun exitFullscreenTheater() = _uiState.update { it.copy(isFullscreenTheater = false) }

    fun showTicketInfo() = _uiState.update {
        if (it.selectedMovie == null) it else it.copy(showTicketInfoSheet = true)
    }

    fun dismissTicketInfo() = _uiState.update { it.copy(showTicketInfoSheet = false) }

    fun openListBuilder() = _uiState.update { it.copy(showListBuilderDialog = true, searchMessage = null) }

    fun dismissListBuilder() = _uiState.update { it.copy(showListBuilderDialog = false) }

    fun updateSearchQuery(value: String) = _uiState.update { it.copy(searchQuery = value) }

    fun setSearchSource(source: TrailerSource) = _uiState.update { state ->
        state.copy(
            searchSource = source,
            searchMessage = null
        )
    }

    fun updateBulkInput(value: String) = _uiState.update { it.copy(bulkInput = value) }

    fun searchMovies() {
        val state = _uiState.value
        val query = state.searchQuery.trim()
        if (query.isEmpty()) return
        val activeSource = state.searchSource
        _uiState.update { it.copy(isSearching = true, searchMessage = null, searchResults = emptyList()) }
        viewModelScope.launch {
            try {
                val results = lookupService.searchMovies(query, source = activeSource, maxResults = 8)
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        searchResults = results,
                        searchMessage = if (results.isEmpty()) {
                            if (activeSource == TrailerSource.ARCHIVE) {
                                "No matching MP4 trailers found on Archive.org. Try AUTO or iTunes."
                            } else {
                                "No matching feature films found. Try a shorter title."
                            }
                        } else {
                            null
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        searchMessage = "Lookup failed — check your internet connection."
                    )
                }
            }
        }
    }

    fun addSingleLookedUpMovie(movie: LookedUpMovie) {
        val key = "${movie.title.lowercase(Locale.US)}_${movie.releaseYear}"
        if (key in _uiState.value.savedTitleKeys) return
        val nextNum = _uiState.value.customMovies.size + 1
        viewModelScope.launch {
            val result = repository.addLookedUpMovie(movie, nextNum)
            if (result.isFailure) {
                _uiState.update {
                    it.copy(savedError = result.exceptionOrNull()?.localizedMessage ?: "Could not save movie.")
                }
            } else {
                _uiState.update { it.copy(savedError = null) }
            }
        }
    }

    fun runBulkLookupAndAdd() {
        val titles = parseBulkMovieTitles(_uiState.value.bulkInput)
        if (titles.isEmpty() || _uiState.value.isBulkRunning) return

        val initial = titles.map { BulkLookupEntry(queryTitle = it) }
        _uiState.update {
            it.copy(
                isBulkRunning = true,
                bulkProgress = initial,
                savedError = null
            )
        }

        val activeSource = _uiState.value.searchSource
        viewModelScope.launch {
            val runningKeys = _uiState.value.savedTitleKeys.toMutableSet()
            var nextReelNum = _uiState.value.customMovies.size + 1
            var addedCount = 0

            titles.forEachIndexed { idx, queryTitle ->
                updateBulkEntry(idx) { it.copy(status = BulkLookupStatus.LOOKING_UP) }
                val match = try {
                    lookupService.findBestMatch(queryTitle, source = activeSource)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }

                if (match == null) {
                    updateBulkEntry(idx) { it.copy(status = BulkLookupStatus.NOT_FOUND) }
                    return@forEachIndexed
                }

                val key = "${match.title.lowercase(Locale.US)}_${match.releaseYear}"
                if (!runningKeys.add(key)) {
                    updateBulkEntry(idx) {
                        it.copy(
                            matchedTitle = match.title,
                            hasPoster = match.hasPoster,
                            hasTrailer = match.hasTrailer,
                            status = BulkLookupStatus.DUPLICATE
                        )
                    }
                    return@forEachIndexed
                }

                val saveResult = repository.addLookedUpMovie(match, nextReelNum)
                if (saveResult.isSuccess) {
                    nextReelNum++
                    addedCount++
                    updateBulkEntry(idx) {
                        it.copy(
                            matchedTitle = match.title,
                            hasPoster = match.hasPoster,
                            hasTrailer = match.hasTrailer,
                            status = BulkLookupStatus.ADDED
                        )
                    }
                } else {
                    updateBulkEntry(idx) {
                        it.copy(
                            matchedTitle = match.title,
                            hasPoster = match.hasPoster,
                            hasTrailer = match.hasTrailer,
                            status = BulkLookupStatus.SAVE_ERROR
                        )
                    }
                }
            }

            _uiState.update {
                it.copy(
                    isBulkRunning = false,
                    bulkInput = if (addedCount > 0) "" else it.bulkInput
                )
            }
        }
    }

    private fun updateBulkEntry(index: Int, transform: (BulkLookupEntry) -> BulkLookupEntry) {
        _uiState.update { state ->
            if (index !in state.bulkProgress.indices) return@update state
            val updated = state.bulkProgress.toMutableList()
            updated[index] = transform(updated[index])
            state.copy(bulkProgress = updated)
        }
    }

    fun deleteCustomMovie(movie: MovieFeature) {
        val docId = movie.firestoreDocId ?: return
        viewModelScope.launch {
            val result = repository.deleteMovie(docId)
            if (result.isFailure) {
                _uiState.update {
                    it.copy(savedError = result.exceptionOrNull()?.localizedMessage ?: "Could not delete movie.")
                }
            }
        }
    }

    fun updatePlaybackPhase(phase: PlaybackPhase) = _uiState.update { it.copy(playbackPhase = phase) }

    fun updateProgress(positionMs: Long, durationMs: Long) {
        _uiState.update {
            it.copy(
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L)
            )
        }
    }
}

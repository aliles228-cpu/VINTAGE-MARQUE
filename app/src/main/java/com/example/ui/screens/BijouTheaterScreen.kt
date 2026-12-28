package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.R
import com.example.ui.components.MovieListBuilderDialog
import com.example.ui.components.PosterGallerySection
import com.example.ui.components.TicketStubInfoDialog
import com.example.ui.components.TrailerMarqueeWrap
import com.example.ui.components.TrailerProjectionStage
import com.example.ui.components.VintageMarqueeFrame
import com.example.ui.state.BijouViewModel
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.MarqueeAmber
import com.example.ui.theme.SepiaText
import com.example.ui.theme.TungstenBulbGlow
import com.example.ui.theme.VelvetEspresso

@Composable
fun BijouTheaterScreen(
    viewModel: BijouViewModel,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(
        enabled = state.showListBuilderDialog || state.showTicketInfoSheet || state.isFullscreenTheater
    ) {
        when {
            state.showListBuilderDialog -> viewModel.dismissListBuilder()
            state.showTicketInfoSheet -> viewModel.dismissTicketInfo()
            else -> viewModel.exitFullscreenTheater()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(VelvetEspresso)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .onPreviewKeyEvent { keyEvent ->
                if (state.showListBuilderDialog || keyEvent.type != KeyEventType.KeyDown) {
                    return@onPreviewKeyEvent false
                }
                when (keyEvent.key) {
                    Key.MediaPlayPause, Key.Spacebar -> {
                        viewModel.togglePlayPause()
                        true
                    }
                    Key.MediaNext, Key.ChannelUp -> {
                        viewModel.selectNextMovie()
                        true
                    }
                    Key.MediaPrevious, Key.ChannelDown -> {
                        viewModel.selectPreviousMovie()
                        true
                    }
                    Key.M -> {
                        viewModel.toggleMute()
                        true
                    }
                    Key.F -> {
                        viewModel.cycleRetroFilter()
                        true
                    }
                    else -> false
                }
            }
    ) {
        val isCompactWidth = maxWidth < 600.dp
        val isShortLandscape = maxHeight < 500.dp
        val isCompact = isCompactWidth || isShortLandscape

        VintageMarqueeFrame(
            marqueeText = state.combinedMarqueeLine,
            marqueeSpeed = state.marqueeSpeed,
            isCompact = isCompact
        ) {
            // Measure inner auditorium space so the trailer is ALWAYS exact 16:9 inside its own marquee wrap,
            // and the movie posters extend ALL the way down to the top edge of that trailer marquee!
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val innerW = maxWidth
                val innerH = maxHeight
                val trailerMarqueeBand = if (isCompact) 14.dp else 18.dp

                val availableVideoW = (innerW - trailerMarqueeBand * 2).coerceAtLeast(160.dp)
                val maxVideoH = ((innerH - trailerMarqueeBand * 2) * if (state.isFullscreenTheater) 1f else 0.56f)
                    .coerceAtLeast(90.dp)

                val natural16x9H = availableVideoW * (9f / 16f)
                val videoH = minOf(natural16x9H, maxVideoH)
                val videoW = videoH * (16f / 9f)
                val trailerWrappedW = videoW + trailerMarqueeBand * 2
                val trailerWrappedH = videoH + trailerMarqueeBand * 2

                Column(modifier = Modifier.fillMaxSize()) {
                    // TOP SECTION: Posters extend flush all the way down to the top of the trailer's marquee wrap
                    if (!state.isFullscreenTheater) {
                        PosterGallerySection(
                            movies = state.movies,
                            selectedIndex = state.selectedIndex,
                            activeFilter = state.activeFilter,
                            isLoadingSavedList = state.isLoadingSavedList,
                            isCompact = isCompact,
                            onSelectMovie = viewModel::selectMovie,
                            onOpenListBuilder = viewModel::openListBuilder,
                            onSignOut = onSignOut,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }

                    // LOWER SECTION: Exact 16:9 full-size trailer framed inside its own glowing marquee wrap
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (state.isFullscreenTheater) {
                                    Modifier.weight(1f)
                                } else {
                                    Modifier.height(trailerWrappedH)
                                }
                            )
                            .background(
                                Brush.horizontalGradient(
                                    listOf(DeepMaroon.copy(alpha = 0.55f), VelvetEspresso, DeepMaroon.copy(alpha = 0.55f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        TrailerMarqueeWrap(
                            thickness = trailerMarqueeBand,
                            modifier = Modifier
                                .width(trailerWrappedW)
                                .height(trailerWrappedH)
                        ) {
                            val currentMovie = state.selectedMovie
                            if (currentMovie != null) {
                                TrailerProjectionStage(
                                    movie = currentMovie,
                                    isPlayingRequested = state.isPlayingRequested,
                                    isMuted = state.isMuted,
                                    playbackPhase = state.playbackPhase,
                                    positionMs = state.positionMs,
                                    durationMs = state.durationMs,
                                    activeFilter = state.activeFilter,
                                    marqueeSpeed = state.marqueeSpeed,
                                    isFullscreenTheater = state.isFullscreenTheater,
                                    replayToken = state.replayToken,
                                    hasMultipleMovies = state.movies.size > 1,
                                    isCompact = isCompact,
                                    onPhaseChanged = viewModel::updatePlaybackPhase,
                                    onProgressUpdated = viewModel::updateProgress,
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onToggleMute = viewModel::toggleMute,
                                    onPrevious = viewModel::selectPreviousMovie,
                                    onNext = viewModel::selectNextMovie,
                                    onTrailerEnded = viewModel::selectNextMovie,
                                    onCycleFilter = viewModel::cycleRetroFilter,
                                    onCycleMarqueeSpeed = viewModel::cycleMarqueeSpeed,
                                    onToggleFullscreen = viewModel::toggleFullscreenTheater,
                                    onShowTicketInfo = viewModel::showTicketInfo,
                                    onRetry = viewModel::retryPlayback,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                EmptyProjectionStage(
                                    isLoading = state.isLoadingSavedList,
                                    isCompact = isCompact,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val dialogMovie = state.selectedMovie
    if (state.showTicketInfoSheet && dialogMovie != null) {
        TicketStubInfoDialog(
            movie = dialogMovie,
            activeFilter = state.activeFilter,
            onReplay = viewModel::replayFromStart,
            onDelete = if (dialogMovie.isUserSaved) {
                {
                    viewModel.deleteCustomMovie(dialogMovie)
                    viewModel.dismissTicketInfo()
                }
            } else {
                null
            },
            onDismiss = viewModel::dismissTicketInfo
        )
    }

    if (state.showListBuilderDialog) {
        MovieListBuilderDialog(
            searchQuery = state.searchQuery,
            searchSource = state.searchSource,
            isSearching = state.isSearching,
            searchResults = state.searchResults,
            searchMessage = state.searchMessage,
            bulkInput = state.bulkInput,
            isBulkRunning = state.isBulkRunning,
            bulkProgress = state.bulkProgress,
            customMovies = state.customMovies,
            savedTitleKeys = state.savedTitleKeys,
            savedError = state.savedError,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onSearchSourceChange = viewModel::setSearchSource,
            onSearchSubmit = viewModel::searchMovies,
            onAddLookedUpMovie = viewModel::addSingleLookedUpMovie,
            onBulkInputChange = viewModel::updateBulkInput,
            onBulkLookupSubmit = viewModel::runBulkLookupAndAdd,
            onPlayCustomMovie = { viewModel.selectMovieById(it.id) },
            onDeleteCustomMovie = viewModel::deleteCustomMovie,
            onDismiss = viewModel::dismissListBuilder
        )
    }
}

@Composable
private fun EmptyProjectionStage(
    isLoading: Boolean,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.radialGradient(
                    listOf(DeepMaroon.copy(alpha = 0.45f), CharcoalInk)
                )
            )
            .padding(horizontal = if (isCompact) 14.dp else 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalMovies,
                contentDescription = null,
                tint = MarqueeAmber.copy(alpha = 0.7f),
                modifier = Modifier.size(if (isCompact) 28.dp else 38.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(
                    if (isLoading) R.string.status_syncing_list else R.string.empty_stage_title
                ),
                style = if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                color = TungstenBulbGlow,
                textAlign = TextAlign.Center
            )
            if (!isLoading) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.empty_stage_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = SepiaText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

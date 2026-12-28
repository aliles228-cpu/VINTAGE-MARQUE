package com.example.ui.components

import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.os.Build
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.model.MarqueeSpeed
import com.example.model.MovieFeature
import com.example.model.RetroFilter
import com.example.ui.state.PlaybackPhase
import com.example.ui.theme.BrassTrim
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.MarqueeAmber
import com.example.ui.theme.SepiaText
import com.example.ui.theme.TechnicolorCrimson
import com.example.ui.theme.TicketCream
import com.example.ui.theme.TungstenBulbGlow
import com.example.ui.theme.VelvetCurtainRed
import com.example.ui.theme.VelvetEspresso
import com.example.ui.theme.WalnutBooth
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun TrailerProjectionStage(
    movie: MovieFeature,
    isPlayingRequested: Boolean,
    isMuted: Boolean,
    playbackPhase: PlaybackPhase,
    positionMs: Long,
    durationMs: Long,
    activeFilter: RetroFilter,
    marqueeSpeed: MarqueeSpeed,
    isFullscreenTheater: Boolean,
    replayToken: Int,
    hasMultipleMovies: Boolean,
    isCompact: Boolean,
    onPhaseChanged: (PlaybackPhase) -> Unit,
    onProgressUpdated: (Long, Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTrailerEnded: () -> Unit,
    onCycleFilter: () -> Unit,
    onCycleMarqueeSpeed: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onShowTicketInfo: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isInspection = LocalInspectionMode.current

    val exoPlayer = remember(isInspection) {
        if (isInspection) {
            null
        } else {
            val httpDataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("Bijou77Cinema/1.0 (Android; Media3)")
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(12_000)
                .setReadTimeoutMs(15_000)
            ExoPlayer.Builder(context)
                .setMediaSourceFactory(DefaultMediaSourceFactory(httpDataSourceFactory))
                .build()
                .apply {
                    repeatMode = if (hasMultipleMovies) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE
                    playWhenReady = isPlayingRequested
                    volume = if (isMuted) 0f else 1f
                }
        }
    }

    val latestMovie by rememberUpdatedState(movie)
    val latestIsPlayingRequested by rememberUpdatedState(isPlayingRequested)
    val latestReplayToken by rememberUpdatedState(replayToken)
    val latestHasMultipleMovies by rememberUpdatedState(hasMultipleMovies)
    val latestOnTrailerEnded by rememberUpdatedState(onTrailerEnded)
    val triedFallbackKey = remember { mutableStateOf<Pair<String, Int>?>(null) }

    // Load new trailer whenever selected movie or replay token changes
    LaunchedEffect(exoPlayer, movie.trailerUrl, replayToken) {
        val player = exoPlayer ?: return@LaunchedEffect
        triedFallbackKey.value = null
        val url = movie.trailerUrl
        if (url.isNullOrBlank()) {
            player.stop()
            player.clearMediaItems()
            onPhaseChanged(PlaybackPhase.NO_TRAILER)
        } else {
            onPhaseChanged(PlaybackPhase.BUFFERING)
            player.setMediaItem(MediaItem.fromUri(url))
            player.prepare()
            player.playWhenReady = latestIsPlayingRequested
        }
    }

    LaunchedEffect(exoPlayer, isPlayingRequested) {
        exoPlayer?.playWhenReady = isPlayingRequested
    }

    LaunchedEffect(exoPlayer, isMuted) {
        exoPlayer?.volume = if (isMuted) 0f else 1f
    }

    LaunchedEffect(exoPlayer, hasMultipleMovies) {
        exoPlayer?.repeatMode = if (hasMultipleMovies) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE
    }

    // Player listener & lifecycle cleanup
    DisposableEffect(exoPlayer, lifecycleOwner) {
        val player = exoPlayer ?: return@DisposableEffect onDispose {}
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> onPhaseChanged(PlaybackPhase.BUFFERING)
                    Player.STATE_READY -> onPhaseChanged(
                        if (player.isPlaying) PlaybackPhase.PLAYING else PlaybackPhase.PAUSED
                    )
                    Player.STATE_ENDED -> {
                        if (latestHasMultipleMovies) {
                            latestOnTrailerEnded()
                        } else {
                            onPhaseChanged(PlaybackPhase.PAUSED)
                        }
                    }
                    Player.STATE_IDLE -> Unit
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (player.playbackState == Player.STATE_READY) {
                    onPhaseChanged(if (isPlaying) PlaybackPhase.PLAYING else PlaybackPhase.PAUSED)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val activeMovie = latestMovie
                val fallback = activeMovie.fallbackTrailerUrl
                val key = activeMovie.id to latestReplayToken
                if (triedFallbackKey.value != key && !fallback.isNullOrBlank()) {
                    triedFallbackKey.value = key
                    onPhaseChanged(PlaybackPhase.BUFFERING)
                    player.setMediaItem(MediaItem.fromUri(fallback))
                    player.prepare()
                    player.playWhenReady = latestIsPlayingRequested
                } else {
                    onPhaseChanged(PlaybackPhase.ERROR)
                }
            }
        }
        player.addListener(listener)

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> player.pause()
                Lifecycle.Event.ON_RESUME -> if (latestIsPlayingRequested) player.play()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(listener)
            player.release()
        }
    }

    // Poll playback progress cleanly
    LaunchedEffect(exoPlayer, playbackPhase) {
        val player = exoPlayer ?: return@LaunchedEffect
        while (true) {
            val dur = player.duration.takeIf { it > 0L } ?: 0L
            onProgressUpdated(player.currentPosition.coerceAtLeast(0L), dur)
            delay(400L)
        }
    }

    val screenDesc = stringResource(R.string.content_desc_trailer_screen, movie.title)
    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var revealRequestedByUser by remember { mutableStateOf(false) }

    // Reset HUD state when loading a new movie or replaying
    LaunchedEffect(movie.id, replayToken) {
        revealRequestedByUser = false
        controlsVisible = true
    }

    // Hide controls as soon as playback starts; when tapped during playback, keep visible for 10s unless touched again
    LaunchedEffect(playbackPhase, controlsVisible, interactionTick, revealRequestedByUser) {
        if (playbackPhase == PlaybackPhase.PLAYING) {
            if (!revealRequestedByUser) {
                controlsVisible = false
            } else if (controlsVisible) {
                delay(10_000L)
                controlsVisible = false
                revealRequestedByUser = false
            }
        } else {
            controlsVisible = true
            revealRequestedByUser = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalInk)
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.changes.any { it.pressed }) {
                            controlsVisible = true
                            revealRequestedByUser = true
                            interactionTick++
                        }
                        if (event.changes.none { it.pressed }) break
                    }
                }
            }
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val wasHidden = !controlsVisible
                controlsVisible = true
                revealRequestedByUser = true
                interactionTick++
                wasHidden && (keyEvent.key == Key.DirectionCenter || keyEvent.key == Key.Enter)
            }
            .focusable(enabled = !controlsVisible)
    ) {
            // Live ExoPlayer video surface (TextureView so Compose retro filters layer seamlessly)
            if (exoPlayer != null) {
                AndroidView(
                    factory = { ctx ->
                        (LayoutInflater.from(ctx).inflate(R.layout.view_retro_player, null) as PlayerView)
                            .apply {
                                player = exoPlayer
                                contentDescription = screenDesc
                            }
                    },
                    update = { playerView ->
                        playerView.player = exoPlayer
                        playerView.contentDescription = screenDesc
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val cm = activeFilter.toAndroidColorMatrix()
                            playerView.videoSurfaceView?.setRenderEffect(
                                if (cm != null) {
                                    RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(cm))
                                } else {
                                    null
                                }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Atmospheric animated Ken Burns poster backdrop shown while buffering, in preview, no-trailer, or on error
            AnimatedVisibility(
                visible = exoPlayer == null ||
                    playbackPhase == PlaybackPhase.BUFFERING ||
                    playbackPhase == PlaybackPhase.ERROR ||
                    playbackPhase == PlaybackPhase.NO_TRAILER,
                enter = fadeIn(tween(240)),
                exit = fadeOut(tween(420)),
                modifier = Modifier.fillMaxSize()
            ) {
                KenBurnsProjectionFallback(
                    movie = movie,
                    activeFilter = activeFilter,
                    playbackPhase = playbackPhase,
                    onRetry = onRetry
                )
            }

            // Always-on nostalgic 1970s retro film grain / color wash / vignette overlay
            RetroFilmOverlay(
                filter = activeFilter,
                intensityScale = if (playbackPhase == PlaybackPhase.PLAYING) 0.72f else 1f,
                modifier = Modifier.fillMaxSize()
            )

            // Compact top projection HUD ribbon (Film title + ticket info + fullscreen toggle)
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(320)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(VelvetEspresso.copy(alpha = 0.78f), Color.Transparent)
                            )
                        )
                        .padding(
                            horizontal = if (isCompact) 8.dp else 12.dp,
                            vertical = if (isCompact) 2.dp else 4.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (playbackPhase == PlaybackPhase.PLAYING) TechnicolorCrimson else MarqueeAmber
                                    )
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (movie.releaseYear.isNotBlank()) "${movie.title} (${movie.releaseYear})" else movie.title,
                                style = if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                                color = TungstenBulbGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isCompact) {
                            Text(
                                text = "${movie.reelCode} • ${movie.retroEditionLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MarqueeAmber,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TheaterChipButton(
                            icon = Icons.Rounded.ConfirmationNumber,
                            label = null,
                            contentDescription = stringResource(R.string.action_film_info),
                            onClick = onShowTicketInfo,
                            testTag = "btn_ticket_info"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        TheaterChipButton(
                            icon = if (isFullscreenTheater) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            label = null,
                            contentDescription = stringResource(
                                if (isFullscreenTheater) R.string.action_fullscreen_exit else R.string.action_fullscreen_enter
                            ),
                            onClick = onToggleFullscreen,
                            testTag = "btn_fullscreen"
                        )
                    }
                }
            }

            // Bottom brass projection control console + celluloid timeline
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(320)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                VelvetEspresso.copy(alpha = 0.72f),
                                VelvetEspresso.copy(alpha = 0.92f)
                            )
                        )
                    )
                    .padding(
                        horizontal = if (isCompact) 6.dp else 10.dp,
                        vertical = 2.dp
                    )
            ) {
                // Timeline scrubber
                if (durationMs > 0L) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatTimecode(positionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = TungstenBulbGlow
                        )
                        Slider(
                            value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { fraction ->
                                exoPlayer?.seekTo((fraction * durationMs).toLong())
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = TungstenBulbGlow,
                                activeTrackColor = MarqueeAmber,
                                inactiveTrackColor = BrassTrim.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .testTag("trailer_scrubber")
                        )
                        Text(
                            text = formatTimecode(durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = SepiaText
                        )
                    }
                }

                // Transport & vintage filter controls (every button maintains >= 48dp touch target)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Transport buttons
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TheaterIconButton(
                            icon = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.action_previous),
                            onClick = onPrevious,
                            testTag = "btn_prev_movie"
                        )
                        TheaterIconButton(
                            icon = if (isPlayingRequested && playbackPhase != PlaybackPhase.ERROR) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = stringResource(
                                if (isPlayingRequested) R.string.action_pause else R.string.action_play
                            ),
                            onClick = onTogglePlayPause,
                            highlighted = true,
                            testTag = "btn_play_pause"
                        )
                        TheaterIconButton(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.action_next),
                            onClick = onNext,
                            testTag = "btn_next_movie"
                        )
                        TheaterIconButton(
                            icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(
                                if (isMuted) R.string.action_unmute else R.string.action_mute
                            ),
                            onClick = onToggleMute,
                            testTag = "btn_mute_toggle"
                        )
                    }

                    // Right: Retro filter & marquee speed chips
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TheaterChipButton(
                            icon = Icons.Rounded.AutoAwesome,
                            label = if (isCompact) null else stringResource(activeFilter.labelRes),
                            contentDescription = stringResource(R.string.action_cycle_filter),
                            onClick = onCycleFilter,
                            testTag = "btn_cycle_filter"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        TheaterChipButton(
                            icon = Icons.Rounded.Speed,
                            label = if (isCompact) null else stringResource(marqueeSpeed.labelRes),
                            contentDescription = stringResource(R.string.action_cycle_marquee),
                            onClick = onCycleMarqueeSpeed,
                            testTag = "btn_cycle_marquee"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KenBurnsProjectionFallback(
    movie: MovieFeature,
    activeFilter: RetroFilter,
    playbackPhase: PlaybackPhase,
    onRetry: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "ken_burns")
    val zoom by transition.animateFloat(
        initialValue = 1.04f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kb_zoom"
    )
    val previewPainter = if (LocalInspectionMode.current && movie.posterRes != null) {
        painterResource(movie.posterRes)
    } else {
        null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (movie.posterModel != null) {
            AsyncImage(
                model = movie.posterModel,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                colorFilter = remember(activeFilter) { activeFilter.toComposeColorFilter() },
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                    }
            )
        } else {
            Box(modifier = Modifier.fillMaxSize().background(WalnutBooth))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            VelvetEspresso.copy(alpha = 0.25f),
                            VelvetEspresso.copy(alpha = 0.78f)
                        )
                    )
                )
        )

        // Centered reel status card
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = VelvetEspresso.copy(alpha = 0.84f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, BrassTrim)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when (playbackPhase) {
                            PlaybackPhase.ERROR -> stringResource(R.string.status_offline_preview)
                            PlaybackPhase.NO_TRAILER -> stringResource(R.string.status_no_trailer)
                            else -> stringResource(R.string.status_buffering)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TungstenBulbGlow
                    )
                    if (playbackPhase == PlaybackPhase.NO_TRAILER) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.status_no_trailer_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = SepiaText
                        )
                    } else if (playbackPhase == PlaybackPhase.ERROR) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.status_tap_retry),
                            style = MaterialTheme.typography.labelSmall,
                            color = SepiaText
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onRetry,
                            border = BorderStroke(1.dp, MarqueeAmber),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TungstenBulbGlow),
                            modifier = Modifier.testTag("btn_retry_stream")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_retry_stream),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TheaterIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    testTag: String = ""
) {
    var focused by remember { mutableStateOf(false) }
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .onFocusChanged { focused = it.isFocused }
            .testTag(testTag)
            .background(
                color = when {
                    focused -> MarqueeAmber
                    highlighted -> VelvetCurtainRed
                    else -> Color.Transparent
                },
                shape = CircleShape
            )
            .border(
                width = if (focused) 2.dp else if (highlighted) 1.5.dp else 0.dp,
                color = if (focused) TungstenBulbGlow else if (highlighted) BrassTrim else Color.Transparent,
                shape = CircleShape
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (focused) CharcoalInk else TungstenBulbGlow,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun TheaterChipButton(
    icon: ImageVector,
    label: String?,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String = ""
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .height(48.dp)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .testTag(testTag)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = TungstenBulbGlow),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = if (focused) MarqueeAmber else WalnutBooth.copy(alpha = 0.88f),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) TungstenBulbGlow else BrassTrim.copy(alpha = 0.72f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = if (label == null) 10.dp else 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (focused) CharcoalInk else MarqueeAmber,
                    modifier = Modifier.size(18.dp)
                )
                if (label != null) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = label.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (focused) CharcoalInk else TicketCream,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun formatTimecode(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%02d:%02d".format(mins, secs)
}

package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.MovieFeature
import com.example.model.RetroFilter
import com.example.ui.theme.BrassTrim
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.MahoganyPanel
import com.example.ui.theme.MarqueeAmber
import com.example.ui.theme.SepiaText
import com.example.ui.theme.TechnicolorCrimson
import com.example.ui.theme.TicketCream
import com.example.ui.theme.TungstenBulbGlow
import com.example.ui.theme.VelvetEspresso
import com.example.ui.theme.WalnutBooth
import com.example.ui.theme.WarmEspressoBorder

@Composable
fun PosterGallerySection(
    movies: List<MovieFeature>,
    selectedIndex: Int,
    activeFilter: RetroFilter,
    isLoadingSavedList: Boolean,
    isCompact: Boolean,
    onSelectMovie: (Int) -> Unit,
    onOpenListBuilder: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedIndex, movies.size) {
        if (selectedIndex in movies.indices) {
            listState.animateScrollToItem(index = selectedIndex, scrollOffset = -48)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(WalnutBooth, VelvetEspresso)
                )
            )
            .padding(top = if (isCompact) 4.dp else 6.dp, bottom = 0.dp)
    ) {
        // Theater lightbox header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isCompact) 8.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalMovies,
                    contentDescription = null,
                    tint = MarqueeAmber,
                    modifier = Modifier.size(if (isCompact) 16.dp else 20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.section_posters_header),
                    style = MaterialTheme.typography.titleMedium,
                    color = TungstenBulbGlow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isCompact && movies.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MahoganyPanel,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, BrassTrim.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${selectedIndex + 1}/${movies.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MarqueeAmber,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                // + MY LIST program builder trigger
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .focusable()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenListBuilder)
                        .testTag("btn_open_list_builder"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = MarqueeAmber,
                        shape = RoundedCornerShape(5.dp),
                        border = BorderStroke(1.dp, TungstenBulbGlow)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = if (isCompact) 8.dp else 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.action_open_list_builder),
                                tint = CharcoalInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.action_open_list_builder).uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = CharcoalInk,
                                maxLines = 1
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("btn_sign_out")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.action_sign_out),
                        tint = SepiaText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (isCompact) 2.dp else 4.dp))

        // Illuminated 1970s one-sheet poster cases or blank marquee welcome state
        if (movies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = if (isCompact) 16.dp else 32.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = MahoganyPanel.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, BrassTrim.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = if (isCompact) 18.dp else 28.dp,
                            vertical = if (isCompact) 12.dp else 20.dp
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
                    ) {
                        if (isLoadingSavedList) {
                            CircularProgressIndicator(
                                color = MarqueeAmber,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = stringResource(R.string.status_syncing_list),
                                style = MaterialTheme.typography.labelLarge,
                                color = TungstenBulbGlow
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.LocalMovies,
                                contentDescription = null,
                                tint = MarqueeAmber,
                                modifier = Modifier.size(if (isCompact) 26.dp else 36.dp)
                            )
                            Text(
                                text = stringResource(R.string.empty_gallery_title),
                                style = if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                                color = TungstenBulbGlow
                            )
                            if (!isCompact) {
                                Text(
                                    text = stringResource(R.string.empty_gallery_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SepiaText
                                )
                            }
                            Button(
                                onClick = onOpenListBuilder,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MarqueeAmber,
                                    contentColor = CharcoalInk
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.testTag("btn_empty_add_movies")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_add_first_movies).uppercase(),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyRow(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = if (isCompact) 12.dp else 24.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 12.dp else 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(items = movies, key = { _, movie -> movie.id }) { index, movie ->
                    PosterLightboxCard(
                        movie = movie,
                        isSelected = index == selectedIndex,
                        activeFilter = activeFilter,
                        isCompact = isCompact,
                        onClick = { onSelectMovie(index) },
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(top = 2.dp, bottom = 3.dp)
                            .testTag("poster_card_${movie.id}")
                    )
                }
            }
        }
    }
}

@Composable
private fun PosterLightboxCard(
    movie: MovieFeature,
    isSelected: Boolean,
    activeFilter: RetroFilter,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = when {
            isFocused -> 1.035f
            isSelected -> 1.015f
            else -> 0.96f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "poster_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> TungstenBulbGlow
            isSelected -> MarqueeAmber
            else -> WarmEspressoBorder
        },
        label = "poster_border"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 3.dp else if (isSelected) 2.5.dp else 1.2.dp,
        label = "poster_border_w"
    )
    val glowElevation by animateDpAsState(
        targetValue = if (isFocused) 16.dp else if (isSelected) 10.dp else 2.dp,
        label = "poster_elevation"
    )

    val previewPainter = if (LocalInspectionMode.current && movie.posterRes != null) {
        painterResource(movie.posterRes)
    } else {
        null
    }
    val colorFilter = remember(activeFilter) { activeFilter.toComposeColorFilter() }

    Box(
        modifier = modifier
            .aspectRatio(0.68f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = glowElevation,
                shape = RoundedCornerShape(8.dp),
                ambientColor = if (isSelected || isFocused) MarqueeAmber else Color.Black,
                spotColor = if (isSelected || isFocused) TungstenBulbGlow else Color.Black
            )
            .clip(RoundedCornerShape(8.dp))
            .background(MahoganyPanel)
            .border(width = borderWidth, color = borderColor, shape = RoundedCornerShape(8.dp))
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
                if (focusState.isFocused && !isSelected) {
                    onClick()
                }
            }
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown &&
                    (keyEvent.key == Key.DirectionCenter || keyEvent.key == Key.Enter)
                ) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = TungstenBulbGlow),
                onClick = onClick
            )
    ) {
        // Painted 1970s one-sheet or auto-looked-up movie poster
        if (movie.posterModel != null) {
            AsyncImage(
                model = movie.posterModel,
                contentDescription = stringResource(R.string.content_desc_poster, movie.title),
                placeholder = previewPainter,
                error = previewPainter,
                colorFilter = colorFilter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MahoganyPanel),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalMovies,
                    contentDescription = null,
                    tint = MarqueeAmber.copy(alpha = 0.6f),
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        // Subtle warm glass vignette inside poster case
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.56f to Color.Transparent,
                        1.0f to VelvetEspresso.copy(alpha = 0.92f)
                    )
                )
        )

        // Subtle light-case reflection strip across upper-left corner
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        0.0f to TungstenBulbGlow.copy(alpha = if (isSelected || isFocused) 0.14f else 0.05f),
                        0.32f to Color.Transparent
                    )
                )
        )

        // Top badge: NOW PLAYING or Showtime stub
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelected) {
                Surface(
                    color = TechnicolorCrimson,
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(1.dp, TungstenBulbGlow.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = TungstenBulbGlow,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_badge_live),
                            style = MaterialTheme.typography.labelSmall,
                            color = TicketCream,
                            maxLines = 1
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Surface(
                color = VelvetEspresso.copy(alpha = 0.86f),
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(0.8.dp, BrassTrim.copy(alpha = 0.65f))
            ) {
                Text(
                    text = movie.rating,
                    style = MaterialTheme.typography.labelSmall,
                    color = TungstenBulbGlow,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }

        // Bottom billing strip
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = if (isCompact) 5.dp else 7.dp)
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected || isFocused) TungstenBulbGlow else TicketCream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${movie.showtimes.first()} • ${movie.genre.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MarqueeAmber else SepiaText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Dim veil on unselected cases so the featured film pops like an illuminated marquee box
        if (!isSelected && !isFocused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CharcoalInk.copy(alpha = 0.24f))
            )
        }
    }
}

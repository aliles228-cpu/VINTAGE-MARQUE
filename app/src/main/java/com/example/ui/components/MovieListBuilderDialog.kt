package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LookedUpMovie
import com.example.model.MovieFeature
import com.example.model.TrailerSource
import com.example.ui.state.BulkLookupEntry
import com.example.ui.state.BulkLookupStatus
import com.example.ui.theme.BrassTrim
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.FadedTeal
import com.example.ui.theme.MahoganyPanel
import com.example.ui.theme.MarqueeAmber
import com.example.ui.theme.MutedTobacco
import com.example.ui.theme.SepiaText
import com.example.ui.theme.TechnicolorCrimson
import com.example.ui.theme.TicketCream
import com.example.ui.theme.TungstenBulbGlow
import com.example.ui.theme.VelvetEspresso
import com.example.ui.theme.WalnutBooth
import com.example.ui.theme.WarmEspressoBorder
import java.util.Locale

@Composable
fun MovieListBuilderDialog(
    searchQuery: String,
    searchSource: TrailerSource,
    isSearching: Boolean,
    searchResults: List<LookedUpMovie>,
    searchMessage: String?,
    bulkInput: String,
    isBulkRunning: Boolean,
    bulkProgress: List<BulkLookupEntry>,
    customMovies: List<MovieFeature>,
    savedTitleKeys: Set<String>,
    savedError: String?,
    onSearchQueryChange: (String) -> Unit,
    onSearchSourceChange: (TrailerSource) -> Unit,
    onSearchSubmit: () -> Unit,
    onAddLookedUpMovie: (LookedUpMovie) -> Unit,
    onBulkInputChange: (String) -> Unit,
    onBulkLookupSubmit: () -> Unit,
    onPlayCustomMovie: (MovieFeature) -> Unit,
    onDeleteCustomMovie: (MovieFeature) -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Search, 1 = Paste List

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = WalnutBooth,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.5.dp, BrassTrim),
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 760.dp)
                .heightIn(max = 720.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MovieFilter,
                                contentDescription = null,
                                tint = MarqueeAmber,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.label_list_builder_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TungstenBulbGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = stringResource(R.string.label_list_builder_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SepiaText
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_list_builder")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = TungstenBulbGlow
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mode toggle tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LedgerTabButton(
                        label = stringResource(R.string.label_tab_search),
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_search_movie")
                    )
                    LedgerTabButton(
                        label = stringResource(R.string.label_tab_bulk),
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_bulk_movies")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (savedError != null) {
                    Surface(
                        color = DeepMaroon,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, TechnicolorCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        Text(
                            text = savedError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TungstenBulbGlow,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Scrollable body containing lookup + saved lineup
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Dual trailer source picker (Auto / iTunes / Archive.org)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.label_source_picker),
                            style = MaterialTheme.typography.labelSmall,
                            color = MarqueeAmber
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TrailerSource.entries.forEach { src ->
                                val selected = searchSource == src
                                val shortLabel = when (src) {
                                    TrailerSource.AUTO -> "AUTO"
                                    TrailerSource.ITUNES -> stringResource(R.string.label_trailer_source_itunes).uppercase(Locale.US)
                                    TrailerSource.ARCHIVE -> stringResource(R.string.label_trailer_source_archive).uppercase(Locale.US)
                                }
                                Button(
                                    onClick = { onSearchSourceChange(src) },
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selected) TechnicolorCrimson else VelvetEspresso,
                                        contentColor = if (selected) TungstenBulbGlow else SepiaText
                                    ),
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MarqueeAmber else WarmEspressoBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("btn_source_${src.name.lowercase(Locale.US)}")
                                ) {
                                    Text(
                                        text = shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (activeTab == 0) {
                        SearchLookupPane(
                            searchQuery = searchQuery,
                            isSearching = isSearching,
                            searchResults = searchResults,
                            searchMessage = searchMessage,
                            savedTitleKeys = savedTitleKeys,
                            onQueryChange = onSearchQueryChange,
                            onSubmit = onSearchSubmit,
                            onAddMovie = onAddLookedUpMovie
                        )
                    } else {
                        BulkLookupPane(
                            bulkInput = bulkInput,
                            isBulkRunning = isBulkRunning,
                            bulkProgress = bulkProgress,
                            onInputChange = onBulkInputChange,
                            onSubmit = onBulkLookupSubmit
                        )
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = BrassTrim.copy(alpha = 0.45f)
                    )

                    // Saved custom marquee lineup
                    Text(
                        text = "${stringResource(R.string.label_saved_lineup)} (${customMovies.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MarqueeAmber
                    )

                    if (customMovies.isEmpty()) {
                        Surface(
                            color = MahoganyPanel,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, WarmEspressoBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.label_empty_saved_list),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SepiaText,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        customMovies.forEach { savedMovie ->
                            SavedMovieRow(
                                movie = savedMovie,
                                onPlay = {
                                    onPlayCustomMovie(savedMovie)
                                    onDismiss()
                                },
                                onDelete = { onDeleteCustomMovie(savedMovie) }
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.label_lookup_powered_by_dual),
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedTobacco
                    )
                }
            }
        }
    }
}

@Composable
private fun LedgerTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MarqueeAmber else MahoganyPanel,
            contentColor = if (selected) CharcoalInk else TicketCream
        ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) TungstenBulbGlow else WarmEspressoBorder
        ),
        modifier = modifier.height(48.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
private fun SearchLookupPane(
    searchQuery: String,
    isSearching: Boolean,
    searchResults: List<LookedUpMovie>,
    searchMessage: String?,
    savedTitleKeys: Set<String>,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onAddMovie: (LookedUpMovie) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = stringResource(R.string.label_search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedTobacco
                )
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TicketCream,
                unfocusedTextColor = TicketCream,
                focusedBorderColor = MarqueeAmber,
                unfocusedBorderColor = BrassTrim.copy(alpha = 0.6f),
                focusedContainerColor = VelvetEspresso,
                unfocusedContainerColor = VelvetEspresso,
                cursorColor = TungstenBulbGlow
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("input_movie_search")
        )
        Button(
            onClick = onSubmit,
            enabled = !isSearching && searchQuery.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = TechnicolorCrimson,
                contentColor = TicketCream,
                disabledContainerColor = MahoganyPanel
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .height(52.dp)
                .testTag("btn_movie_search")
        ) {
            if (isSearching) {
                CircularProgressIndicator(
                    color = TungstenBulbGlow,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.action_search_movie),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.action_search_movie).uppercase(),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    if (searchMessage != null) {
        Text(
            text = searchMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = SepiaText
        )
    }

    searchResults.forEach { item ->
        val key = "${item.title.lowercase(Locale.US)}_${item.releaseYear}"
        val alreadySaved = key in savedTitleKeys
        LookupResultCard(
            movie = item,
            alreadySaved = alreadySaved,
            onAdd = { onAddMovie(item) }
        )
    }
}

@Composable
private fun LookupResultCard(
    movie: LookedUpMovie,
    alreadySaved: Boolean,
    onAdd: () -> Unit
) {
    Surface(
        color = MahoganyPanel,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (alreadySaved) FadedTeal else BrassTrim.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(54.dp)
                    .aspectRatio(0.68f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(VelvetEspresso)
                    .border(1.dp, BrassTrim.copy(alpha = 0.6f), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (movie.posterUrl != null) {
                    AsyncImage(
                        model = movie.posterUrl,
                        contentDescription = stringResource(R.string.content_desc_poster, movie.title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(0.68f)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MovieFilter,
                        contentDescription = null,
                        tint = MutedTobacco
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (movie.releaseYear.isNotBlank()) "${movie.title} (${movie.releaseYear})" else movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TungstenBulbGlow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${movie.director} • ${movie.rating} • ${movie.runtime}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SepiaText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = when {
                        movie.isArchiveTrailer -> DeepMaroon
                        movie.hasTrailer -> FadedTeal.copy(alpha = 0.25f)
                        else -> DeepMaroon
                    },
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(
                        1.dp,
                        when {
                            movie.isArchiveTrailer -> MarqueeAmber
                            movie.hasTrailer -> FadedTeal
                            else -> WarmEspressoBorder
                        }
                    )
                ) {
                    Text(
                        text = stringResource(
                            when {
                                movie.isArchiveTrailer -> R.string.label_trailer_archive_ready
                                movie.hasTrailer -> R.string.label_trailer_itunes_ready
                                else -> R.string.label_poster_only
                            }
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (movie.hasTrailer) TungstenBulbGlow else SepiaText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Button(
                onClick = onAdd,
                enabled = !alreadySaved,
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MarqueeAmber,
                    contentColor = CharcoalInk,
                    disabledContainerColor = FadedTeal.copy(alpha = 0.35f),
                    disabledContentColor = TungstenBulbGlow
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("btn_add_${movie.title.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_")}")
            ) {
                Icon(
                    imageVector = if (alreadySaved) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(
                        if (alreadySaved) R.string.action_added_to_marquee else R.string.action_add_to_marquee
                    ).uppercase(),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun BulkLookupPane(
    bulkInput: String,
    isBulkRunning: Boolean,
    bulkProgress: List<BulkLookupEntry>,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    OutlinedTextField(
        value = bulkInput,
        onValueChange = onInputChange,
        minLines = 3,
        maxLines = 6,
        placeholder = {
            Text(
                text = stringResource(R.string.label_bulk_placeholder),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedTobacco
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TicketCream,
            unfocusedTextColor = TicketCream,
            focusedBorderColor = MarqueeAmber,
            unfocusedBorderColor = BrassTrim.copy(alpha = 0.6f),
            focusedContainerColor = VelvetEspresso,
            unfocusedContainerColor = VelvetEspresso,
            cursorColor = TungstenBulbGlow
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_bulk_movies")
    )

    Button(
        onClick = onSubmit,
        enabled = !isBulkRunning && bulkInput.isNotBlank(),
        colors = ButtonDefaults.buttonColors(
            containerColor = MarqueeAmber,
            contentColor = CharcoalInk,
            disabledContainerColor = MahoganyPanel
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("btn_bulk_lookup")
    ) {
        if (isBulkRunning) {
            CircularProgressIndicator(
                color = TungstenBulbGlow,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "LOOKING UP POSTERS & TRAILERS…", style = MaterialTheme.typography.labelLarge)
        } else {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_lookup_bulk).uppercase(),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

    if (bulkProgress.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            bulkProgress.forEach { entry ->
                Surface(
                    color = VelvetEspresso,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(
                        1.dp,
                        when (entry.status) {
                            BulkLookupStatus.ADDED -> FadedTeal
                            BulkLookupStatus.NOT_FOUND, BulkLookupStatus.SAVE_ERROR -> TechnicolorCrimson
                            BulkLookupStatus.LOOKING_UP -> MarqueeAmber
                            else -> WarmEspressoBorder
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.matchedTitle ?: entry.queryTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TicketCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (entry.status == BulkLookupStatus.ADDED || entry.status == BulkLookupStatus.DUPLICATE) {
                                Text(
                                    text = buildString {
                                        append(if (entry.hasPoster) "Poster ✓" else "No poster")
                                        append(" • ")
                                        append(if (entry.hasTrailer) "Trailer ✓" else "No trailer")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SepiaText
                                )
                            }
                        }
                        Text(
                            text = when (entry.status) {
                                BulkLookupStatus.PENDING -> "QUEUED"
                                BulkLookupStatus.LOOKING_UP -> "SEARCHING…"
                                BulkLookupStatus.ADDED -> "ADDED"
                                BulkLookupStatus.DUPLICATE -> "ALREADY SAVED"
                                BulkLookupStatus.NOT_FOUND -> "NOT FOUND"
                                BulkLookupStatus.SAVE_ERROR -> "SAVE ERROR"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when (entry.status) {
                                BulkLookupStatus.ADDED -> FadedTeal
                                BulkLookupStatus.LOOKING_UP -> MarqueeAmber
                                BulkLookupStatus.NOT_FOUND, BulkLookupStatus.SAVE_ERROR -> TechnicolorCrimson
                                else -> SepiaText
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedMovieRow(
    movie: MovieFeature,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = VelvetEspresso,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, WarmEspressoBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .aspectRatio(0.68f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MahoganyPanel),
                contentAlignment = Alignment.Center
            ) {
                if (movie.posterModel != null) {
                    AsyncImage(
                        model = movie.posterModel,
                        contentDescription = stringResource(R.string.content_desc_poster, movie.title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(0.68f)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MovieFilter,
                        contentDescription = null,
                        tint = MutedTobacco,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (movie.releaseYear.isNotBlank()) "${movie.title} (${movie.releaseYear})" else movie.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TungstenBulbGlow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${
                        when {
                            movie.isArchiveTrailer -> "Archive.org trailer"
                            movie.hasTrailer -> "iTunes trailer"
                            else -> "Poster only"
                        }
                    } • ${movie.genre}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SepiaText,
                    maxLines = 1
                )
            }

            OutlinedButton(
                onClick = onPlay,
                border = BorderStroke(1.dp, MarqueeAmber),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TungstenBulbGlow),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(text = "PLAY", style = MaterialTheme.typography.labelLarge)
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("btn_delete_${movie.firestoreDocId ?: movie.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.action_remove_movie),
                    tint = TechnicolorCrimson,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

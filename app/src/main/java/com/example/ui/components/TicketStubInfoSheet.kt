package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.model.MovieFeature
import com.example.model.RetroFilter
import com.example.ui.theme.BrassTrim
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.MutedTobacco
import com.example.ui.theme.TechnicolorCrimson
import com.example.ui.theme.TicketCream
import com.example.ui.theme.VelvetCurtainRed
import com.example.ui.theme.WarmCopper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TicketStubInfoDialog(
    movie: MovieFeature,
    activeFilter: RetroFilter,
    onReplay: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current && movie.posterRes != null) {
        painterResource(movie.posterRes)
    } else {
        null
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = TicketCream,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(3.dp, TechnicolorCrimson),
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Perforated ticket header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.label_admit_one),
                            style = MaterialTheme.typography.labelSmall,
                            color = TechnicolorCrimson
                        )
                        Text(
                            text = "${movie.title} (${movie.releaseYear})",
                            style = MaterialTheme.typography.displaySmall,
                            color = CharcoalInk
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_ticket")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = CharcoalInk,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 1.5.dp,
                    color = WarmCopper.copy(alpha = 0.55f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (movie.posterModel != null) {
                        AsyncImage(
                            model = movie.posterModel,
                            contentDescription = stringResource(R.string.content_desc_poster, movie.title),
                            placeholder = previewPainter,
                            error = previewPainter,
                            colorFilter = remember(activeFilter) { activeFilter.toComposeColorFilter() },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(120.dp)
                                .aspectRatio(0.68f)
                                .clip(RoundedCornerShape(6.dp))
                                .border(2.dp, CharcoalInk, RoundedCornerShape(6.dp))
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TicketTag(text = movie.rating)
                            TicketTag(text = movie.genre.uppercase())
                            TicketTag(text = movie.runtime.uppercase())
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = movie.tagline,
                            style = MaterialTheme.typography.titleMedium,
                            color = VelvetCurtainRed
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = movie.synopsis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalInk
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(thickness = 1.dp, color = WarmCopper.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                if (movie.cast.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_director),
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedTobacco
                            )
                            Text(
                                text = movie.director,
                                style = MaterialTheme.typography.bodyLarge,
                                color = CharcoalInk
                            )
                        }
                        Column(modifier = Modifier.weight(1.4f)) {
                            Text(
                                text = stringResource(R.string.label_cast),
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedTobacco
                            )
                            Text(
                                text = movie.cast.joinToString(", "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CharcoalInk
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.label_director),
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedTobacco
                    )
                    Text(
                        text = movie.director,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CharcoalInk
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.label_showtimes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedTobacco
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    movie.showtimes.forEach { time ->
                        Box(
                            modifier = Modifier
                                .border(1.dp, CharcoalInk, RoundedCornerShape(4.dp))
                                .background(BrassTrim.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = time,
                                style = MaterialTheme.typography.labelMedium,
                                color = CharcoalInk
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (movie.isUserSaved) {
                        "${stringResource(R.string.label_custom_reel)} • ${stringResource(R.string.label_lookup_powered_by)}"
                    } else {
                        "${stringResource(R.string.label_open_reel)} • ${stringResource(R.string.label_attribution_open_movie)}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedTobacco
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onDelete != null && movie.isUserSaved) {
                        OutlinedButton(
                            onClick = onDelete,
                            border = BorderStroke(1.5.dp, TechnicolorCrimson),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TechnicolorCrimson)
                        ) {
                            Text(
                                text = stringResource(R.string.action_delete_from_list),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.5.dp, CharcoalInk),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CharcoalInk)
                    ) {
                        Text(
                            text = stringResource(R.string.action_close),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (movie.hasTrailer) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onReplay,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TechnicolorCrimson,
                                contentColor = TicketCream
                            ),
                            modifier = Modifier.testTag("btn_replay_from_ticket")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_watch_again),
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
private fun TicketTag(text: String) {
    Surface(
        color = CharcoalInk,
        shape = RoundedCornerShape(3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = TicketCream,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

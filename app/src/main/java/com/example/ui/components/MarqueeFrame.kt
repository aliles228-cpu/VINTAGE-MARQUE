package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MarqueeSpeed
import com.example.ui.theme.BrassTrim
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.MahoganyPanel
import com.example.ui.theme.MarqueeAmber
import com.example.ui.theme.TechnicolorCrimson
import com.example.ui.theme.TicketCream
import com.example.ui.theme.TungstenBulbGlow
import com.example.ui.theme.VelvetCurtainRed
import com.example.ui.theme.VelvetEspresso
import com.example.ui.theme.WarmCopper
import kotlin.math.ceil
import kotlin.math.max

/**
 * Full-screen 1970s vintage cinema marquee border wrapping ALL FOUR edges:
 * - Animated chasing tungsten incandescent bulbs around the entire perimeter
 * - Art-deco brass corner starburst medallions
 * - Top & bottom illuminated letterbox marquee rails with buttery-smooth infinite scrolling text
 * - Left & right vintage crimson/brass theater frame columns
 */
@Composable
fun VintageMarqueeFrame(
    marqueeText: String,
    marqueeSpeed: MarqueeSpeed,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val frameDesc = stringResource(R.string.content_desc_marquee_frame)
    val tickerBarHeight: Dp = if (isCompact) 28.dp else 34.dp
    val sideRailWidth: Dp = if (isCompact) 18.dp else 24.dp

    val infiniteTransition = rememberInfiniteTransition(label = "marquee_bulbs")
    val bulbPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bulb_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DeepMaroon, VelvetEspresso, DeepMaroon)
                )
            )
            .semantics { contentDescription = frameDesc }
    ) {
        // Outer perimeter bulbs + brass molding drawn cleanly behind the recessed theater screen
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawMarqueePerimeter(
                phase = bulbPhase,
                topBottomBandPx = tickerBarHeight.toPx(),
                sideBandPx = sideRailWidth.toPx()
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Top illuminated marquee ticker rail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tickerBarHeight)
                    .padding(horizontal = sideRailWidth),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VelvetCurtainRed.copy(alpha = 0.35f),
                                    TicketCream.copy(alpha = 0.94f),
                                    TicketCream.copy(alpha = 0.98f),
                                    TicketCream.copy(alpha = 0.94f),
                                    VelvetCurtainRed.copy(alpha = 0.35f)
                                )
                            )
                        )
                        .drawWithContent {
                            drawContent()
                            // Warm horizontal vintage letterbox track rails
                            val railY1 = size.height * 0.12f
                            val railY2 = size.height * 0.88f
                            drawLine(
                                color = WarmCopper.copy(alpha = 0.35f),
                                start = Offset(0f, railY1),
                                end = Offset(size.width, railY1),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = WarmCopper.copy(alpha = 0.35f),
                                start = Offset(0f, railY2),
                                end = Offset(size.width, railY2),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        .clipToBounds(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    SmoothScrollingMarqueeText(
                        text = marqueeText,
                        speed = marqueeSpeed,
                        textColor = VelvetEspresso,
                        highlightColor = TechnicolorCrimson,
                        reverseDirection = false,
                        isCompact = isCompact
                    )
                }
            }

            // Center auditorium content bounded by left & right glowing bulb rails
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Left rail spacer (bulbs drawn by background Canvas)
                Box(
                    modifier = Modifier
                        .width(sideRailWidth)
                        .fillMaxHeight()
                )

                // Recessed inner brass-framed viewport
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(VelvetEspresso)
                        .drawWithContent {
                            drawContent()
                            val stroke = 2.dp.toPx()
                            drawRect(
                                brush = Brush.linearGradient(
                                    listOf(TungstenBulbGlow, BrassTrim, WarmCopper, BrassTrim)
                                ),
                                style = Stroke(width = stroke)
                            )
                            drawRect(
                                color = VelvetEspresso.copy(alpha = 0.7f),
                                topLeft = Offset(stroke, stroke),
                                size = Size(size.width - stroke * 2, size.height - stroke * 2),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                ) {
                    content()
                }

                // Right rail spacer (bulbs drawn by background Canvas)
                Box(
                    modifier = Modifier
                        .width(sideRailWidth)
                        .fillMaxHeight()
                )
            }

            // Bottom illuminated marquee ticker rail (opposite crawl for classic theater charm)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tickerBarHeight)
                    .padding(horizontal = sideRailWidth),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MahoganyPanel,
                                    DeepMaroon,
                                    VelvetCurtainRed,
                                    DeepMaroon,
                                    MahoganyPanel
                                )
                            )
                        )
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                color = BrassTrim.copy(alpha = 0.55f),
                                style = Stroke(width = 1.2.dp.toPx())
                            )
                        }
                        .clipToBounds(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    SmoothScrollingMarqueeText(
                        text = marqueeText,
                        speed = marqueeSpeed,
                        textColor = TungstenBulbGlow,
                        highlightColor = MarqueeAmber,
                        reverseDirection = true,
                        isCompact = isCompact
                    )
                }
            }
        }
    }
}

/**
 * Dedicated vintage 1970s illuminated brass-and-bulb marquee border wrapping tightly
 * around the 16:9 trailer viewport so the top poster gallery extends right down to it.
 */
@Composable
fun TrailerMarqueeWrap(
    thickness: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "trailer_marquee_bulbs")
    val bulbPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "trailer_bulb_phase"
    )

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    listOf(DeepMaroon, VelvetCurtainRed, DeepMaroon)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawTrailerMarqueePerimeter(
                phase = bulbPhase,
                bandPx = thickness.toPx()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(thickness)
                .background(VelvetEspresso)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(TungstenBulbGlow, BrassTrim, WarmCopper, BrassTrim)
                        ),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }
        ) {
            content()
        }
    }
}

private fun DrawScope.drawTrailerMarqueePerimeter(
    phase: Float,
    bandPx: Float
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f || bandPx <= 0f) return

    val outerStroke = 2.dp.toPx()
    drawRect(
        brush = Brush.linearGradient(
            listOf(BurnishedGold, BrassTrim, TungstenBulbGlow.copy(alpha = 0.9f), WarmCopper, BrassTrim)
        ),
        topLeft = Offset(outerStroke * 0.5f, outerStroke * 0.5f),
        size = Size(w - outerStroke, h - outerStroke),
        style = Stroke(width = outerStroke)
    )

    val inset = bandPx * 0.5f
    val spacing = 18.dp.toPx()
    val activeBucket = phase.toInt() % 3
    var bulbIndex = 0
    val bulbRadius = (bandPx * 0.21f).coerceIn(2.2.dp.toPx(), 4.2.dp.toPx())

    val hSpan = max(0f, w - inset * 2f)
    val hCount = max(4, (hSpan / spacing).toInt())
    for (i in 0..hCount) {
        val x = inset + (i.toFloat() / hCount) * hSpan
        drawIncandescentBulb(
            center = Offset(x, inset),
            litStrength = bulbLitStrength(bulbIndex++, activeBucket, phase),
            baseRadius = bulbRadius
        )
    }

    val vSpan = max(0f, h - inset * 2f)
    val vCount = max(3, (vSpan / spacing).toInt())
    for (i in 1 until vCount) {
        val y = inset + (i.toFloat() / vCount) * vSpan
        drawIncandescentBulb(
            center = Offset(w - inset, y),
            litStrength = bulbLitStrength(bulbIndex++, activeBucket, phase),
            baseRadius = bulbRadius
        )
    }

    for (i in hCount downTo 0) {
        val x = inset + (i.toFloat() / hCount) * hSpan
        drawIncandescentBulb(
            center = Offset(x, h - inset),
            litStrength = bulbLitStrength(bulbIndex++, activeBucket, phase),
            baseRadius = bulbRadius
        )
    }

    for (i in vCount - 1 downTo 1) {
        val y = inset + (i.toFloat() / vCount) * vSpan
        drawIncandescentBulb(
            center = Offset(inset, y),
            litStrength = bulbLitStrength(bulbIndex++, activeBucket, phase),
            baseRadius = bulbRadius
        )
    }
}

private fun DrawScope.drawMarqueePerimeter(
    phase: Float,
    topBottomBandPx: Float,
    sideBandPx: Float
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val outerPad = 3.dp.toPx()

    // Outer beveled brass casing
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(BurnishedGold, BrassTrim, WarmCopper, BrassTrim, TungstenBulbGlow.copy(alpha = 0.85f))
        ),
        topLeft = Offset(outerPad, outerPad),
        size = Size(w - outerPad * 2f, h - outerPad * 2f),
        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
        style = Stroke(width = 3.dp.toPx())
    )

    // Subtle crimson velvet chase trough along left & right rails
    val leftCenterX = sideBandPx * 0.5f
    val rightCenterX = w - sideBandPx * 0.5f
    drawLine(
        color = VelvetCurtainRed.copy(alpha = 0.65f),
        start = Offset(leftCenterX, topBottomBandPx),
        end = Offset(leftCenterX, h - topBottomBandPx),
        strokeWidth = sideBandPx * 0.62f,
        cap = StrokeCap.Butt
    )
    drawLine(
        color = VelvetCurtainRed.copy(alpha = 0.65f),
        start = Offset(rightCenterX, topBottomBandPx),
        end = Offset(rightCenterX, h - topBottomBandPx),
        strokeWidth = sideBandPx * 0.62f,
        cap = StrokeCap.Butt
    )

    // Walk around the perimeter placing chasing incandescent marquee bulbs
    val bulbSpacing = 22.dp.toPx()
    val insetX = sideBandPx * 0.5f
    val insetY = topBottomBandPx * 0.5f
    val activeBucket = phase.toInt() % 3

    var bulbIndex = 0
    // Left vertical rail (bottom -> top for continuous clockwise chase)
    val vertSpan = max(0f, h - topBottomBandPx * 2f)
    val vertCount = max(2, (vertSpan / bulbSpacing).toInt())
    for (i in vertCount downTo 0) {
        val y = topBottomBandPx + (i.toFloat() / vertCount) * vertSpan
        drawIncandescentBulb(
            center = Offset(insetX, y),
            litStrength = bulbLitStrength(bulbIndex++, activeBucket, phase),
            baseRadius = sideBandPx * 0.19f
        )
    }

    // Top-left corner medallion
    drawCornerMedallion(Offset(insetX, insetY), minOf(sideBandPx, topBottomBandPx) * 0.44f, phase)

    // Top decorative rim micro-bulbs above ticker rail
    val topSpan = max(0f, w - sideBandPx * 2f)
    val topCount = max(4, (topSpan / (bulbSpacing * 1.15f)).toInt())
    for (i in 0..topCount) {
        val x = sideBandPx + (i.toFloat() / topCount) * topSpan
        drawIncandescentBulb(
            center = Offset(x, 3.8.dp.toPx()),
            litStrength = bulbLitStrength(bulbIndex++, activeBucket, phase),
            baseRadius = 2.6.dp.toPx()
        )
    }

    // Top-right corner medallion
    drawCornerMedallion(Offset(w - insetX, insetY), minOf(sideBandPx, topBottomBandPx) * 0.44f, phase + 1f)

    // Right vertical rail (top -> bottom)
    for (i in 0..vertCount) {
        val y = topBottomBandPx + (i.toFloat() / vertCount) * vertSpan
        drawIncandescentBulb(
            center = Offset(rightCenterX, y),
            litStrength = bulbLitStrength(bulbIndex++, activeBucket, phase),
            baseRadius = sideBandPx * 0.19f
        )
    }

    // Bottom-right corner medallion
    drawCornerMedallion(Offset(w - insetX, h - insetY), minOf(sideBandPx, topBottomBandPx) * 0.44f, phase + 2f)

    // Bottom decorative rim micro-bulbs below ticker rail
    for (i in topCount downTo 0) {
        val x = sideBandPx + (i.toFloat() / topCount) * topSpan
        drawIncandescentBulb(
            center = Offset(x, h - 3.8.dp.toPx()),
            litStrength = bulbLitStrength(bulbIndex++, activeBucket, phase),
            baseRadius = 2.6.dp.toPx()
        )
    }

    // Bottom-left corner medallion
    drawCornerMedallion(Offset(insetX, h - insetY), minOf(sideBandPx, topBottomBandPx) * 0.44f, phase + 0.5f)
}

private fun bulbLitStrength(index: Int, activeBucket: Int, phase: Float): Float {
    val slot = index % 3
    val frac = phase - phase.toInt()
    return when {
        slot == activeBucket -> 1f - frac * 0.25f
        slot == (activeBucket + 1) % 3 -> 0.35f + frac * 0.65f
        else -> 0.24f
    }
}

private fun DrawScope.drawIncandescentBulb(
    center: Offset,
    litStrength: Float,
    baseRadius: Float
) {
    // Warm tungsten halo bloom
    if (litStrength > 0.3f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    MarqueeAmber.copy(alpha = 0.55f * litStrength),
                    MarqueeAmber.copy(alpha = 0.18f * litStrength),
                    Color.Transparent
                ),
                center = center,
                radius = baseRadius * 2.9f
            ),
            radius = baseRadius * 2.9f,
            center = center
        )
    }

    // Brass socket ring
    drawCircle(
        color = WarmCopper,
        radius = baseRadius * 1.15f,
        center = center
    )

    // Glass bulb core
    val bulbColor = when {
        litStrength > 0.72f -> TungstenBulbGlow
        litStrength > 0.42f -> MarqueeAmber
        else -> BurnishedGold.copy(alpha = 0.48f)
    }
    drawCircle(
        color = bulbColor,
        radius = baseRadius * 0.86f,
        center = center
    )

    // Tiny filament highlight
    if (litStrength > 0.6f) {
        drawCircle(
            color = Color.White.copy(alpha = 0.72f * litStrength),
            radius = baseRadius * 0.32f,
            center = Offset(center.x - baseRadius * 0.18f, center.y - baseRadius * 0.18f)
        )
    }
}

private fun DrawScope.drawCornerMedallion(
    center: Offset,
    radius: Float,
    phase: Float
) {
    // Outer brass diamond plate
    val diamond = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius, center.y)
        close()
    }
    drawPath(diamond, color = BrassTrim)
    drawPath(diamond, color = DeepMaroon, style = Stroke(width = 1.2.dp.toPx()))

    val pulse = 0.65f + 0.35f * kotlin.math.sin(phase * Math.PI * 2.0 / 3.0).toFloat()
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                TungstenBulbGlow.copy(alpha = pulse),
                MarqueeAmber.copy(alpha = 0.6f * pulse),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.35f
        ),
        radius = radius * 1.35f,
        center = center
    )
    drawCircle(color = TechnicolorCrimson, radius = radius * 0.50f, center = center)
    drawCircle(color = TungstenBulbGlow.copy(alpha = pulse), radius = radius * 0.25f, center = center)
}

/**
 * Seamless infinite pixel-scrolled marquee text banner driven by frame clock
 * with zero jump, zero per-frame recomposition, and adjustable cruise/express/static speeds.
 */
@Composable
private fun SmoothScrollingMarqueeText(
    text: String,
    speed: MarqueeSpeed,
    textColor: Color,
    highlightColor: Color,
    reverseDirection: Boolean,
    isCompact: Boolean
) {
    val density = LocalDensity.current
    val speedPxPerSec = with(density) { speed.dpPerSecond.dp.toPx() }
    var segmentWidthPx by remember { mutableIntStateOf(0) }
    var scrollOffsetPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(speedPxPerSec, segmentWidthPx, reverseDirection) {
        if (speedPxPerSec <= 0f || segmentWidthPx <= 0) return@LaunchedEffect
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val dtSec = ((frameNanos - lastFrameNanos) / 1_000_000_000.0).toFloat()
                        .coerceAtMost(0.05f)
                    val delta = dtSec * speedPxPerSec
                    val w = segmentWidthPx.toFloat()
                    scrollOffsetPx = if (reverseDirection) {
                        ((scrollOffsetPx - delta) % w + w) % w
                    } else {
                        (scrollOffsetPx + delta) % w
                    }
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    val styledSegment = remember(text, textColor, highlightColor) {
        androidx.compose.ui.text.buildAnnotatedString {
            text.forEach { ch ->
                if (ch == '★' || ch == '•') {
                    pushStyle(androidx.compose.ui.text.SpanStyle(color = highlightColor))
                    append(ch)
                    pop()
                } else {
                    append(ch)
                }
            }
        }
    }

    val textStyle = MaterialTheme.typography.titleMedium.copy(
        fontSize = if (isCompact) 14.sp else 17.sp,
        letterSpacing = 2.2.sp,
        fontWeight = FontWeight.Normal,
        color = textColor
    )

    SubcomposeLayout(modifier = Modifier.fillMaxWidth()) { constraints ->
        val samplePlaceable = subcompose("sample") {
            Text(
                text = styledSegment,
                style = textStyle,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible
            )
        }.first().measure(Constraints(maxWidth = Constraints.Infinity, maxHeight = constraints.maxHeight))

        val singleW = samplePlaceable.width.coerceAtLeast(1)
        if (segmentWidthPx != singleW) {
            segmentWidthPx = singleW
        }

        val copies = (ceil(constraints.maxWidth.toFloat() / singleW.toFloat()).toInt() + 2).coerceAtLeast(2)
        val placeables = subcompose("copies_$copies") {
            repeat(copies) {
                Text(
                    text = styledSegment,
                    style = textStyle,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.graphicsLayer {
                        translationX = -(scrollOffsetPx % singleW.toFloat())
                    }
                )
            }
        }.map { it.measure(Constraints(maxWidth = Constraints.Infinity, maxHeight = constraints.maxHeight)) }

        val maxH = placeables.maxOfOrNull { it.height } ?: constraints.minHeight
        layout(constraints.maxWidth, maxH) {
            var x = 0
            placeables.forEach { p ->
                p.placeRelative(x = x, y = (maxH - p.height) / 2)
                x += p.width
            }
        }
    }
}

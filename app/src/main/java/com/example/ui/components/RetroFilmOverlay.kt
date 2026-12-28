package com.example.ui.components

import android.graphics.ColorMatrix as AndroidColorMatrix
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import com.example.model.RetroFilter
import com.example.ui.theme.FadedTeal
import com.example.ui.theme.MarqueeAmber
import com.example.ui.theme.TechnicolorCrimson
import com.example.ui.theme.TungstenBulbGlow
import com.example.ui.theme.VelvetEspresso
import kotlin.math.abs

/**
 * Builds a Compose ColorFilter matching the selected 1970s film stock.
 */
fun RetroFilter.toComposeColorFilter(): ColorFilter? {
    if (this == RetroFilter.CLEAN_PRINT) return null
    val matrix = ColorMatrix()
    matrix.setToSaturation(saturation)

    val vals = matrix.values
    val c = contrast
    val t = (-0.5f * c + 0.5f) * 255f
    val rWarm = 1f + warmth * 0.08f
    val gWarm = 1f + warmth * 0.02f
    val bWarm = 1f - warmth * 0.10f

    vals[0] *= c * rWarm
    vals[1] *= c * rWarm
    vals[2] *= c * rWarm
    vals[4] = t + warmth * 8f

    vals[5] *= c * gWarm
    vals[6] *= c * gWarm
    vals[7] *= c * gWarm
    vals[9] = t + warmth * 2f

    vals[10] *= c * bWarm
    vals[11] *= c * bWarm
    vals[12] *= c * bWarm
    vals[14] = t - warmth * 6f

    return ColorFilter.colorMatrix(matrix)
}

/**
 * Builds an Android graphics ColorMatrix for API 31+ RenderEffect video surface tinting.
 */
fun RetroFilter.toAndroidColorMatrix(): AndroidColorMatrix? {
    if (this == RetroFilter.CLEAN_PRINT) return null
    val satMatrix = AndroidColorMatrix().apply { setSaturation(saturation) }
    val c = contrast
    val t = (-0.5f * c + 0.5f) * 255f
    val rWarm = 1f + warmth * 0.08f
    val gWarm = 1f + warmth * 0.02f
    val bWarm = 1f - warmth * 0.10f

    val grade = AndroidColorMatrix(
        floatArrayOf(
            c * rWarm, 0f, 0f, 0f, t + warmth * 8f,
            0f, c * gWarm, 0f, 0f, t + warmth * 2f,
            0f, 0f, c * bWarm, 0f, t - warmth * 6f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    satMatrix.postConcat(grade)
    return satMatrix
}

/**
 * Nostalgic 35mm film grain, subtle vertical projection scratches, color wash,
 * warm projector flicker, and rounded lens vignette overlay.
 */
@Composable
fun RetroFilmOverlay(
    filter: RetroFilter,
    modifier: Modifier = Modifier,
    intensityScale: Float = 1f
) {
    if (filter == RetroFilter.CLEAN_PRINT && intensityScale <= 0f) return

    val infiniteTransition = rememberInfiniteTransition(label = "retro_film")
    val grainTick by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "grain_tick"
    )
    val flicker by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 190, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "projector_flicker"
    )

    val tintBrush = when (filter) {
        RetroFilter.KODACHROME_74 -> Brush.linearGradient(
            listOf(
                MarqueeAmber.copy(alpha = filter.tintColorAlpha * intensityScale),
                Color.Transparent,
                TungstenBulbGlow.copy(alpha = filter.tintColorAlpha * 0.4f * intensityScale)
            )
        )
        RetroFilter.TECHNICOLOR -> Brush.linearGradient(
            listOf(
                TechnicolorCrimson.copy(alpha = filter.tintColorAlpha * 0.85f * intensityScale),
                Color.Transparent,
                FadedTeal.copy(alpha = filter.tintColorAlpha * 0.85f * intensityScale)
            )
        )
        RetroFilter.MATINEE_NOIR -> Brush.verticalGradient(
            listOf(
                VelvetEspresso.copy(alpha = filter.tintColorAlpha * 1.2f * intensityScale),
                TungstenBulbGlow.copy(alpha = filter.tintColorAlpha * 0.35f * intensityScale),
                VelvetEspresso.copy(alpha = filter.tintColorAlpha * 1.4f * intensityScale)
            )
        )
        RetroFilter.CLEAN_PRINT -> null
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // 1. Film stock color wash
        if (tintBrush != null) {
            drawRect(brush = tintBrush)
        }

        // 2. Subtle warm projector flicker sheen
        if (filter != RetroFilter.CLEAN_PRINT) {
            val flickerAlpha = ((1f - flicker) * 0.55f * intensityScale).coerceIn(0f, 0.08f)
            drawRect(color = TungstenBulbGlow.copy(alpha = flickerAlpha))
        }

        // 3. Soft horizontal projector scanlines (super light for retro print feel)
        val scanAlpha = filter.scanlineAlpha * intensityScale
        if (scanAlpha > 0.005f) {
            val step = 6f
            var y = 0f
            while (y < h) {
                drawLine(
                    color = VelvetEspresso.copy(alpha = scanAlpha),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }

        // 4. Deterministic pseudo-random 35mm film grain & occasional vertical hairline
        val grainAlpha = filter.grainAlpha * intensityScale
        if (grainAlpha > 0.005f) {
            val seed = grainTick.toInt()
            val dotCount = 140
            for (i in 0 until dotCount) {
                val hx = pseudoHash(i * 37 + seed * 101)
                val hy = pseudoHash(i * 73 + seed * 197)
                val bright = pseudoHash(i * 19 + seed * 53) > 0.55f
                val r = 0.8f + pseudoHash(i * 11 + seed * 17) * 1.2f
                drawCircle(
                    color = (if (bright) TungstenBulbGlow else VelvetEspresso)
                        .copy(alpha = grainAlpha * (0.4f + 0.6f * pseudoHash(i + seed))),
                    radius = r,
                    center = Offset(hx * w, hy * h)
                )
            }

            // Rare thin vertical 35mm celluloid scratch line
            if (seed % 7 == 0 || seed % 11 == 0) {
                val sx = pseudoHash(seed * 211) * w
                drawLine(
                    color = TungstenBulbGlow.copy(alpha = grainAlpha * 0.55f),
                    start = Offset(sx, 0f),
                    end = Offset(sx + 1.5f, h),
                    strokeWidth = 1f
                )
            }
        }

        // 5. Rounded projector gate vignette
        val vigAlpha = (filter.vignetteAlpha * intensityScale).coerceIn(0f, 0.82f)
        if (vigAlpha > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.58f to Color.Transparent,
                        0.86f to VelvetEspresso.copy(alpha = vigAlpha * 0.5f),
                        1.0f to VelvetEspresso.copy(alpha = vigAlpha)
                    ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = maxOf(w, h) * 0.72f
                )
            )
        }
    }
}

private fun pseudoHash(n: Int): Float {
    var x = n
    x = (x shl 13) xor x
    val t = (x * (x * x * 15731 + 789221) + 1376312589) and 0x7fffffff
    return abs(t.toFloat() / 2147483647f)
}

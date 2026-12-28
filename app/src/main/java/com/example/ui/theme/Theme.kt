package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BijouDarkColorScheme = darkColorScheme(
    primary = MarqueeAmber,
    onPrimary = CharcoalInk,
    primaryContainer = VelvetCurtainRed,
    onPrimaryContainer = TungstenBulbGlow,
    secondary = FadedTeal,
    onSecondary = TicketCream,
    secondaryContainer = MahoganyPanel,
    onSecondaryContainer = TicketCream,
    tertiary = TechnicolorCrimson,
    onTertiary = TicketCream,
    background = VelvetEspresso,
    onBackground = TicketCream,
    surface = WalnutBooth,
    onSurface = TicketCream,
    surfaceVariant = MahoganyPanel,
    onSurfaceVariant = SepiaText,
    outline = BrassTrim,
    outlineVariant = WarmEspressoBorder,
    error = TechnicolorCrimson,
    onError = TicketCream
)

private val BijouShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun BijouTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BijouDarkColorScheme,
        typography = BijouTypography,
        shapes = BijouShapes,
        content = content
    )
}

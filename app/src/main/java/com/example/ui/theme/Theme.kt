package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ZooLightColorScheme = lightColorScheme(
    primary = JungleEmerald,
    onPrimary = Color.White,
    primaryContainer = JungleMintContainer,
    onPrimaryContainer = OnJungleMint,
    secondary = SunnyGold,
    onSecondary = Color.White,
    secondaryContainer = HoneyContainer,
    onSecondaryContainer = OnHoney,
    tertiary = CoralBerry,
    onTertiary = Color.White,
    tertiaryContainer = PeachContainer,
    onTertiaryContainer = OnPeach,
    background = CreamBackground,
    onBackground = InkDark,
    surface = WarmSurface,
    onSurface = InkDark,
    surfaceVariant = SandSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = WarmOutline
)

private val ZooDarkColorScheme = darkColorScheme(
    primary = Color(0xFF4ADEA8),
    onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF0E5C42),
    onPrimaryContainer = JungleMintContainer,
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF422006),
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = HoneyContainer,
    tertiary = Color(0xFFFF8A95),
    onTertiary = Color(0xFF5F0F1C),
    tertiaryContainer = Color(0xFF881337),
    onTertiaryContainer = PeachContainer,
    background = DarkJungleBg,
    onBackground = Color(0xFFF1F5F9),
    surface = DarkJungleSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = DarkJungleVariant,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF335E4E)
)

val ZooShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun ZooMathTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ZooDarkColorScheme else ZooLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZooMathTypography,
        shapes = ZooShapes,
        content = content
    )
}

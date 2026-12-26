// VEGAM design tokens for Jetpack Compose — generated from design/tokens/tokens.json.
// Suggested package: com.vegam.ui.theme (copy into app/src/main/java/.../ui/theme when you start the frontend).
package com.vegam.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class VegamColors(
    val canvas: Color,
    val surface: Color,
    val surfaceSunk: Color,
    val ink: Color,
    val inkMuted: Color,
    val line: Color,
    val lineStrong: Color,
    val teal: Color,
    val onTeal: Color,
    val tealTint: Color,
    val tealInk: Color,
    val amber: Color,
    val onAmber: Color,
    val amberTint: Color,
    val amberInk: Color,
    val red: Color,
    val onRed: Color,
    val redTint: Color,
    val redInk: Color,
    val navy: Color,
    val scrim: Color,
    val mapLand: Color,
    val mapBlock: Color,
    val mapRoad: Color,
    val mapRoadEdge: Color,
    val mapTravelled: Color,
    val mapAccuracy: Color,
    val mapStale: Color,
    val mapHazardZone: Color,
    val mapBarrier: Color,
)

val LightVegamColors = VegamColors(
    canvas = Color(0xFFFAF7F2),
    surface = Color(0xFFFFFFFF),
    surfaceSunk = Color(0xFFF1ECE3),
    ink = Color(0xFF14213D),
    inkMuted = Color(0xFF4A5568),
    line = Color(0xFFD9D2C5),
    lineStrong = Color(0xFF8A8170),
    teal = Color(0xFF0F766E),
    onTeal = Color(0xFFFFFFFF),
    tealTint = Color(0xFFD7EEEA),
    tealInk = Color(0xFF0B4F49),
    amber = Color(0xFFB45309),
    onAmber = Color(0xFFFFFFFF),
    amberTint = Color(0xFFFCEBD3),
    amberInk = Color(0xFF7A3A00),
    red = Color(0xFFB91C1C),
    onRed = Color(0xFFFFFFFF),
    redTint = Color(0xFFFBE0DE),
    redInk = Color(0xFF7F1212),
    navy = Color(0xFF14213D),
    scrim = Color(20, 33, 61, 143),
    mapLand = Color(0xFFECE6D8),
    mapBlock = Color(0xFFE2D9C6),
    mapRoad = Color(0xFFFFFFFF),
    mapRoadEdge = Color(0xFFBCB09A),
    mapTravelled = Color(0xFF0F766E),
    mapAccuracy = Color(0xFFB91C1C),
    mapStale = Color(0xFFB45309),
    mapHazardZone = Color(0xFFFCEBD3),
    mapBarrier = Color(0xFF14213D),
)

val DarkVegamColors = VegamColors(
    canvas = Color(0xFF0E1626),
    surface = Color(0xFF16213A),
    surfaceSunk = Color(0xFF1E2B47),
    ink = Color(0xFFF3EFE8),
    inkMuted = Color(0xFFB8C0CF),
    line = Color(0xFF33415F),
    lineStrong = Color(0xFF6B7A99),
    teal = Color(0xFF2BB3A3),
    onTeal = Color(0xFF04211E),
    tealTint = Color(0xFF123D3A),
    tealInk = Color(0xFF8BE0D4),
    amber = Color(0xFFF59E0B),
    onAmber = Color(0xFF2A1600),
    amberTint = Color(0xFF3A2A0C),
    amberInk = Color(0xFFFCD38A),
    red = Color(0xFFF87171),
    onRed = Color(0xFF2B0606),
    redTint = Color(0xFF3D1414),
    redInk = Color(0xFFFECACA),
    navy = Color(0xFFF3EFE8),
    scrim = Color(0, 0, 0, 163),
    mapLand = Color(0xFF1E2B47),
    mapBlock = Color(0xFF16213A),
    mapRoad = Color(0xFF3A4A6B),
    mapRoadEdge = Color(0xFF56678C),
    mapTravelled = Color(0xFF2BB3A3),
    mapAccuracy = Color(0xFFF87171),
    mapStale = Color(0xFFF59E0B),
    mapHazardZone = Color(0xFF3A2A0C),
    mapBarrier = Color(0xFFF3EFE8),
)

object VegamDimens {
    val space1 = 4.dp; val space2 = 8.dp; val space3 = 12.dp; val space4 = 16.dp; val space6 = 24.dp; val space8 = 32.dp
    val targetMin = 48.dp      // every control
    val targetMain = 64.dp     // Start trip, SOS, I'm safe, I need help
    val criticalGap = 32.dp    // between I'm safe and I need help
}

// Roboto is the platform default; swap FontFamily.Default for a bundled Roboto + Noto Sans Tamil family if needed.
private val Sans = FontFamily.Default
val VegamTypography = Typography(
    displayLarge = TextStyle(fontFamily = Sans, fontSize = 56.sp, lineHeight = 60.sp, fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"),                                        // timer
    headlineLarge = TextStyle(fontFamily = Sans, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold),   // heading-xl
    headlineMedium = TextStyle(fontFamily = Sans, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontFamily = Sans, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = Sans, fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontFamily = Sans, fontSize = 18.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodySmall = TextStyle(fontFamily = Sans, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),     // meta: the floor
)

val VegamShapes = Shapes(
    small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(14.dp), large = RoundedCornerShape(22.dp),
)

val LocalVegamColors = staticCompositionLocalOf { LightVegamColors }

@Composable
fun VegamTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (dark) DarkVegamColors else LightVegamColors
    val scheme = if (dark) darkColorScheme(
        primary = c.teal, onPrimary = c.onTeal, error = c.red, onError = c.onRed,
        background = c.canvas, onBackground = c.ink, surface = c.surface, onSurface = c.ink, surfaceVariant = c.surfaceSunk, outline = c.lineStrong,
    ) else lightColorScheme(
        primary = c.teal, onPrimary = c.onTeal, error = c.red, onError = c.onRed,
        background = c.canvas, onBackground = c.ink, surface = c.surface, onSurface = c.ink, surfaceVariant = c.surfaceSunk, outline = c.lineStrong,
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalVegamColors provides c) {
        MaterialTheme(colorScheme = scheme, typography = VegamTypography, shapes = VegamShapes, content = content)
    }
}

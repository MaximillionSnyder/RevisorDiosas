package com.revisordiosas.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revisordiosas.app.model.Goddess

/** Paleta de la app. El widget usa los mismos colores desde res/values/colors.xml. */
object DiosaPalette {
    val BgTop = Color(0xFF171126)
    val BgBottom = Color(0xFF090711)
    val Surface = Color(0xFF171227)
    val SurfaceHigh = Color(0xFF211A37)
    val SurfaceSoft = Color(0xFF1C1630)
    val SurfaceInset = Color(0xFF130F22)
    val Outline = Color(0xFF3B315A)
    val OutlineSoft = Color(0xFF2B2445)

    val Gold = Color(0xFFF6C453)
    val GoldSoft = Color(0xFFFFE4A3)
    val GoldDeep = Color(0xFFC8952A)
    val Ink = Color(0xFF1A1430)

    val TextPrimary = Color(0xFFF5F2FF)
    val TextSecondary = Color(0xFFBAB1D5)
    val TextMuted = Color(0xFF8B82A8)
    val TextDisabled = Color(0xFF6D6488)

    val Blue = Color(0xFF62AEFF)
    val Red = Color(0xFFFF6B6B)
    val Yellow = Color(0xFFFFD166)
    val Teal = Color(0xFF5EEAD4)
    val Violet = Color(0xFF9B8CFF)
    val VioletDeep = Color(0xFF6C5CE7)
    val VioletInk = Color(0xFF241B4A)
    val Success = Color(0xFF7BE0A3)
}

fun goddessColor(goddess: Goddess): Color = when (goddess) {
    Goddess.BLUE -> DiosaPalette.Blue
    Goddess.RED -> DiosaPalette.Red
    Goddess.YELLOW -> DiosaPalette.Yellow
}

private val RevisoraColorScheme = darkColorScheme(
    primary = DiosaPalette.Gold,
    onPrimary = DiosaPalette.Ink,
    primaryContainer = Color(0xFF3A2D16),
    onPrimaryContainer = DiosaPalette.GoldSoft,
    secondary = DiosaPalette.Violet,
    onSecondary = DiosaPalette.Ink,
    secondaryContainer = Color(0xFF2E2555),
    onSecondaryContainer = DiosaPalette.TextPrimary,
    tertiary = DiosaPalette.Teal,
    onTertiary = DiosaPalette.Ink,
    background = DiosaPalette.BgBottom,
    onBackground = DiosaPalette.TextPrimary,
    surface = DiosaPalette.Surface,
    onSurface = DiosaPalette.TextPrimary,
    surfaceVariant = DiosaPalette.SurfaceHigh,
    onSurfaceVariant = DiosaPalette.TextSecondary,
    outline = DiosaPalette.Outline,
    outlineVariant = DiosaPalette.OutlineSoft,
    error = Color(0xFFFF8A8A),
    onError = DiosaPalette.Ink,
)

private val RevisoraTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 54.sp,
        lineHeight = 58.sp,
        letterSpacing = (-1.5).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.1.sp,
    ),
)

private val RevisoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun RevisoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RevisoraColorScheme,
        typography = RevisoraTypography,
        shapes = RevisoraShapes,
        content = content,
    )
}

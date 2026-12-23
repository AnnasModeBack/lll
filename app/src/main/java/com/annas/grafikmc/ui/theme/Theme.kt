package com.annas.grafikmc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BgDark = Color(0xFF050A12)
val CardDark = Color(0xFF0D1524)
val CardElevated = Color(0xFF142238)
val CardBorder = Color(0xFF233858)
val AccentEmerald = Color(0xFF10B981)
val AccentCyan = Color(0xFF38BDF8)
val AccentViolet = Color(0xFF818CF8)
val WarnAmber = Color(0xFFF59E0B)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

private val DarkScheme = darkColorScheme(
    primary = AccentEmerald,
    secondary = AccentCyan,
    background = BgDark,
    surface = CardDark,
    onPrimary = Color(0xFF042F2E),
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private val CleanTypography = Typography(
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = 0.2.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, fontSize = 12.sp)
)

@Composable
fun GrafikMCTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, typography = CleanTypography, content = content)
}

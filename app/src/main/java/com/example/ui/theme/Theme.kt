package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

object MastermindColors {
    val Bg = Color(0xFF14161A)
    val Card = Color(0xFF1E2126)
    val InputBg = Color(0xFF121317)
    val Ink = Color(0xFFF2F0EB)
    val Muted = Color(0xFFA8A49A)
    val Accent = Color(0xFFE8A33D)      // Construction Amber
    val AccentDarkInk = Color(0xFF17181C)
    val Accent2 = Color(0xFF4CAF7D)     // Blueprint Green
    val Accent2DarkInk = Color(0xFF0C2417)
    val Line = Color(0xFF33373F)
    val BlueprintBlue = Color(0xFF7EC8E3)
    val TimberBrown = Color(0xFF8A6844)
    val CoralError = Color(0xFFE86A5E)
    val InsulationPink = Color(0xFFE878A0)
    val PaperBg = Color(0xFFF5F2EA)
    val PaperInk = Color(0xFF191B1F)
    val PaperMuted = Color(0xFF555555)
    val TipGreen = Color(0xFF00C853)
}

val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
    Font(R.font.space_grotesk, FontWeight.ExtraBold)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

private val DarkColorPalette = darkColorScheme(
    primary = MastermindColors.Accent,
    onPrimary = MastermindColors.AccentDarkInk,
    secondary = MastermindColors.Accent2,
    onSecondary = MastermindColors.Accent2DarkInk,
    tertiary = MastermindColors.BlueprintBlue,
    background = MastermindColors.Bg,
    onBackground = MastermindColors.Ink,
    surface = MastermindColors.Card,
    onSurface = MastermindColors.Ink,
    surfaceVariant = MastermindColors.InputBg,
    onSurfaceVariant = MastermindColors.Muted,
    outline = MastermindColors.Line,
    error = MastermindColors.CoralError
)

val MastermindTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.5.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun MyMastermindTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorPalette,
        typography = MastermindTypography,
        content = content
    )
}

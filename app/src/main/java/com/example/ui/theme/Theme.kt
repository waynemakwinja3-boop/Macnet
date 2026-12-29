package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MacNetExtraColors(
    val isDark: Boolean,
    val surfaceElevated: Color,
    val borderSubtle: Color,
    val codeBackground: Color,
    val codeKeyword: Color,
    val codeString: Color,
    val codeNumber: Color,
    val codeComment: Color,
    val codeType: Color,
    val codeFunction: Color,
    val codeDefault: Color,
    val signalGlow: Color,
    val emeraldGlow: Color,
    val amberGlow: Color
)

private val DarkExtraColors = MacNetExtraColors(
    isDark = true,
    surfaceElevated = ObsidianElevated,
    borderSubtle = ObsidianOutlineSubtle,
    codeBackground = CodeBlockDarkBg,
    codeKeyword = CodeKeywordDark,
    codeString = CodeStringDark,
    codeNumber = CodeNumberDark,
    codeComment = CodeCommentDark,
    codeType = CodeTypeDark,
    codeFunction = CodeFunctionDark,
    codeDefault = CodeDefaultDark,
    signalGlow = SignalCyan.copy(alpha = 0.16f),
    emeraldGlow = LogicEmerald.copy(alpha = 0.16f),
    amberGlow = RegisterAmber.copy(alpha = 0.16f)
)

private val LightExtraColors = MacNetExtraColors(
    isDark = false,
    surfaceElevated = PaperElevated,
    borderSubtle = PaperOutlineSubtle,
    codeBackground = CodeBlockLightBg,
    codeKeyword = CodeKeywordDark,
    codeString = CodeStringDark,
    codeNumber = CodeNumberDark,
    codeComment = Color(0xFF94A3B8),
    codeType = CodeTypeDark,
    codeFunction = CodeFunctionDark,
    codeDefault = CodeDefaultDark,
    signalGlow = BlueprintBlue.copy(alpha = 0.12f),
    emeraldGlow = CircuitGreen.copy(alpha = 0.12f),
    amberGlow = BrassAmber.copy(alpha = 0.12f)
)

val LocalMacNetColors = staticCompositionLocalOf { DarkExtraColors }

private val DarkColorScheme = darkColorScheme(
    primary = SignalCyan,
    onPrimary = SignalCyanDark,
    primaryContainer = SignalCyanContainer,
    onPrimaryContainer = SignalCyanOnContainer,
    secondary = LogicEmerald,
    onSecondary = LogicEmeraldDark,
    secondaryContainer = LogicEmeraldContainer,
    onSecondaryContainer = LogicEmeraldOnContainer,
    tertiary = RegisterAmber,
    onTertiary = RegisterAmberDark,
    tertiaryContainer = RegisterAmberContainer,
    onTertiaryContainer = RegisterAmberOnContainer,
    background = ObsidianBg,
    onBackground = DarkOnBg,
    surface = ObsidianSurface,
    onSurface = DarkOnBg,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = AlertCoral,
    onError = AlertCoralDark,
    errorContainer = AlertCoralContainer,
    onErrorContainer = AlertCoralOnContainer
)

private val LightColorScheme = lightColorScheme(
    primary = BlueprintBlue,
    onPrimary = Color.White,
    primaryContainer = BlueprintBlueContainer,
    onPrimaryContainer = BlueprintBlueOnContainer,
    secondary = CircuitGreen,
    onSecondary = Color.White,
    secondaryContainer = CircuitGreenContainer,
    onSecondaryContainer = CircuitGreenOnContainer,
    tertiary = BrassAmber,
    onTertiary = Color.White,
    tertiaryContainer = BrassAmberContainer,
    onTertiaryContainer = BrassAmberOnContainer,
    background = PaperBg,
    onBackground = LightOnBg,
    surface = PaperSurface,
    onSurface = LightOnBg,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = PaperOutline,
    outlineVariant = PaperOutlineSubtle,
    error = LightError,
    onError = Color.White,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightErrorOnContainer
)

val MacNetShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MacNetTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalMacNetColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MacNetTypography,
            shapes = MacNetShapes,
            content = content
        )
    }
}

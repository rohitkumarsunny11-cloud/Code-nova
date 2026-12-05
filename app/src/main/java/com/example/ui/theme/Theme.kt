package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ThemeMode
import com.example.utils.SyntaxPalette

data class CodeNovaExtendedColors(
  val isDark: Boolean,
  val border: Color,
  val editorBg: Color,
  val gutterBg: Color,
  val panelBg: Color,
  val success: Color,
  val warning: Color,
  val syntax: SyntaxPalette,
)

val LocalCodeNovaColors =
  staticCompositionLocalOf {
    CodeNovaExtendedColors(
      isDark = true,
      border = NavyBorder,
      editorBg = Color(0xFF060B1A),
      gutterBg = Color(0xFF0A1124),
      panelBg = NavySurface,
      success = SuccessEmerald,
      warning = WarningAmber,
      syntax =
        SyntaxPalette(
          keyword = NeonCyan,
          string = Color(0xFFFBBF24),
          comment = Color(0xFF64748B),
          number = Color(0xFFFB7185),
          type = Color(0xFFC084FC),
          tag = Color(0xFF38BDF8),
          operator = Color(0xFFA855F7),
          searchMatchBg = Color(0x6600E5FF),
        ),
    )
  }

private val DarkColorScheme =
  darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF031720),
    primaryContainer = Color(0xFF09314A),
    onPrimaryContainer = Color(0xFFB5F5FF),
    secondary = ElectricPurple,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF2E1065),
    onSecondaryContainer = Color(0xFFE9D5FF),
    tertiary = SuccessEmerald,
    background = DeepNavy,
    onBackground = Color(0xFFF1F5F9),
    surface = NavySurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = NavyElevated,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = NavyBorder,
    error = ErrorCoral,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DaylightCyan,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = DaylightPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = Color(0xFF059669),
    background = DaylightBg,
    onBackground = InkSlate,
    surface = DaylightSurface,
    onSurface = InkSlate,
    surfaceVariant = DaylightElevated,
    onSurfaceVariant = MutedSlate,
    outline = DaylightBorder,
    error = Color(0xFFDC2626),
  )

private val CodeNovaShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
  )

@Composable
fun CodeNovaTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val useDark =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val extended =
    if (useDark) {
      CodeNovaExtendedColors(
        isDark = true,
        border = NavyBorder,
        editorBg = Color(0xFF050A17),
        gutterBg = Color(0xFF091022),
        panelBg = NavySurface,
        success = SuccessEmerald,
        warning = WarningAmber,
        syntax =
          SyntaxPalette(
            keyword = NeonCyan,
            string = Color(0xFFFCD34D),
            comment = Color(0xFF64748B),
            number = Color(0xFFFB7185),
            type = Color(0xFFC084FC),
            tag = Color(0xFF38BDF8),
            operator = ElectricPurple,
            searchMatchBg = Color(0x6600E5FF),
          ),
      )
    } else {
      CodeNovaExtendedColors(
        isDark = false,
        border = DaylightBorder,
        editorBg = Color(0xFFFBFCFF),
        gutterBg = Color(0xFFF1F5F9),
        panelBg = DaylightSurface,
        success = Color(0xFF059669),
        warning = Color(0xFFD97706),
        syntax =
          SyntaxPalette(
            keyword = DaylightCyan,
            string = Color(0xFFB45309),
            comment = Color(0xFF64748B),
            number = Color(0xFFBE123C),
            type = DaylightPurple,
            tag = Color(0xFF0369A1),
            operator = DaylightPurple,
            searchMatchBg = Color(0x440284C7),
          ),
      )
    }

  CompositionLocalProvider(LocalCodeNovaColors provides extended) {
    MaterialTheme(
      colorScheme = if (useDark) DarkColorScheme else LightColorScheme,
      typography = CodeNovaTypography,
      shapes = CodeNovaShapes,
      content = content,
    )
  }
}

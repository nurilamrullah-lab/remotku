package com.remotku.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** User-selectable theme; persisted by [com.remotku.app.data.settings.SettingsStore]. */
enum class ThemeMode(val label: String) { LIGHT("Terang"), DARK("Gelap"), SYSTEM("Ikuti Sistem") }

@Immutable
data class RemotkuPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val surfaceStrong: Color,
    val outline: Color,
    val text: Color,
    val textMuted: Color,
    val primary: Color,
    val primarySoft: Color,
    val power: Color,
    val online: Color,
    val warning: Color,
)

/** Clean light palette: soft grey canvas, white surfaces, hairline borders, one indigo accent. */
val LightPalette = RemotkuPalette(
    isDark = false,
    background = Color(0xFFF8F9FA),
    surface = Color(0xFFFFFFFF),
    surfaceMuted = Color(0xFFF1F3F5),
    surfaceStrong = Color(0xFFE9ECEF),
    outline = Color(0xFFE5E7EB),
    text = Color(0xFF111827),
    textMuted = Color(0xFF6B7280),
    primary = Color(0xFF4F46E5),
    primarySoft = Color(0xFFEEF2FF),
    power = Color(0xFFE5484D),
    online = Color(0xFF16A34A),
    warning = Color(0xFFD97706),
)

/** Dark counterpart: near-black canvas, raised slate surfaces, lighter accents for contrast. */
val DarkPalette = RemotkuPalette(
    isDark = true,
    background = Color(0xFF0F1115),
    surface = Color(0xFF1A1D24),
    surfaceMuted = Color(0xFF232731),
    surfaceStrong = Color(0xFF2E3340),
    outline = Color(0xFF2F3441),
    text = Color(0xFFF3F4F6),
    textMuted = Color(0xFF9CA3AF),
    primary = Color(0xFF818CF8),
    primarySoft = Color(0xFF272A55),
    power = Color(0xFFF0595E),
    online = Color(0xFF22C55E),
    warning = Color(0xFFF59E0B),
)

val LocalRemotkuPalette = staticCompositionLocalOf { LightPalette }

/** Theme-aware palette accessors, so screens keep using `RemotkuColors.X` in both themes. */
object RemotkuColors {
    val Background: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.background
    val Surface: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.surface
    val SurfaceMuted: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.surfaceMuted
    val SurfaceStrong: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.surfaceStrong
    val Outline: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.outline
    val Text: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.text
    val TextMuted: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.textMuted
    val Primary: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.primary
    val PrimarySoft: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.primarySoft
    val Power: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.power
    val Online: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.online
    val Warning: Color @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.warning
    val IsDark: Boolean @Composable @ReadOnlyComposable get() = LocalRemotkuPalette.current.isDark

    /** Solid fills that carry white content; identical in both themes so contrast stays fixed. */
    val Accent = Color(0xFF4F46E5)
    val PowerSolid = Color(0xFFDC2626)
    val OnSolid = Color(0xFF16A34A)
}

private val LightScheme = lightColorScheme(
    primary = LightPalette.primary,
    onPrimary = Color.White,
    primaryContainer = LightPalette.primarySoft,
    onPrimaryContainer = Color(0xFF312E81),
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = LightPalette.online,
    error = LightPalette.power,
    background = LightPalette.background,
    onBackground = LightPalette.text,
    surface = LightPalette.surface,
    onSurface = LightPalette.text,
    surfaceVariant = LightPalette.surfaceMuted,
    onSurfaceVariant = LightPalette.textMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = LightPalette.surfaceMuted,
    surfaceContainerHigh = LightPalette.surfaceMuted,
    surfaceContainerHighest = LightPalette.surfaceStrong,
    outline = Color(0xFFD1D5DB),
    outlineVariant = LightPalette.outline,
)

private val DarkScheme = darkColorScheme(
    primary = DarkPalette.primary,
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = DarkPalette.primarySoft,
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFCBD5E1),
    onSecondary = Color(0xFF1E293B),
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = DarkPalette.online,
    error = DarkPalette.power,
    background = DarkPalette.background,
    onBackground = DarkPalette.text,
    surface = DarkPalette.surface,
    onSurface = DarkPalette.text,
    surfaceVariant = DarkPalette.surfaceMuted,
    onSurfaceVariant = DarkPalette.textMuted,
    surfaceContainerLowest = DarkPalette.background,
    surfaceContainerLow = DarkPalette.surface,
    surfaceContainer = DarkPalette.surface,
    surfaceContainerHigh = DarkPalette.surfaceMuted,
    surfaceContainerHighest = DarkPalette.surfaceStrong,
    outline = Color(0xFF4B5263),
    outlineVariant = DarkPalette.outline,
)

private val base = Typography()
private val RemotkuTypography = base.copy(
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
)

private val RemotkuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun RemotkuTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val scheme = if (darkTheme) DarkScheme else LightScheme
    CompositionLocalProvider(LocalRemotkuPalette provides palette) {
        MaterialTheme(colorScheme = scheme, typography = RemotkuTypography, shapes = RemotkuShapes) {
            CompositionLocalProvider(LocalContentColor provides scheme.onBackground, content = content)
        }
    }
}

package com.remotku.app.ui.ir

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.SettingsInputAntenna
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WindPower
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.remotku.app.domain.ir.IrCategory
import com.remotku.app.ui.theme.LocalRemotkuPalette

val IrCategory.icon: ImageVector
    get() = when (this) {
        IrCategory.TV -> Icons.Outlined.Tv
        IrCategory.STB -> Icons.Outlined.SettingsInputAntenna
        IrCategory.AC -> Icons.Outlined.AcUnit
        IrCategory.PROJECTOR -> Icons.Outlined.Videocam
        IrCategory.OTT -> Icons.Outlined.Cast
        IrCategory.DVD -> Icons.Outlined.Album
        IrCategory.FAN -> Icons.Outlined.WindPower
        IrCategory.ROBOT -> Icons.Outlined.CleaningServices
        IrCategory.PURIFIER -> Icons.Outlined.WaterDrop
        IrCategory.AUDIO -> Icons.Outlined.Speaker
    }

/**
 * Per-category colours. [light]/[dark] are accents for icons and tinted keys on each theme's surfaces;
 * [heroStart]→[heroEnd] is a gradient deep enough to carry white text in both themes.
 */
data class CategoryColors(val light: Color, val dark: Color, val heroStart: Color, val heroEnd: Color)

val IrCategory.colors: CategoryColors
    get() = when (this) {
        IrCategory.TV -> CategoryColors(Color(0xFF4F46E5), Color(0xFF818CF8), Color(0xFF6366F1), Color(0xFF3730A3))
        IrCategory.STB -> CategoryColors(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF075985))
        IrCategory.AC -> CategoryColors(Color(0xFF0891B2), Color(0xFF22D3EE), Color(0xFF0891B2), Color(0xFF155E75))
        IrCategory.PROJECTOR -> CategoryColors(Color(0xFF7C3AED), Color(0xFFA78BFA), Color(0xFF8B5CF6), Color(0xFF5B21B6))
        IrCategory.OTT -> CategoryColors(Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFF3B82F6), Color(0xFF1E40AF))
        IrCategory.DVD -> CategoryColors(Color(0xFFDB2777), Color(0xFFF472B6), Color(0xFFDB2777), Color(0xFF9D174D))
        IrCategory.FAN -> CategoryColors(Color(0xFF059669), Color(0xFF34D399), Color(0xFF059669), Color(0xFF065F46))
        IrCategory.ROBOT -> CategoryColors(Color(0xFFD97706), Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFF92400E))
        IrCategory.PURIFIER -> CategoryColors(Color(0xFF0D9488), Color(0xFF2DD4BF), Color(0xFF0D9488), Color(0xFF115E59))
        IrCategory.AUDIO -> CategoryColors(Color(0xFFDC2626), Color(0xFFF87171), Color(0xFFEF4444), Color(0xFF991B1B))
    }

/** Accent readable on the current theme's surfaces. */
val IrCategory.accent: Color
    @Composable @ReadOnlyComposable get() = if (LocalRemotkuPalette.current.isDark) colors.dark else colors.light

/** Translucent container for category-coloured keys and cards. */
val IrCategory.accentContainer: Color
    @Composable @ReadOnlyComposable get() = accent.copy(alpha = if (LocalRemotkuPalette.current.isDark) 0.20f else 0.12f)

val IrCategory.heroBrush: Brush
    get() = Brush.linearGradient(listOf(colors.heroStart, colors.heroEnd))

/** Solid gradient tile with a white glyph, so categories read at a glance in either theme. */
@Composable
fun CategoryBadge(category: IrCategory, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(category.heroBrush),
        contentAlignment = Alignment.Center,
    ) {
        Icon(category.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.52f))
    }
}

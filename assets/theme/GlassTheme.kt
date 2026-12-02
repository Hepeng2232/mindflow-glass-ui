package com.example.glassui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** 主题模式：跟随系统 / 强制浅色 / 强制深色（DataStore 持久化，见 ViewModel） */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** 更紧凑、更有层次的排版：标题收紧字距，正文加高行高，营造「高级感」 */
private val CfTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = (-0.6).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 21.sp, letterSpacing = (-0.4).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, letterSpacing = (-0.1).sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 10.sp, letterSpacing = 0.2.sp),
)

/**
 * Glass UI 主题：由「配色主题 + 深浅模式」共同决定。
 * 所有页面通过 [cf] 取设计 token（背景/卡片/描边/文字层级/主题色），
 * Material 组件的 primary / surface 等也同步映射，保证第三方组件不跑偏。
 */
@Composable
fun GlassAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: ThemePalette = ThemePalette.AURORA,
    content: @Composable () -> Unit,
) {
    val cf = remember(darkTheme, palette) { cfColorsFor(palette, darkTheme) }
    val scheme = remember(cf) {
        if (cf.dark) {
            darkColorScheme(
                primary = cf.accent,
                onPrimary = cf.onAccent,
                primaryContainer = cf.accentSoft,
                onPrimaryContainer = cf.accent,
                secondary = cf.accent,
                onSecondary = cf.onAccent,
                background = cf.bgBottom,
                onBackground = cf.textPrimary,
                surface = cf.bgBottom,
                onSurface = cf.textPrimary,
                surfaceVariant = cf.cardAlt,
                onSurfaceVariant = cf.textSecondary,
                surfaceContainerLowest = cf.bgBottom,
                surfaceContainerLow = cf.cardAlt,
                surfaceContainer = cf.card,
                surfaceContainerHigh = cf.card,
                surfaceContainerHighest = cf.cardAlt,
                outline = cf.border,
                outlineVariant = cf.border,
                error = cf.danger,
                onError = Color.White,
            )
        } else {
            lightColorScheme(
                primary = cf.accent,
                onPrimary = cf.onAccent,
                primaryContainer = cf.accentSoft,
                onPrimaryContainer = cf.accent,
                secondary = cf.accent,
                onSecondary = cf.onAccent,
                background = cf.bgBottom,
                onBackground = cf.textPrimary,
                surface = cf.bgBottom,
                onSurface = cf.textPrimary,
                surfaceVariant = cf.cardAlt,
                onSurfaceVariant = cf.textSecondary,
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = cf.cardAlt,
                surfaceContainer = cf.card,
                surfaceContainerHigh = cf.card,
                surfaceContainerHighest = cf.cardAlt,
                outline = cf.border,
                outlineVariant = cf.border,
                error = cf.danger,
                onError = Color.White,
            )
        }
    }

    CompositionLocalProvider(LocalCfColors provides cf) {
        MaterialTheme(colorScheme = scheme, typography = CfTypography, content = content)
    }
}

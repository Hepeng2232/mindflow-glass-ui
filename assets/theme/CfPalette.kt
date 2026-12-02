package com.example.glassui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 配色主题（用户可在「我的 → 主题外观」中切换，DataStore 持久化）。
 * 每个主题同时提供浅色/深色两套 token，保证对比度与观感一致。
 */
enum class ThemePalette(val label: String, val tagline: String) {
    AURORA("极光紫", "冷静 · 克制"),
    OCEAN("深海蓝", "通透 · 理性"),
    JADE("青瓷绿", "清雅 · 低饱和"),
    SUNSET("暮霞橙", "温暖 · 醒目"),
    GRAPHITE("曜石黑", "中性 · 高级"),
}

/**
 * Glass UI 设计 token：把「背景/卡片/描边/正文层级/主题色」从具体色值里抽出来，
 * 所有页面只消费 token，从而支持深浅色 + 多配色主题，避免深色模式下出现白底黑字。
 */
@Immutable
data class CfColors(
    val dark: Boolean,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroDeep: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val card: Color,
    val cardAlt: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val info: Color,
    val navSurface: Color,
)

private data class PaletteSeed(
    val lightAccent: Color,
    val darkAccent: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroDeep: Color,
    val lightBgTop: Color,
    val darkBgTop: Color,
    val darkCard: Color,
)

private fun seedOf(palette: ThemePalette): PaletteSeed = when (palette) {
    ThemePalette.AURORA -> PaletteSeed(
        lightAccent = Color(0xFF5A4BF0),
        darkAccent = Color(0xFFA99DFF),
        heroStart = Color(0xFF6E5CF5),
        heroEnd = Color(0xFF4A3BD6),
        heroDeep = Color(0xFF362CA8),
        lightBgTop = Color(0xFFF4F1FF),
        darkBgTop = Color(0xFF141221),
        darkCard = Color(0xFF1A1827),
    )

    ThemePalette.OCEAN -> PaletteSeed(
        lightAccent = Color(0xFF2F6FED),
        darkAccent = Color(0xFF7FB0FF),
        heroStart = Color(0xFF3B7BF0),
        heroEnd = Color(0xFF2050C6),
        heroDeep = Color(0xFF173FA6),
        lightBgTop = Color(0xFFEEF5FF),
        darkBgTop = Color(0xFF0E1621),
        darkCard = Color(0xFF151D2A),
    )

    ThemePalette.JADE -> PaletteSeed(
        lightAccent = Color(0xFF0E9F7E),
        darkAccent = Color(0xFF5FE0BD),
        heroStart = Color(0xFF17B48C),
        heroEnd = Color(0xFF0B7A63),
        heroDeep = Color(0xFF075B4A),
        lightBgTop = Color(0xFFEDFAF4),
        darkBgTop = Color(0xFF0D1714),
        darkCard = Color(0xFF14201C),
    )

    ThemePalette.SUNSET -> PaletteSeed(
        lightAccent = Color(0xFFE05A32),
        darkAccent = Color(0xFFFFA07A),
        heroStart = Color(0xFFF07A45),
        heroEnd = Color(0xFFD8452E),
        heroDeep = Color(0xFFA72E1F),
        lightBgTop = Color(0xFFFFF3EC),
        darkBgTop = Color(0xFF1B120F),
        darkCard = Color(0xFF241917),
    )

    ThemePalette.GRAPHITE -> PaletteSeed(
        lightAccent = Color(0xFF2B2F3A),
        darkAccent = Color(0xFFDDE1E9),
        heroStart = Color(0xFF3D424F),
        heroEnd = Color(0xFF1F232C),
        heroDeep = Color(0xFF11141A),
        lightBgTop = Color(0xFFF2F3F6),
        darkBgTop = Color(0xFF101114),
        darkCard = Color(0xFF1A1B1F),
    )
}

/** 由主题 + 深浅模式生成完整 token 表 */
fun cfColorsFor(palette: ThemePalette, dark: Boolean): CfColors {
    val s = seedOf(palette)
    return if (!dark) {
        CfColors(
            dark = false,
            accent = s.lightAccent,
            accentSoft = s.lightAccent.copy(alpha = 0.10f),
            onAccent = Color.White,
            heroStart = s.heroStart,
            heroEnd = s.heroEnd,
            heroDeep = s.heroDeep,
            bgTop = s.lightBgTop,
            bgBottom = Color(0xFFF8F9FC),
            card = Color.White,
            cardAlt = Color(0xFFF3F4F9),
            border = Color(0x1410131F),
            textPrimary = Color(0xFF11131C),
            textSecondary = Color(0xFF5C6172),
            textTertiary = Color(0xFF9BA0AF),
            success = Color(0xFF12A05C),
            warning = Color(0xFFD97706),
            danger = Color(0xFFE5484D),
            info = Color(0xFF2F6FED),
            navSurface = Color.White,
        )
    } else {
        CfColors(
            dark = true,
            accent = s.darkAccent,
            accentSoft = s.darkAccent.copy(alpha = 0.16f),
            onAccent = Color(0xFF0B0C10),
            heroStart = s.heroStart,
            heroEnd = s.heroEnd,
            heroDeep = s.heroDeep,
            bgTop = s.darkBgTop,
            bgBottom = Color(0xFF0B0C0F),
            card = s.darkCard,
            cardAlt = Color(0xFF23252C),
            border = Color(0x1FFFFFFF),
            textPrimary = Color(0xFFF2F3F7),
            textSecondary = Color(0xFFA3A8B5),
            textTertiary = Color(0xFF6E7382),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            danger = Color(0xFFF87171),
            info = Color(0xFF60A5FA),
            navSurface = Color(0xFF15161B),
        )
    }
}

val LocalCfColors = compositionLocalOf { cfColorsFor(ThemePalette.AURORA, false) }

/** 页面内取 token：val cf = cf() */
@androidx.compose.runtime.Composable
fun cf(): CfColors = LocalCfColors.current

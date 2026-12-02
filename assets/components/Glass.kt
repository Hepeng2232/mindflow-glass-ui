package com.example.glassui.ui

import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.glassui.theme.CfColors
import com.example.glassui.theme.cf

/**
 * 玻璃态基础件（视觉层，不改任何尺寸/间距/布局）。
 *
 * 做法参考 glassmorphism 设计系统：卡片不再是纯色实心板，而是
 * 1) 半透明白色 tint（上亮下暗，模拟光从顶部穿过玻璃）
 * 2) 主题色柔光（左上角，模拟透过玻璃看到的环境彩光）
 * 3) 顶部 1dp 内高光（玻璃边缘反光）
 * 4) 渐变描边（上亮下暗，玻璃厚度感）
 *
 * 背后由 [AppBackdrop] 提供全屏渐变 + 漂浮光斑，所以玻璃面透出的是真实环境光。
 */
@Composable
internal fun Modifier.glassFill(
    shape: Shape? = null,
    strong: Boolean = false,
    tintScale: Float = 1f,
    c: CfColors = cf(),
): Modifier {
    val base = if (shape != null) this.clip(shape) else this
    // 深色：白透 6%~16%；浅色：白透 52%~88%
    // 基底：中间几乎全透（只压一层极淡的色保证文字对比）
    val baseTop = (if (c.dark) (if (strong) 0.055f else 0.038f) else (if (strong) 0.50f else 0.36f)) * tintScale
    val baseBottom = (if (c.dark) (if (strong) 0.020f else 0.014f) else (if (strong) 0.34f else 0.24f)) * tintScale
    // 边缘磨砂：四边向内衰减的雾面，中心保持通透
    val rimAlpha = (if (c.dark) (if (strong) 0.42f else 0.30f) else (if (strong) 0.85f else 0.62f)) * tintScale
    val highlight = if (c.dark) 0.22f else 0.62f
    val glowAlpha = if (c.dark) 0.10f else 0.07f
    val edgeShade = if (c.dark) 0.09f else 0.045f
    val accent = c.accent

    return base.drawBehind {
        // ① 薄基底
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = baseTop),
                    Color.White.copy(alpha = baseBottom),
                ),
                startY = 0f,
                endY = size.height,
            ),
            size = Size(size.width, size.height),
        )
        // ② 模糊的边缘线：只在内沿 2dp 内发一层柔光，中间完全通透
        val rim = 2.2.dp.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = rimAlpha), Color.Transparent),
                startY = 0f,
                endY = rim,
            ),
            size = Size(size.width, rim),
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = rimAlpha * 0.55f)),
                startY = size.height - rim,
                endY = size.height,
            ),
            topLeft = Offset(0f, size.height - rim),
            size = Size(size.width, rim),
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.White.copy(alpha = rimAlpha * 0.75f), Color.Transparent),
                startX = 0f,
                endX = rim,
            ),
            size = Size(rim, size.height),
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = rimAlpha * 0.75f)),
                startX = size.width - rim,
                endX = size.width,
            ),
            topLeft = Offset(size.width - rim, 0f),
            size = Size(rim, size.height),
        )
        // ③ 左上角主题色柔光（透过玻璃的彩色环境光）
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = glowAlpha), Color.Transparent),
                center = Offset(size.width * 0.10f, -size.height * 0.10f),
                radius = size.width * 0.95f,
            ),
            size = Size(size.width, size.height),
        )
        // ④ 顶部内高光：1dp 白线 + 向下快速衰减
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = highlight), Color.Transparent),
                startY = 0f,
                endY = 1.6.dp.toPx(),
            ),
            size = Size(size.width, 1.6.dp.toPx()),
        )
        // ⑤ 底部内阴影：玻璃有厚度，下沿略沉
        val shadeBand = (size.height * 0.16f).coerceAtLeast(1f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = edgeShade)),
                startY = size.height - shadeBand,
                endY = size.height,
            ),
            topLeft = Offset(0f, size.height - shadeBand),
            size = Size(size.width, shadeBand),
        )
    }
}

/**
 * 玻璃光泽：只叠加光，不盖底色。
 * 用于本身已有渐变的彩色面（如首页 AI 卡），让它在彩色上也有"玻璃"的反射感。
 */
@Composable
internal fun Modifier.glassSheen(shape: Shape? = null, c: CfColors = cf()): Modifier {
    val base = if (shape != null) this.clip(shape) else this
    return base.drawBehind {
        // 顶部 1/3 的柔和高光（模拟光线从上方掠过玻璃面）
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (c.dark) 0.14f else 0.30f),
                    Color.White.copy(alpha = 0.04f),
                    Color.Transparent,
                ),
                startY = 0f,
                endY = size.height * 0.55f,
            ),
            size = Size(size.width, size.height * 0.55f),
        )
        // 左上到右下的斜向反光带
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                start = Offset(0f, 0f),
                end = Offset(size.width * 0.75f, size.height * 0.9f),
            ),
            size = Size(size.width, size.height),
        )
    }
}

/** 玻璃边缘：1dp 渐变描边（上亮下暗），替代原来纯 token 色的细边框 */
@Composable
internal fun Modifier.glassBorder(
    shape: Shape,
    c: CfColors = cf(),
    width: Dp = 1.dp,
    highlightScale: Float = 1f,
): Modifier {
    val hi = Color.White.copy(alpha = ((if (c.dark) 0.30f else 0.95f) * highlightScale).coerceAtMost(1f))
    val mid = Color.White.copy(alpha = ((if (c.dark) 0.12f else 0.40f) * highlightScale).coerceAtMost(1f))
    val lo = if (c.dark) {
        Color.White.copy(alpha = (0.03f * highlightScale).coerceAtMost(1f))
    } else {
        Color.Black.copy(alpha = (0.075f * highlightScale).coerceAtMost(1f))
    }
    return this.border(
        width = width,
        brush = Brush.verticalGradient(listOf(hi, mid, lo)),
        shape = shape,
    )
}

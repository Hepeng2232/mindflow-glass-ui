package com.example.glassui.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.glassui.theme.cf
import kotlin.math.PI
import kotlin.math.sin

/**
 * 全局动态背景：竖向渐变 + 三个缓慢漂浮的光斑 + 极淡点阵。
 *
 * 每个页面根据路由取不同的光斑色（首页用主色、通知用信息色、任务用成功色、我的用次色），
 * 颜色全部来自当前主题 token，所以切配色/深浅色时会自然跟着变。
 * 只在 App 根容器里画一次，页面自身不再画背景，避免重复绘制。
 */
@Composable
fun AppBackdrop(route: String, modifier: Modifier = Modifier) {
    val c = cf()
    val palette = c

    val transition = rememberInfiniteTransition(label = "backdrop")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24_000, easing = LinearEasing),
        ),
        label = "backdropProgress",
    )

    val seed = when (route) {
        "notifications" -> c.info
        "tasks" -> c.success
        "profile" -> c.heroEnd
        else -> c.heroStart
    }
    val blobAlpha = if (c.dark) 0.30f else 0.30f
    val dotAlpha = if (c.dark) 0.10f else 0.085f

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(c.bgTop, c.bgBottom),
                startY = 0f,
                endY = size.height * 1.15f,
            ),
            size = Size(size.width, size.height),
        )

        val angle = progress * 2f * PI.toFloat()
        // 主光斑：右上缓慢画圈
        drawSoftBlob(
            center = Offset(
                x = size.width * (0.78f + 0.06f * sin(angle)),
                y = size.height * (0.16f + 0.04f * sin(angle + 1.2f)),
            ),
            radius = size.width * 0.62f,
            color = seed,
            alpha = blobAlpha,
        )
        // 副光斑：左下反向漂移
        drawSoftBlob(
            center = Offset(
                x = size.width * (0.16f + 0.05f * sin(angle + 2.4f)),
                y = size.height * (0.62f + 0.05f * sin(angle + 0.6f)),
            ),
            radius = size.width * 0.55f,
            color = palette.heroEnd,
            alpha = blobAlpha * 0.8f,
        )
        // 第三块：底部点缀
        drawSoftBlob(
            center = Offset(
                x = size.width * (0.55f + 0.10f * sin(angle + 4.0f)),
                y = size.height * (0.94f + 0.03f * sin(angle + 3.0f)),
            ),
            radius = size.width * 0.48f,
            color = palette.accent,
            alpha = blobAlpha * 0.55f,
        )

        // 点阵：极淡，给空白区域一点织物感
        val step = 30.dp.toPx()
        val dotColor = c.textPrimary.copy(alpha = dotAlpha)
        var y = step
        while (y < size.height) {
            var x = step
            while (x < size.width) {
                drawCircle(color = dotColor, radius = 1.1f, center = Offset(x, y))
                x += step
            }
            y += step
        }
    }
}

/** 用径向渐变模拟柔光斑：中心实、边缘透明 */
private fun DrawScope.drawSoftBlob(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = alpha),
                color.copy(alpha = alpha * 0.45f),
                Color.Transparent,
            ),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

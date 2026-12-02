// From Uiverse.io by arghyaBiswasDev - https://uiverse.io/arghyaBiswasDev/shaggy-ape-11
// MIT License, Copyright (c) arghyaBiswasDev (Arghya Biswas)
//
// 该组件的 Compose 复刻版：CSS 里的 3.5em×2em 胶囊、1px #ADB5BD 描边、#007BFF 选中态、
// 0.4s 过渡、滑块 1.4em 行程 1.4em 全部保留；em = 12dp 以适配手机列表行高。
// 用法与 Material3 的 Switch 近似：ShaggySwitch(checked, onCheckedChange, modifier, enabled)。
package com.example.glassui.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** CSS 里 .switch 的三种颜色，全部照抄 */
private val TrackIdle = Color(0xFFFFFFFF)
private val BorderIdle = Color(0xFFADB5BD)
private val ThumbIdle = Color(0xFFADB5BD)
private val AccentBlue = Color(0xFF007BFF)

/** 默认 1em = 12dp：轨道 42×24dp，滑块 16.8dp */
private val DefaultEm: Dp = 12.dp

@Composable
fun ShaggySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    em: Dp = DefaultEm,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val spec = tween<Color>(durationMillis = 400)
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> AccentBlue.copy(alpha = 0.5f)
            !enabled -> TrackIdle.copy(alpha = 0.5f)
            checked -> AccentBlue
            else -> TrackIdle
        },
        animationSpec = spec,
        label = "shaggy-track",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> BorderIdle.copy(alpha = 0.4f)
            checked -> AccentBlue
            else -> BorderIdle
        },
        animationSpec = spec,
        label = "shaggy-border",
    )
    val thumbColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> Color.White.copy(alpha = 0.7f)
            !enabled -> ThumbIdle.copy(alpha = 0.5f)
            checked -> Color.White
            else -> ThumbIdle
        },
        animationSpec = spec,
        label = "shaggy-thumb",
    )

    val width = em * 3.5f
    val height = em * 2f
    val thumbSize = em * 1.4f
    val insetX = em * 0.27f
    val insetY = em * 0.25f
    val travel = em * 1.4f

    // 若本行所在界面是深色主题，白色轨道会太扎眼，这里按主题把底色压暗一档
    val dark = MaterialTheme.colorScheme.background.luminanceIsDark()
    val resolvedTrack = if (dark && !checked) Color(0xFF2A2F36) else trackColor

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) insetX + travel else insetX,
        animationSpec = tween(durationMillis = 400),
        label = "shaggy-offset",
    )

    Canvas(
        modifier = modifier
            .size(width = width, height = height)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interaction,
                indication = null,
                onValueChange = onCheckedChange,
            ),
    ) {
        val h = size.height
        val w = size.width
        val stroke = 1.dp.toPx()
        val radius = CornerRadius(h / 2f, h / 2f)

        // 轨道（先铺色，再描边；描边内缩半个线宽，避免被裁一半）
        drawRoundRect(
            color = resolvedTrack,
            size = Size(w - stroke, h - stroke),
            topLeft = Offset(stroke / 2f, stroke / 2f),
            cornerRadius = CornerRadius((h - stroke) / 2f, (h - stroke) / 2f),
        )
        drawRoundRect(
            color = borderColor,
            size = Size(w - stroke, h - stroke),
            topLeft = Offset(stroke / 2f, stroke / 2f),
            cornerRadius = CornerRadius((h - stroke) / 2f, (h - stroke) / 2f),
            style = Stroke(width = stroke),
        )

        // 滑块
        val thumbPx = thumbSize.toPx()
        val cx = thumbOffset.toPx() + thumbPx / 2f
        val cy = h - insetY.toPx() - thumbPx / 2f
        drawCircle(color = thumbColor, radius = thumbPx / 2f, center = Offset(cx, cy))

        // input:focus + .slider → box-shadow: 0 0 1px #007BFF
        if (pressed && enabled) {
            drawCircle(
                color = AccentBlue.copy(alpha = 0.25f),
                radius = thumbPx / 2f + 2.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

private fun Color.luminanceIsDark(): Boolean {
    val l = 0.2126f * red + 0.7152f * green + 0.0722f * blue
    return l < 0.35f
}

/*
 * From Uiverse.io by lenin55 - https://uiverse.io/lenin55/fast-chicken-43
 * MIT License, Copyright (c) lenin55 (Lenin Mariya Joseph)
 *
 * 原版是 HTML+CSS（.cl-toggle-switch / .cl-switch / span::before / span::after）：
 * - 轨道 span::before：36×14，圆角 7，未选中 rgba(0,0,0,.38)，选中 #85b8b7
 * - 滑块 span::after：20 圆，白/选中 #018786，top 2、right 16，
 *   阴影 `0 3px 1px -2px rgba(0,0,0,.2), 0 2px 2px 0 rgba(0,0,0,.14), 0 1px 5px 0 rgba(0,0,0,.12)`
 * - 选中时 `transform: translateX(16px)`，轨道与滑块都走 0.2s 过渡
 * - input 是 40×40 的半透明圆（hover .04 / focus .12 / hover+focus .16），
 *   这里用按压缩放圆环复刻同样的水波底
 * - disabled：轨道 #ddd，选中轨道 #bfdbda，选中滑块 #61b5b4
 *
 * 这里用 Compose Canvas 重写：固定 dp 尺寸（轨道 36×14、滑块 20、行程 16），
 * 外层留 40dp 的触摸/水波区域以贴合 Material 手感。
 */
package com.example.glassui.ui

import android.graphics.BlurMaskFilter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp

/** 轨道尺寸（对应 CSS 的 36×14 / 圆角 7） */
private val TrackWidth = 36.dp
private val TrackHeight = 14.dp
private val TrackRadius = 7.dp

/** 滑块直径与行程（对应 CSS 20px 圆 + translateX(16px)） */
private val ThumbSize = 20.dp
private val ThumbTravel = 16.dp

/** 触摸/水波区（对应 CSS input 的 40×40 圆） */
private val TouchSize = 40.dp

private val TrackOffAlpha = 0.38f
private val TrackOn = Color(0xFF85B8B7)
private val TrackDisabled = Color(0xFFDDDDDD)
private val TrackDisabledOn = Color(0xFFBFDBDA)
private val ThumbOff = Color.White
private val ThumbOn = Color(0xFF018786)
private val ThumbDisabledOn = Color(0xFF61B5B4)

/**
 * Uiverse「fast-chicken-43」开关的 Compose 版本，接口与原 `UiverseSwitch` 保持一致，
 * 供「我的」页的 [MenuToggleRow] 使用。
 */
@Composable
fun ClToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "cl-toggle",
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    // 未选中轨道：浅色主题下即 CSS 的 rgba(0,0,0,.38)，深色主题自动换成 onSurface 的半透明
    val onSurfaceTrack = MaterialTheme.colorScheme.onSurface.copy(alpha = TrackOffAlpha)
    // 轨道色：未选中 → 选中 #85b8b7
    val trackColor = when {
        !enabled && checked -> TrackDisabledOn
        !enabled -> TrackDisabled
        else -> lerp(onSurfaceTrack, TrackOn, progress)
    }
    val thumbColor = when {
        !enabled && checked -> ThumbDisabledOn
        !enabled -> ThumbOff
        else -> lerp(ThumbOff, ThumbOn, progress)
    }

    Canvas(
        modifier = modifier
            .size(TouchSize)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interaction,
                indication = null,
                onValueChange = onCheckedChange,
            ),
    ) {
        val w = size.width
        val h = size.height
        val trackW = TrackWidth.toPx()
        val trackH = TrackHeight.toPx()
        val trackR = TrackRadius.toPx()
        val thumbR = ThumbSize.toPx() / 2f
        val travel = ThumbTravel.toPx()

        val trackLeft = (w - trackW) / 2f
        val trackTop = (h - trackH) / 2f
        val thumbCx = trackLeft + thumbR + travel * progress
        val thumbCy = h / 2f

        // ---- 水波底：只在按下时出现（CSS 的 :active；静止时不画任何圆底，避免拉杆周围出现黑圈）----
        val rippleAlpha = if (enabled && pressed) 0.12f else 0f
        if (rippleAlpha > 0f) {
            drawCircle(
                color = Color.Black.copy(alpha = rippleAlpha),
                radius = TouchSize.toPx() / 2f,
                center = Offset(w / 2f, h / 2f),
            )
        }

        // ---- 轨道 ----
        drawRoundRect(
            color = trackColor,
            topLeft = Offset(trackLeft, trackTop),
            size = Size(trackW, trackH),
            cornerRadius = CornerRadius(trackR, trackR),
        )

        // ---- 滑块：只留一层极淡的下投阴影，让白点在浅色卡片上还能看出边界（不是黑圈）----
        if (enabled) {
            val shadow = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                maskFilter = BlurMaskFilter(3.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                color = Color.Black.copy(alpha = 0.22f).toArgb()
            }
            drawContext.canvas.nativeCanvas.drawCircle(thumbCx, thumbCy + 1.2.dp.toPx(), thumbR, shadow)
            // 边缘再压一层极淡的描边，浅色主题下白点边界更清楚
            drawCircle(
                color = Color.Black.copy(alpha = 0.06f),
                radius = thumbR,
                center = Offset(thumbCx, thumbCy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.5.dp.toPx()),
            )
        }
        drawCircle(color = thumbColor, radius = thumbR, center = Offset(thumbCx, thumbCy))
    }
}

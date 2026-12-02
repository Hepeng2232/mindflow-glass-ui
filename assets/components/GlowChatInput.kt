/*
 * From Uiverse.io by Lakshay-art - https://uiverse.io/Lakshay-art/curvy-earwig-22
 * MIT License, Copyright (c) Lakshay-art (Lakshay Gupta)
 *
 * 原版是 HTML+CSS 的多层 conic-gradient 描边输入框：
 * - .glow：外层 999px conic 渐变 + blur(30px) + opacity .4
 * - .darkBorderBg ×3：conic 渐变（#18116a / #6e1b60）blur(3px)、圆角 12
 * - .white：conic 渐变（#a099d8 / #dfa2da）blur(2px)、圆角 10
 * - .border：conic 渐变（#1c191c / #402fb5 / #cf30aa）blur(.5px)、圆角 11
 * - #main：底色 #010201、56 高、圆角 10、左右内边距 59
 * - #pink-mask：左上角 #cf30aa 模糊光斑，hover 时淡出
 * - #filter-icon / .filterBorder：右上 40×38 渐变圆角块 + 旋转描边
 * - hover / focus-within 时各层 conic 渐变持续旋转
 *
 * Compose 复刻要点：
 * - 每层用 Canvas 画 sweepGradient 描边 + Modifier.blur()，描边内缩半个线宽，
 *   并 clip 到对应圆角，避免模糊溢出造成的「边角多一块」瑕疵
 * - 整层匀速旋转；聚焦时粉斑淡出
 * - 右上角图标位改为发送按钮（箭头 / 加载圈），点击只发送，不再放装饰图标
 */
package com.example.glassui.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


/** CSS 里 #main 的高度与圆角 */
private val FieldHeight = 56.dp
private val FieldRadius = 10.dp

/**
 * Uiverse「curvy-earwig-22」发光输入框的 Compose 版本（发送按钮已内置在右侧）。
 */
@Composable
fun GlowChatInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    thinking: Boolean = false,
    canSend: Boolean = value.isNotBlank() && !thinking,
    onSend: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }

    val spin = rememberInfiniteTransition(label = "glowSpin")
    val angle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "glowAngle",
    )
    // 流光相位：0→1 循环，一个周期把色带平移一整个宽度
    val flow by rememberInfiniteTransition(label = "flowSpin").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "flowPhase",
    )
    val pinkAlpha by animateFloatAsState(
        targetValue = if (focused) 0f else 1f,
        animationSpec = tween(durationMillis = 500),
        label = "pinkMask",
    )

    val sendInteraction = remember { MutableInteractionSource() }
    val pressed by sendInteraction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && canSend) 0.92f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "sendPress",
    )

    Box(modifier = modifier.height(FieldHeight), contentAlignment = Alignment.Center) {
        // ---- #main：真正的输入区 ----
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(1.5.dp)
                .clip(RoundedCornerShape(FieldRadius))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0A0B12).copy(alpha = 0.88f),
                            Color(0xFF04050A).copy(alpha = 0.94f),
                        ),
                    ),
                )
                .onFocusChanged { focused = it.isFocused },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFFD6D6E6),
                modifier = Modifier
                    .padding(start = 18.dp)
                    .size(19.dp),
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) {
                    Text(placeholder, fontSize = 14.sp, color = Color(0xFFC0B9C0))
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    textStyle = TextStyle(
                        fontSize = 15.sp,
                        color = Color.White,
                        lineHeight = 20.sp,
                    ),
                    cursorBrush = SolidColor(Color(0xFFDFA2DA)),
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
                    // 垂直居中：单行时贴在 56dp 输入框的中线上，换到两行也不会顶到上沿
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),

                )
                // #pink-mask：左上角的粉色光斑（径向渐变），聚焦后淡出
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .graphicsLayer {
                            // CSS: left 5px / 贴左侧偏上，柔和一点，别在空态时糊成一团
                            translationX = (-10).dp.toPx()
                            translationY = (-4).dp.toPx()
                        }
                        .size(width = 64.dp, height = 40.dp)
                        .alpha(pinkAlpha * 0.30f)
                        .background(
                            Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.00f to Color(0xFFCF30AA),
                                    0.45f to Color(0x66CF30AA),
                                    1.00f to Color.Transparent,
                                ),
                            ),
                        ),
                )
            }

            // 原 #filter-icon 的位置：发送按钮（箭头 / 加载圈），仍保留那圈旋转描边
            Box(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(width = 40.dp, height = 40.dp)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (canSend) {
                            Brush.linearGradient(
                                listOf(Color(0xFF2A1F6E), Color(0xFF0A0916), Color(0xFF3B1E63)),
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(Color(0xFF161329), Color.Black, Color(0xFF1D1B4B)),
                            )
                        },
                    )
                    .clickable(
                        interactionSource = sendInteraction,
                        indication = null,
                        enabled = canSend,
                    ) { onSend() },
                contentAlignment = Alignment.Center,
            ) {
                GlowRing(
                    stops = listOf(
                        0.00f to Color.Transparent,
                        0.25f to Color(0xFF3D3A4F),
                        0.50f to Color.Transparent,
                        0.50f to Color.Transparent,
                        0.75f to Color(0xFF3D3A4F),
                        1.00f to Color.Transparent,
                    ),
                    stroke = 1.dp,
                    radius = 10.dp,
                    blur = 0f.dp,
                    angle = angle,
                    modifier = Modifier.fillMaxSize(),
                )
                if (thinking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        color = Color(0xFFDFA2DA),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        Icons.Rounded.ArrowUpward,
                        contentDescription = "发送",
                        tint = if (canSend) Color.White else Color(0xFF6E6A76),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // ---- 多色渐变流光描边（替代原来的外层光晕动画）----
        FlowingBorder(
            phase = flow,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(FieldRadius)),
        )
    }
}

/**
 * 绕边框奔跑的流光：一圈 sweep 渐变里放两颗「白核 + 彩色拖尾」的光点，
 * 靠旋转颜色相位（而不是旋转图形）实现，所以永远贴住圆角、不会甩出裁剪区。
 */
@Composable
private fun FlowingBorder(phase: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokePx = 2.1.dp.toPx()
        val half = strokePx / 2f
        val r = (FieldRadius.toPx() - half).coerceAtLeast(0f)
        val topLeft = Offset(half, half)
        val drawSize = Size(w - strokePx, h - strokePx)
        val corner = CornerRadius(r, r)

        // 两段同色带首尾相接：平移一个色带宽度后画面与起始帧完全重合，循环无跳变
        val shift = phase * w
        val brush = Brush.linearGradient(
            colors = FlowPalette,
            start = Offset(shift - w, 0f),
            end = Offset(shift + w, h),
        )

        // 只画外侧那一条线，不做外扩辉光
        drawRoundRect(
            brush = brush,
            topLeft = topLeft,
            size = drawSize,
            cornerRadius = corner,
            style = Stroke(width = strokePx),
        )
    }
}

/** 流光的色带：两个完整周期，配合半个宽度的平移做成无缝循环 */
private val FlowPalette = listOf(
    Color(0xFF5B8CFF),
    Color(0xFF9B6BFF),
    Color(0xFFFF6BCB),
    Color(0xFF45E0C8),
    Color(0xFF5B8CFF),
    Color(0xFF9B6BFF),
    Color(0xFFFF6BCB),
    Color(0xFF45E0C8),
)

/**
 * 一层圆角 conic 描边：sweepGradient + 旋转 + 模糊。
 * 描边内缩半个线宽，模糊后再裁到同半径圆角，避免圆角处出现多余色块。
 */
@Composable
private fun GlowRing(
    stops: List<Pair<Float, Color>>,
    stroke: Dp,
    radius: Dp,
    blur: Dp,
    angle: Float,
    modifier: Modifier = Modifier,
    clipToShape: Boolean = true,
) {
    var outer = modifier
    if (blur > 0.dp) outer = outer.blur(blur)
    if (clipToShape) outer = outer.clip(RoundedCornerShape(radius))

    Canvas(modifier = outer) {
        val strokePx = stroke.toPx()
        val half = strokePx / 2f
        val corner = CornerRadius(
            (radius.toPx() - half).coerceAtLeast(0f),
            (radius.toPx() - half).coerceAtLeast(0f),
        )
        val brush = Brush.sweepGradient(colorStops = stops.toTypedArray())
        rotate(degrees = angle, pivot = Offset(size.width / 2f, size.height / 2f)) {
            drawRoundRect(
                brush = brush,
                topLeft = Offset(half, half),
                size = Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = corner,
                style = Stroke(width = strokePx),
            )
        }
    }
}

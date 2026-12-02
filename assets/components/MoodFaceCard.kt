/*
 * From Uiverse.io by preet_7613 - https://uiverse.io/preet_7613/new-cougar-63
 * MIT License, Copyright (c) preet_7613 (Preet)
 *
 * 原版是一段 SVG 简笔画人脸（viewBox 320×380）+ CSS keyframes：
 * - .face__eyes：入场时从 translateY(112.5) 落到 15（1s / delay .3s，forwards）
 * - .face__eye-lid / .face__pupil：4s 循环，42.5% 处眨眼（下移 17.5 并收 pupil dashoffset）
 * - pupil 在 12.5%~25%、62.5%~75% 区间左右扫视（translateX -35）
 * - .face__mouth-left/right：dash 102/102，50% 后从 ±102 收到 0（画出嘴角）
 * - .face__nose：translateY 0 → 22.5
 *
 * Compose 版本：用 Canvas + Path 复刻同样的折线/圆角矩形/三次贝塞尔，
 * 横向按卡片宽度缩放（基准 320×380），入场动画走一次，眨眼与扫视按 4s 循环。
 */
package com.example.glassui.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.example.glassui.theme.cf
import kotlinx.coroutines.delay

/** SVG 基准画布尺寸 */
private const val VB_W = 320f
private const val VB_H = 380f

/**
 * 会眨眼、会扫视的简笔人脸卡片（Uiverse: new-cougar-63）。
 * 放在「我的」页顶部，替代原来的渐变个人信息卡。
 */
@Composable
fun MindFlowFaceCard(modifier: Modifier = Modifier) {
    val c = cf()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(300)
        entered = true
    }
    // 入场：眼睛下落、鼻子下移、嘴画出（对应 CSS 的 1s forwards）
    val entrance by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 900, easing = LinearEasing),
        label = "faceEntrance",
    )
    // 4s 循环：眨眼 + 眼球左右扫视
    val loop = rememberInfiniteTransition(label = "faceLoop")
    val phase by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "facePhase",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .glassFill()
            .glassBorder(shape = RoundedCornerShape(24.dp))
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.34f)
                // 保持 SVG 的 320:380 比例，否则嘴会被画到卡片外
                .aspectRatio(VB_W / VB_H),
        ) {
            val k = (size.width / VB_W).coerceAtLeast(0.1f)
            val ink = c.textPrimary
            val strokeW = 25f

            fun strokePath(
                path: Path,
                dash: PathEffect? = null,
                color: Color = ink,
                width: Float = strokeW,
            ) {
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(
                        width = width * k,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = dash,
                    ),
                )
            }

            // —— 眼睛与瞳孔 ——
            // CSS: eyes 入场 112.5 → 15；眨眼时 eye-lid 下移 17.5
            val eyeDrop = lerpF(112.5f, 15f, entrance)
            // 眨眼：用钟形曲线代替 if 区间，闭合与睁开都是连续过渡（不会突然跳一下）
            val blinkBell = bell(phase, center = 0.425f, width = 0.032f)
            val blink = 17.5f * blinkBell
            // 扫视：余弦式的左右平移，全程连续
            val pupilShift = -17.5f + 17.5f * kotlin.math.cos(2f * Math.PI.toFloat() * phase)
            val pupilBlink = 35f * blinkBell

            val eyeY = eyeDrop + blink
            listOf(15f, 230f).forEach { x ->
                // 折线：左上 → 底 → 右下（倒 V 形的眼睑）
                val lid = Path().apply {
                    moveTo((x + 37f) * k, eyeY * k)
                    lineTo(x * k, (eyeY + 120f) * k)
                    lineTo((x + 75f) * k, (eyeY + 120f) * k)
                }
                strokePath(lid)

                // 瞳孔：竖向短线，dash 35/35
                val pupil = Path().apply {
                    moveTo((x + 55f + pupilShift) * k, (eyeY + 120f) * k)
                    lineTo((x + 55f + pupilShift) * k, (eyeY + 155f) * k)
                }
                strokePath(
                    pupil,
                    dash = PathEffect.dashPathEffect(floatArrayOf(35f * k, 35f * k), pupilBlink * k),
                )
            }

            // —— 鼻子：圆角矩形，入场下移 22.5 ——
            translate(top = (112.5f + 22.5f * entrance) * k) {
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(132.5f * k, 0f),
                    size = Size(55f * k, 155f * k),
                    cornerRadius = CornerRadius(4f * k, 4f * k),
                    style = Stroke(width = strokeW * k, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            // —— 嘴：两条三次贝塞尔，dash 102/102，入场时从两端画进来 ——
            translate(top = 334f * k) {
                val drawn = 102f * entrance
                val left = Path().apply {
                    moveTo(65f * k, 30f * k)
                    cubicTo(
                        65f * k, 30f * k,
                        105f * k, 0f,
                        160f * k, 0f,
                    )
                }
                strokePath(
                    left,
                    dash = PathEffect.dashPathEffect(
                        floatArrayOf(102f * k, 102f * k),
                        (102f - drawn) * k,
                    ),
                )
                val right = Path().apply {
                    moveTo(160f * k, 0f)
                    cubicTo(
                        215f * k, 0f,
                        255f * k, 30f * k,
                        255f * k, 30f * k,
                    )
                }
                strokePath(
                    right,
                    dash = PathEffect.dashPathEffect(
                        floatArrayOf(102f * k, 102f * k),
                        -(102f - drawn) * k,
                    ),
                )
            }
        }
    }
}

/** 0..1 之间的钟形脉冲，用来做「眨眼」这种短促但平滑的动作 */
private fun bell(x: Float, center: Float, width: Float): Float {
    val t = (x - center) / width
    return kotlin.math.exp(-(t * t)).toFloat().coerceIn(0f, 1f)
}

private fun lerpF(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction.coerceIn(0f, 1f)

/** 供 DrawScope 内部使用的小工具（保留给未来的微动效） */
private fun DrawScope.strokeW(k: Float) = 25f * k

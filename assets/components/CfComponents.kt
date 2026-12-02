package com.example.glassui.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.glassui.theme.cf

/**
 * 玻璃卡：整个 App 最常用的容器。
 *
 * 效果来自三层叠加（见 Glass.kt）：
 *  - glassFill(strong)  半透明玻璃面 + 左上主题色柔光 + 顶部内高光 + 底部内阴影
 *  - glassBorder        1dp 上亮下暗的渐变描边（玻璃厚度）
 *  - shadow             浅色下投 10dp 柔影；深色下不投影（深底上投影会脏）
 *
 * 注意：玻璃要「透」必须背后有东西 —— 全屏铺 [AppBackdrop]，卡片才会真的透出环境光。
 */
@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(20.dp),
    strong: Boolean = false,
    contentPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout.PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = cf()
    Column(
        modifier = modifier
            .shadow(
                elevation = if (c.dark) 0.dp else 10.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.07f),
                spotColor = Color.Black.copy(alpha = 0.12f),
            )
            .clip(shape)
            .glassFill(strong = strong)
            .glassBorder(shape),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/** 高对比徽标：实心底 + 按底色亮度自动选黑/白字，任何主题上都清晰。 */
@Composable
fun BadgeChip(
    text: String,
    tone: Color,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
) {
    val onTone = if (tone.luminanceValue() > 0.55f) Color(0xFF15161C) else Color.White
    Row(
        modifier = modifier
            .background(tone, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, tint = onTone, modifier = Modifier.size(12.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = onTone,
        )
    }
}

/** 胶囊筛选标签（比 Material FilterChip 更紧凑，选中态用实心 accent）。 */
@Composable
fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = cf()
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) c.accent else c.cardAlt)
            .border(1.dp, if (selected) Color.Transparent else c.border, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 8.dp),
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) c.onAccent else c.textSecondary,
        )
    }
}

/** 轻量状态药丸：12% 同色底 + 同色字，适合「已分析 / 社交」这类弱信息。 */
@Composable
fun StatusChip(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** 分组小标题：10sp + 0.8sp 字距，用于卡片内的分区。 */
@Composable
fun MicroLabel(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.8.sp,
        color = color,
        modifier = modifier,
    )
}

/** 浮动标签输入框：无边框实心底 + 聚焦时 accent 细边，圆角 14dp。 */
@Composable
fun FancyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    leadingEmoji: String? = null,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val c = cf()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        visualTransformation = if (isPassword) {
            androidx.compose.ui.text.input.PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        shape = RoundedCornerShape(14.dp),
        leadingIcon = if (leadingEmoji != null) {
            { Text(leadingEmoji, fontSize = 15.sp) }
        } else {
            null
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = c.cardAlt,
            unfocusedContainerColor = c.cardAlt,
            focusedBorderColor = c.accent.copy(alpha = 0.6f),
            unfocusedBorderColor = Color.Transparent,
            focusedLabelColor = c.accent,
            unfocusedLabelColor = c.textTertiary,
            focusedTextColor = c.textPrimary,
            unfocusedTextColor = c.textPrimary,
            cursorColor = c.accent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * 卡片入场：淡入 + 上移。给相邻卡片递增 delayMs 即可形成 stagger 序列。
 * 用法：`Modifier.entrance(delayMs = index * 60)`
 */
@Composable
fun Modifier.entrance(delayMs: Int = 0, offsetY: Float = 40f): Modifier {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delayMs.toLong())
        started = true
    }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "entrance",
    )
    return this.graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * offsetY
    }
}

/** 空态占位：虚线圆角框 + 居中说明，避免「一片空白」的廉价感。 */
@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val c = cf()
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = c.textTertiary, modifier = Modifier.size(22.dp))
        }
        Text(message, fontSize = 12.5.sp, color = c.textTertiary)
    }
}

/** 相对亮度（0=黑，1=白），用于自动挑对比色，不依赖 Compose 版本。 */
internal fun Color.luminanceValue(): Float = 0.299f * red + 0.587f * green + 0.114f * blue

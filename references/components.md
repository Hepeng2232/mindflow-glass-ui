# 组件手册

九个组件的「做法 + 参数 + 坑」。代码在 `assets/components/`，包名改成自己的即可用。

---

## 1. 玻璃三件套（`Glass.kt`）

三个 Modifier 扩展，是整个体系的地基。顺序永远是：**clip → glassFill → glassBorder**（`SoftCard` 已封装）。

```kotlin
Modifier
    .clip(shape)
    .glassFill(strong = false)   // 半透明面 + 柔光 + 内高光 + 底部内阴影
    .glassBorder(shape)          // 1dp 上亮下暗渐变描边
```

- `glassFill(strong = true)` 只给「需要被看见的那一块」——hero 卡上方的统计块、选中状态的容器。一个屏幕最多两处。
- `glassSheen(shape)` 用于**已经有渐变底色**的卡（如彩色 hero 卡），只叠光不再叠白，否则会泛白失去饱和度。
- `tintScale` 参数可整体缩放透明度：叠在图片上时调 0.6，叠在纯黑上时调 1.3。

**坑**：`drawBehind` 里画的都是「内沿」光，如果外层没有 `clip(shape)`，四角会露出直角光带。

## 2. 软卡（`SoftCard`）

```kotlin
SoftCard(
    modifier = Modifier.entrance(delayMs = 60),
    shape = RoundedCornerShape(20.dp),
    strong = false,
    contentPadding = PaddingValues(16.dp),
) { /* Column 内容 */ }
```

- 阴影策略：**浅色投影、深色只描边**（`if (c.dark) 0.dp else 10.dp`）。
- 卡片内第一个元素常是 `MicroLabel`（分组名），最后一个是 `Text` 说明，形成「小标题—主体—注脚」三段式。
- 不要给卡片再加 `background()`，会盖掉玻璃。

## 3. 徽标与药丸

| 组件 | 视觉 | 何时用 |
| --- | --- | --- |
| `BadgeChip(text, tone, leading)` | **实心**底 + 自动反差字 | 重要/置信度这类必须一眼读清的值 |
| `StatusChip(text, color)` | 12% 同色底 + 同色字 | 「已分析」「社交」这类弱信息 |
| `FilterPill(label, selected, onClick)` | 选中实心 accent / 未选中 cardAlt + 1dp 描边 | 顶部筛选器、标签页 |
| `MicroLabel(text, color)` | 10sp + 0.8 字距 | 卡片内分区小标题 |

**坑**：`BadgeChip` 的自动反差不能只看亮度阈值 0.5——黄色（`#FBBF24`）亮度 0.58 但白字仍可读，实测阈值取 **0.55** 更稳；浅色主题的橙色主题色（SUNSET）尤其明显。

## 4. 浮动标签输入框（`FancyTextField`）

- 无边框 + `cardAlt` 实心底 + 圆角 14dp
- 聚焦时 `accent 60%` 细边 + 标签变 accent；未聚焦边框透明
- `leadingEmoji` 参数允许用 emoji 当图标（零依赖、跨版本稳定）

**坑**：Material3 的 `OutlinedTextField` 在 `singleLine = false` 时需要显式 `minLines`，否则初始高度只有一行，输入多行时会「跳一下」。

## 5. 胶囊筛选栏

一排 `FilterPill` 放在 `Row` 里，`horizontalScroll` + `Arrangement.spacedBy(8.dp)`，左右各留 16dp 内容边距。选中态**只允许一个**（单选），多选场景改用 `StatusChip` 风格。

## 6. 悬浮胶囊底栏

结构：外层 `Box` 固定槽位高度 `66 + 10 + navBottom`，内层胶囊 `padding(horizontal = 14.dp)`，圆角 26dp，`navSurface` 底 + 1dp 描边 + 18dp 阴影；中间 FAB 是 62dp 圆，向上溢出 18dp。

- **键盘弹出时必须整体隐藏**：`AnimatedVisibility(visible = !imeVisible)`，同时外层槽位高度保持不变（否则列表会抖）。
- 中间 FAB 点击展开「快捷操作」bottom sheet（新建任务/闹钟/课表/AI 对话）。

**坑**：不要用 `Scaffold(bottomBar = ...)` 配 `imePadding()`，两套 inset 会打架；直接 `Box` + `imePadding` 手动控制更稳。

## 7. 发光聊天输入框（`GlowChatInput`）

四层描边叠加实现「玻璃管」效果：

1. `glow`：6dp 宽、blur 16、alpha 0.32（外发光）
2. `darkBorderBg` ×3：2dp、blur 3（深色过渡带）
3. `white`：1.6dp、blur 2（高光）
4. `border`：1.2dp、无模糊（实边）

- 渐变用 `Brush.sweepGradient`，`8000ms` 匀速旋转；`GlowRing` 里对每层**内缩半个线宽**再模糊，随后 `clip(RoundedCornerShape)` 裁掉四角溢出。
- 输入区：`#010201` 底、高 56dp、圆角 10dp；左侧 `AutoAwesome` 图标；右侧内置 40dp 发送键（空文本灰、有内容紫渐变、`thinking` 时粉色 loading）。
- 光标 `#DFA2DA`，文字 15sp / 行高 20 / 白色，`Modifier.fillMaxWidth().align(Center)` 保证单行垂直居中。
- 左上角的粉色光斑（径向渐变 `#CF30AA`，alpha 0.3）负责「玻璃里有东西」的暗示，聚焦时淡出。

**坑**：`Modifier.blur()` 会把四角吹圆、露出底色；必须「先模糊、后 clip」。另外 `BasicTextField` 不要 `fillMaxSize()`，否则光标贴顶。

## 8. 开关拉杆（两个）

| 组件 | 风格 | 参数 |
| --- | --- | --- |
| `ClToggleSwitch` | Material 细轨 | 轨道 36×14dp / r7，滑块 20dp / 行程 16dp，触摸区 40dp；未选中 `onSurface 38%`，选中 `#85B8B7` + `#018786` 滑块 |
| `ShaggySwitch` | 蓝色胶囊 | `em = 12.dp`（可调 14dp）；轨道 `3.5em × 2em` 白底 1px `#ADB5BD` 描边，选中 `#007BFF` + 白滑块，滑动 `1.4em`，400ms |

- 两者都是完整 Compose 重写（Canvas + `animateFloatAsState` + `toggleable(role = Switch)`），不依赖 Material Switch 的既有尺寸。
- 深色主题下 `ShaggySwitch` 的未选中轨道改 `#2A2F36`（否则白轨在深底上过亮）。
- 滑块必须有一层极淡的下投阴影（alpha 0.10–0.22 / blur 2.5–3dp），否则白色卡片上的白色滑块会「消失」。

**坑**：不要给开关加静态水波（`indication` 常驻），会形成「黑圈」；按下态用短促 ripple 或 1dp 外环即可。

## 9. 动效人脸卡（`MoodFaceCard`）

Canvas 复刻 SVG（viewBox 320×380，stroke 25，圆角线帽），`Modifier.fillMaxWidth(0.34f).aspectRatio(320f/380f)`。

- 眼睛：`lerp(112.5f → 15f)` 开场睁眼；瞳孔用 dash 35/35 画「一条竖缝」；整体左右平移 `-17.5 + 17.5·cos(2π·phase)`（**余弦**，不是 `lerp`，否则会一顿一顿）
- 眨眼：钟形脉冲 `bell(x, center = 0.425f, width = 0.032f)`，眼皮高度随脉冲闭合
- 鼻子：55×155 rect，rx 4；嘴：两段三次贝塞尔，dash 102/102

**坑**：固定高度 + 按宽缩放会裁掉下半张脸；用 `aspectRatio` 让高度跟着宽度走。

---

## 组合套路

- **仪表盘卡**：`SoftCard(strong = true)` 里放 2×2 `StatItem`（数字 26sp Bold + 标签 10sp）
- **列表项**：左侧 44dp 圆角图标底（`accent 12%`）+ 中间两行文本 + 右侧 `StatusChip`
- **可点整行开关**：`Row` + `toggleable` + 右侧开关，行内垂直 padding 14dp，分隔线用 `border 12%` 只画底边
- **提示条**：`accent 10%` 底 + 圆角 14 + 左侧图标 + 12.5sp 文本，不用阴影

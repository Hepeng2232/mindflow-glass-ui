# mindflow-glass-ui

玻璃拟态（Glassmorphism）Android UI 设计系统 · Jetpack Compose

5 套主题配色 × 深浅两套令牌、多层玻璃卡片、全屏漂浮光斑背景、胶囊标签、发光输入框、两种开关拉杆、动效人脸卡，以及 6 个页面的布局配方。

> 从一款真实上线的个人信息管理 App 的视觉层提炼而来，去掉了全部业务代码，只留设计系统。

![palette](screenshots/palette-preview.png)

## 它解决什么问题

绝大多数「玻璃拟态」实现只是 `alpha = 0.5f` + 一张模糊背景图，落地到 App 里会发灰、字看不清、深色模式糊成一团。这套体系把玻璃拆成 **4 个可调通道**：

| 通道 | 作用 | 深色 | 浅色 |
| --- | --- | --- | --- |
| 基底白透 | 玻璃本身的厚度色 | 3.8% → 1.4% | 36% → 24% |
| 边缘磨砂 | 四边向内 2.2dp 的雾面 | 30% | 62% |
| 顶部内高光 | 光线从上方掠过 | 22% | 62% |
| 主题色柔光 | 透过玻璃的环境彩光 | 10% | 7% |

再配 1dp 上亮下暗的渐变描边，玻璃才会「有厚度」而不是「一张贴纸」。

## 快速开始

```bash
# 方式一：DSH 技能库
# 在 DSH「技能库」面板粘贴本仓库链接即可安装

# 方式二：手动
git clone https://github.com/Hepeng2232/mindflow-glass-ui ~/.dsh/skills/mindflow-glass-ui
```

作为**技能**使用时，把本目录放进 `~/.dsh/skills/`，Agent 会在做 UI 设计时自动加载 `SKILL.md`。

作为**代码库**使用时，把 `assets/` 下的 Kotlin 文件复制进你的 Compose 项目：

1. 改包名（默认 `com.example.glassui`）：`theme/` 与 `ui/` 两个子包
2. 在 `MainActivity` 用 `GlassAppTheme(palette = ..., mode = ...)` 包住根 composable
3. 根容器铺 `AppBackdrop(route)`，之后所有 `SoftCard` 才有通透感

```kotlin
GlassAppTheme(palette = ThemePalette.JADE, mode = ThemeMode.DARK) {
    Box(Modifier.fillMaxSize()) {
        AppBackdrop(route = "home")
        SoftCard { Text("Hello, glass", style = MaterialTheme.typography.titleLarge) }
    }
}
```

## 目录

```
SKILL.md                     技能说明（触发词 / 五步落地流程 / 设计原则）
references/
  design-tokens.md           全部色值、圆角、间距、字号、玻璃参数
  components.md              9 个组件的做法、参数、坑
  layout-recipes.md          6 个页面的结构树
  pitfalls.md                真机踩坑清单（模糊溢出/深色/通知图标/底栏抖动…）
assets/
  theme/
    CfPalette.kt             5 套主题 + 深浅语义色
    GlassTheme.kt            Material3 主题装配 + 字体阶
  components/
    Glass.kt                 glassFill / glassSheen / glassBorder
    Backdrop.kt              全屏渐变 + 漂浮光斑 + 点阵
    CfComponents.kt          SoftCard / BadgeChip / FilterPill / StatusChip / FancyTextField …
    GlowChatInput.kt         多层旋转渐变描边的聊天输入框
    ClToggleSwitch.kt        Material 细轨开关
    ShaggySwitch.kt          蓝色胶囊拉杆
    MoodFaceCard.kt          Canvas 动效人脸（眨眼 + 扫视）
screenshots/
  palette-preview.png        5 套主题 × 深浅 色板示意
```

## 五套主题

| 名称 | 用途建议 |
| --- | --- |
| AURORA 极光紫 | 通用、偏年轻 |
| OCEAN 深海蓝 | 工具/效率类，最稳 |
| JADE 青瓷绿 | 健康、学习、清新 |
| SUNSET 暮霞橙 | 内容/社交，暖 |
| GRAPHITE 曜石黑 | 中性、夜间优先，适合默认深色 |

换主题只需切 `ThemePalette`，组件零改动（前提：不写死颜色）。

## 许可证与致谢

- 本仓库代码：MIT（见 `LICENSE`）
- 两个开关拉杆与发光输入框的视觉源自 [Uiverse.io](https://uiverse.io)，均为 MIT：
  - `ClToggleSwitch.kt` — fast-chicken-43 by lenin55
  - `ShaggySwitch.kt` — shaggy-ape-11
  - `GlowChatInput.kt` — curvy-earwig-22 by Lakshay-art
  文件头部保留了原作者 credit，**请勿删除**。
- 字体：文档只推荐字体类型，**不包含任何字体文件**，请自行获取并遵守其授权。

## 不含什么

本仓库刻意不包含：真实用户数据、业务逻辑、网络层、数据库、应用图标原图。示例文案均为占位内容。


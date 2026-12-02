---
name: mindflow-glass-ui
description: 玻璃拟态（Glassmorphism）Android App 美术设计系统 —— 5 套主题配色 × 深浅两套令牌、半透明玻璃卡片（多层描边/内高光/环境柔光）、全屏漂浮光斑背景、胶囊标签与筛选丸、浮动标签输入框、发光旋转描边的聊天输入框、两种 Compose 化开关拉杆、Canvas 复刻的动效人脸卡，以及首页/通知/任务/课表/聊天/我的六个页面的布局配方。当用户要做 Compose App 的视觉设计、主题配色、「玻璃卡片/毛玻璃/通透感」、想参考一个成熟 App 的 UI 体系、或需要现成的设计 token 与组件代码时使用。
---

# MindFlow 玻璃拟态 UI 设计系统

一套在真机上打磨过的 Android Jetpack Compose 视觉体系：**低饱和渐变底 + 漂浮光斑 + 半透明玻璃卡 + 主题色柔光 + 手写体标题**。

设计目标是「信息密集但不吵」：背景提供氛围，玻璃卡提供层次，色彩只用在需要被看见的地方（hero 卡、选中态、状态药丸）。

## 什么时候用这个 skill

- 要给一个 Compose App 定视觉基调（配色、圆角、阴影、字体阶）
- 想把「玻璃卡片 / 毛玻璃 / 通透感」做对（不是简单 `alpha = 0.5f`）
- 需要现成的组件：软卡、胶囊标签、筛选丸、浮动标签输入框、开关拉杆、发光输入框
- 需要页面骨架参考：首页仪表盘、通知流、任务看板、课程表、聊天、设置页

## 五步落地流程

1. **先拿 token**：`references/design-tokens.md` 里的 5 套主题任选一套（或自己换 accent/hero 三色），深浅两套自动推导——不要在每个组件里写死颜色。
2. **铺背景**：`assets/components/Backdrop.kt` 的 `AppBackdrop(route)` 全屏铺在导航容器最底层。**没有背景，玻璃就是灰板**——这是这套体系成立的前提。
3. **再用玻璃件**：`Glass.kt` 提供三个 Modifier 扩展：`glassFill(strong)` / `glassBorder(shape)` / `glassSheen(shape)`；`CfComponents.kt` 的 `SoftCard` 已经把三者组合好。
4. **按配方搭页面**：`references/layout-recipes.md` 六个页面，复制结构再替换内容。
5. **避开已知坑**：`references/pitfalls.md`（深色模式、blur 溢出、状态栏图标、底栏抖动、字体授权…）。

## 最小可用骨架

```kotlin
// 1) 主题
GlassAppTheme(palette = ThemePalette.JADE, mode = ThemeMode.DARK) {
    Box(Modifier.fillMaxSize()) {
        AppBackdrop(route = "home")                 // 2) 背景（必须）
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                SoftCard(Modifier.entrance(delayMs = 0)) {   // 3) 玻璃卡
                    MicroLabel("今日概览", cf().textTertiary)
                    Text("3 节课 · 2 个待办", style = MaterialTheme.typography.titleLarge)
                }
            }
            item {
                SoftCard(strong = true) {           // strong = 更强的透白，用于强调块
                    Row { FilterPill("全部", true) {}; FilterPill("重要", false) {} }
                }
            }
        }
    }
}
```

## 文件清单

| 文件 | 作用 |
| --- | --- |
| `assets/theme/CfPalette.kt` | 5 套主题色 + 深浅语义色，`CfColors` 数据类 + `cf()` 取值器 |
| `assets/theme/GlassTheme.kt` | `GlassAppTheme`：把 palette × mode 组成 Material3 主题与字体阶 |
| `assets/components/Glass.kt` | `glassFill` / `glassSheen` / `glassBorder` 三个核心 Modifier |
| `assets/components/Backdrop.kt` | 全屏渐变 + 两团缓慢漂流的光斑 + 点阵 |
| `assets/components/CfComponents.kt` | `SoftCard`/`BadgeChip`/`FilterPill`/`StatusChip`/`MicroLabel`/`FancyTextField`/`EmptyState`/`entrance` |
| `assets/components/GlowChatInput.kt` | 多层旋转渐变描边的聊天输入框（内置发送键） |
| `assets/components/ClToggleSwitch.kt` | Material 风格细轨开关（Uiverse fast-chicken-43 的 Compose 化，MIT） |
| `assets/components/ShaggySwitch.kt` | 蓝色胶囊拉杆（Uiverse shaggy-ape-11 的 Compose 化，MIT） |
| `assets/components/MoodFaceCard.kt` | Canvas 复刻的动效人脸（眨眼 + 扫视），用作个人页顶部装饰 |

## 使用这批代码的注意事项

- 包名统一是 `com.example.glassui`，**复制进项目后改成你自己的包名**（IDE 的 Rename Package 即可），否则会和现有 `theme` 包冲突。
- 组件只依赖 `com.example.glassui.theme.cf()`，没有业务模型耦合，可以单独拿走某个文件。
- 两个开关与发光输入框源自 Uiverse.io 的 MIT 作品，**保留文件头部的作者 credit 注释**（原作者名 + 链接 + MIT 许可），这是许可证要求。
- 字体：标题用的是手写体（如 阿里妈妈东方大楷 / 汉仪手写类字体），**字体文件不要随项目分发**，只在使用方自行下载授权版本时通过 `FontFamily` 接入；正文用系统默认即可。

## 设计原则（写在代码背后的话）

1. **背景永远比内容暗一档**：内容靠玻璃的透白浮起来，不靠加边框。
2. **一个页面只有一个彩色 hero**：其余都是中性玻璃卡，否则视觉失焦。
3. **圆角统一**：卡片 20dp、标签 8dp、胶囊 = 高/2、输入框 14dp；不要出现三种以上的圆角。
4. **阴影只给浅色主题**：深色底上的阴影会把卡片糊成一团，用描边 + 内高光代替。
5. **动效克制**：入场 420ms、状态切换 400ms、背景光斑 24s 一圈；超 600ms 会显得拖。

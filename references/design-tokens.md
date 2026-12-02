# 设计 Token 手册

所有数值都来自 `assets/theme/CfPalette.kt` 与 `assets/components/Glass.kt`，可直接照抄。
**规则：组件里永远不写死颜色**，一律 `cf().xxx`；换主题只换 `ThemePalette`。

---

## 1. 五套主题

每套主题有 7 个专属色，其余语义色由明暗两套公共令牌提供。

| 主题 | lightAccent | darkAccent | heroStart | heroEnd | heroDeep | lightBgTop | darkBgTop | darkCard |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| AURORA 极光紫 | `#5A4BF0` | `#A99DFF` | `#6E5CF5` | `#4A3BD6` | `#362CA8` | `#F4F1FF` | `#141221` | `#1A1827` |
| OCEAN 深海蓝 | `#2F6FED` | `#7FB0FF` | `#3B7BF0` | `#2050C6` | `#173FA6` | `#EEF5FF` | `#0E1621` | `#151D2A` |
| JADE 青瓷绿 | `#0E9F7E` | `#5FE0BD` | `#17B48C` | `#0B7A63` | `#075B4A` | `#EDFAF4` | `#0D1714` | `#14201C` |
| SUNSET 暮霞橙 | `#E05A32` | `#FFA07A` | `#F07A45` | `#D8452E` | `#A72E1F` | `#FFF3EC` | `#1B120F` | `#241917` |
| GRAPHITE 曜石黑 | `#2B2F3A` | `#DDE1E9` | `#3D424F` | `#1F232C` | `#11141A` | `#F2F3F6` | `#101114` | `#1A1B1F` |

> `heroStart/heroEnd` 用于大色块渐变卡（首页统计卡、课表今日卡）；`heroDeep` 用于渐变第三跳，制造纵深。
> `lightBgTop/darkBgTop` 是背景渐变的上半段，下半段见下面的公共令牌。

## 2. 公共令牌（浅色）

| Token | 值 | 用途 |
| --- | --- | --- |
| bgTop | 主题的 `lightBgTop` | 背景上段 |
| bgBottom | `#F8F9FC` | 背景下段 |
| card | `#FFFFFF` | 不透明卡片（少数场景） |
| cardAlt | `#F3F4F9` | 输入框底、未选中胶囊、内嵌小块 |
| border | `#1410131F`（8% 黑蓝） | 1dp 细边框 |
| textPrimary | `#11131C` | 主文本 |
| textSecondary | `#5C6172` | 次要文本 |
| textTertiary | `#9BA0AF` | 说明/占位 |
| success | `#12A05C` | 完成、运行中 |
| warning | `#D97706` | 待处理、提示 |
| danger | `#E5484D` | 逾期、错误 |
| info | `#2F6FED` | 信息、链接 |
| onAccent | `#FFFFFF` | accent 色块上的文字 |

## 3. 公共令牌（深色）

| Token | 值 | 用途 |
| --- | --- | --- |
| bgBottom | `#0B0C0F` | 背景下段（近乎纯黑） |
| cardAlt | `#23252C` | 内嵌块、输入框底 |
| border | `#1FFFFFFF`（12% 白） | 1dp 细边框 |
| textPrimary | `#F2F3F7` | 主文本 |
| textSecondary | `#A3A8B5` | 次要文本 |
| textTertiary | `#6E7382` | 说明/占位 |
| success | `#34D399` | 完成 |
| warning | `#FBBF24` | 提示 |
| danger | `#F87171` | 错误 |
| info | `#60A5FA` | 信息 |
| navSurface | `#15161B` | 底栏/浮层底 |
| onAccent | `#0B0C10` | 浅 accent（darkAccent）上的文字 |

> 深色下 `card` 不用纯黑也不用纯白，改用主题的 `darkCard`（带一点点主题色倾向），避免「死黑」。

## 4. 玻璃参数（核心）

`glassFill(strong = false|true)` 内部常量：

| 通道 | 深色 normal | 深色 strong | 浅色 normal | 浅色 strong |
| --- | --- | --- | --- | --- |
| 基底白透（顶） | 0.038 | 0.055 | 0.36 | 0.50 |
| 基底白透（底） | 0.014 | 0.020 | 0.24 | 0.34 |
| 边缘磨砂 rimAlpha | 0.30 | 0.42 | 0.62 | 0.85 |

固定值：
- 边缘磨砂带宽 `rim = 2.2dp`，四边向内衰减（上/左 alpha 全值，下/右 ×0.75 / ×0.55）
- 顶部内高光 `highlight`：深色 0.22 / 浅色 0.62，高度 `1.6dp` 快速衰减
- 左上主题色柔光 `glowAlpha`：深色 0.10 / 浅色 0.07；圆心 `(0.10w, -0.10h)`，半径 `0.95w`
- 底部内阴影 `edgeShade`：深色 0.09 / 浅色 0.045，占高 `16%`

`glassBorder(1dp)` 竖向渐变描边：
- 深色 `white 0.30 → 0.12 → 0.03`
- 浅色 `white 0.95 → white 0.40 → black 0.075`（上亮下暗的「玻璃厚度」）

`glassSheen()`：只叠光不盖色，用于本身已有渐变的彩色卡（顶部 55% 柔和白光 + 左上→右下斜向反光带 0.14）。

## 5. 圆角

| 用途 | 值 |
| --- | --- |
| 大卡/模块 | 20dp |
| 中卡/列表项 | 16dp |
| 输入框 | 14dp |
| 标签（BadgeChip/StatusChip） | 8dp |
| 胶囊（FilterPill/底栏/按钮） | 高 ÷ 2（`CircleShape`） |
| 底栏外层 | 26dp（内层 24dp，形成 2dp 描边视觉） |

## 6. 间距阶

`4 / 6 / 8 / 10 / 12 / 14 / 16 / 18 / 20 / 24 / 28 / 32`

- 卡片内边距：16dp（`SoftCard` 默认）
- 卡片之间：10–12dp
- 页面左右边距：16dp；分页底部留白 ≥ 100dp（悬浮底栏高度 + 安全区）
- 图标与文字：8dp；药丸内横 8dp 竖 3dp；胶囊筛选 横 15dp 竖 8dp

## 7. 字号阶（Material3 Typography 覆盖值）

| Style | 大小/行高 | 字重 | 字距 |
| --- | --- | --- | --- |
| headlineMedium | 26 / 32 | Bold | −0.6 |
| headlineSmall | 22 / 28 | Bold | −0.4 |
| titleLarge | 21 / 26 | Bold | −0.4 |
| titleMedium | 15 / 21 | SemiBold | −0.1 |
| titleSmall | 13 / 18 | SemiBold | −0.1 |
| bodyMedium | 14 / 21 | Normal | 0 |
| bodySmall | 12 / 18 | Normal | 0 |
| labelMedium | 11 / 14 | Medium | 0.2 |
| labelSmall | 10 / 13 | Medium | 0.2 |

附加约定：
- 页面大标题（「通知中心」「任务管理」）用 28sp Bold + 手写体
- 数字（统计值）用 26–30sp Bold，字距收紧 −1，视觉上更「仪表盘」
- MicroLabel 固定 10sp / Medium / 字距 0.8

## 8. 阴影与动效

| 项 | 浅色 | 深色 |
| --- | --- | --- |
| 卡片阴影 | `10dp`，ambient 黑 7% + spot 黑 12% | `0dp`（不用阴影） |
| 底栏阴影 | `18dp`，黑 10% | `0dp` + 1dp 描边 |
| 入场 | `420ms` `FastOutSlowInEasing`，位移 40px→0 + 淡入 | 同 |
| 状态切换 | `400ms`（开关）/ `200ms`（小控件） | 同 |
| 背景光斑 | `24000ms` 线性无限循环 | 同 |
| 发光输入框描边 | `8000ms` 匀速旋转 | 同 |

## 9. 背景（AppBackdrop）

- 竖向渐变 `bgTop → bgBottom`，endY = `1.15 × height`（让渐变更缓）
- 主光斑：右上 `(0.78w + 0.06w·sin θ, 0.16h + 0.04h·sin(θ+1.2))`，半径 `0.62w`，alpha **0.30**
- 副光斑：左下反向漂移，同 alpha
- 点阵：alpha 深色 0.10 / 浅色 0.085
- `seed` 色随页面变化：`notifications → info`、`tasks → success`、`profile → heroEnd`、其它 → `heroStart`

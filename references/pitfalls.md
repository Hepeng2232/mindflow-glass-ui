# 踩坑清单

都是在真机（Android 14 / vivo OriginOS）上撞出来并修好的。按「症状 → 原因 → 做法」记。

---

## 玻璃与模糊

**症状**：卡片四角露出直角光带，或模糊后形状变圆、边缘发白。
**原因**：`Modifier.blur()` 会把内容四角「吹圆」，而 `drawBehind` 画的内沿光没有跟着裁切。
**做法**：顺序固定 `clip(shape) → blur → clip(shape)`；`glassFill`/`glassBorder` 必须在 `clip` 之后。

**症状**：玻璃卡看起来像「半透明灰板」，没有通透感。
**原因**：背后是纯色，玻璃透不出东西。
**做法**：全屏铺 `AppBackdrop`（渐变 + 光斑），玻璃才有内容可透。**这是前提，不是可选**。

**症状**：深色主题下卡片糊成一团黑。
**原因**：深色用了 `shadow(10dp)`，阴影在深底上不可见反而脏。
**做法**：深色 `elevation = 0.dp`，层次靠 `glassBorder` 的 `white 0.30 → 0.03` 渐变描边。

**症状**：`glassFill(strong = true)` 用多了页面发灰。
**做法**：strong 只用于「需要被看见的那一块」，一屏 ≤ 2 处；其余用 normal。

---

## 深色模式

**症状**：深色下文字对比度不足，尤其灰字在小号时。
**做法**：`textSecondary` 用 `#A3A8B5`（浅色是 `#5C6172`），`textTertiary` 深色 `#6E7382`；不要直接给白字乘 alpha，会「糊」。

**症状**：白色滑块在白色卡片上「消失」。
**做法**：滑块叠一层极淡下投阴影（alpha 0.10–0.22 / blur 2.5–3dp / 下移 0.8–1.2dp），而非描边——描边会变成「黑圈」。

**症状**：`isSystemInDarkTheme()` 与 App 内主题不一致导致状态栏图标看不清。
**做法**：主题只认 App 内 `ThemeMode`，同时用 `WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark`。

---

## Compose 细节

**症状**：`Type 'State<Float>' has no method 'getValue(...)'`。
**原因**：`by animateFloatAsState(...)` 缺 `import androidx.compose.runtime.getValue`。
**做法**：补 import；`by` 委托需要 `getValue`/`setValue` 双 import。

**症状**：`animateColorAsState` 报 `tween<Float>` 类型不匹配（自定义 `val spec = tween<Float>(400)` 时）。
**做法**：颜色动画用 `tween<Color>(400)` 或直接 `tween(durationMillis = 400)` 让类型推断。

**症状**：`Modifier.fillMaxWidth()` 无参无效 / 编译报 unresolved。
**做法**：补 `import androidx.compose.foundation.layout.fillMaxWidth`；`widthIn()` 必须给 min 或 max。

**症状**：`rememberSaveable` 未 import 编译失败。
**做法**：`import androidx.compose.runtime.saveable.rememberSaveable`。

**症状**：类属性在 `init {}` 里被 Flow 收集 → NPE。
**做法**：Flow 收集放 `LaunchedEffect` 或 `viewModelScope.launch`，不要放 `init`。

**症状**：列表在键盘弹出时抖动。
**原因**：底栏与列表同时响应 `imePadding()`。
**做法**：外层 `Box` 固定槽位高度（`66 + 10 + navBottom`），只让内容区吃 `imePadding`。

**症状**：`LazyColumn` 里再套 `LazyColumn`（如课表网格）滚动卡死。
**做法**：内层用 `Row/Column + horizontalScroll`，或整页只保留一层滚动。

---

## 通知与图标

**症状**：通知小图标显示成一个白色方块/灰块。
**原因**：状态栏小图标必须是**单色矢量**（alpha 通道决定形状），彩色 PNG 会被渲染成白块。
**做法**：`ic_stat_*.xml` 用 `<vector>` 单色路径；彩色大图走 `setLargeIcon()`。

**症状**：`setLargeIcon` 显示的是旧图标 / 蓝色兼容层图标。
**原因**：`mipmap-anydpi-v26/ic_launcher.xml` 是 `adaptive-icon`，`BitmapFactory.decodeResource(R.mipmap.ic_launcher)` 会拿到兼容层位图。
**做法**：单独放一张 `drawable-nodpi/ic_notif_large.png`（256×256，圆角），直接 decode 这个资源。

**症状**：`POST_NOTIFICATIONS` 未授予时 App 完全发不出通知，用户以为「开关没生效」。
**做法**：启动时检查 `checkSelfPermission`，未授予就在设置页显示红点提示 + 一键申请；排查时先 `adb shell dumpsys package <pkg> | grep POST_NOTIFICATIONS`。

---

## 字体与资源

**症状**：手写体在正文里对齐崩、行距过大。
**做法**：手写体只用于**标题和短句**（≤ 20 字），正文一律系统字体；`lineHeight` 手写体要额外 +2sp。

**症状**：把字体文件随仓库分发后被质疑授权。
**做法**：只写「推荐字体名 + 接入方式」，不给 `.ttf`；使用者自行下载并遵守其授权。

**症状**：Uiverse 组件的 credit 被删。
**做法**：MIT 要求保留版权声明——每个源自 Uiverse 的文件头部保留「From Uiverse.io by <author> · MIT · Copyright (c) <author>」。

---

## 主题切换

**症状**：切换主题后只有部分组件变色。
**原因**：某处写死了 `Color(0xFF...)`，没走 `cf()`。
**做法**：全局搜 `0xFF` 只允许出现在 `CfPalette.kt`；组件里出现即视为 bug。

**症状**：切主题后状态栏/导航栏颜色不跟随。
**做法**：`enableEdgeToEdge()` + `SideEffect { window.navigationBarColor = Color.Transparent }`，并让根容器铺 `AppBackdrop` 到系统栏下面。

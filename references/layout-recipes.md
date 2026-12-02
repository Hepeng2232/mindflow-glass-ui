# 页面布局配方

六个页面的骨架。每个配方给出「结构树 + 关键尺寸」，直接照抄结构，内容换成自己的。
**注意：下面所有姓名、课程、通知都是占位示例，不是真实数据。**

---

## 0. 通用页面骨架

```
Box(fillMaxSize)
├─ AppBackdrop(route)                    ← 全屏背景，最底层
├─ LazyColumn(contentPadding = 16dp / top 8dp / bottom 120dp)
│   ├─ 页头（大标题 + 右上圆形图标按钮 ×1~2）
│   ├─ hero 卡 / 统计卡
│   ├─ 分组小标题行（左标题 + 右「全部 ›」）
│   ├─ 内容卡 ×N（Modifier.entrance(delayMs = index * 60)）
│   └─ 底部留白 item { Spacer(12dp) }
└─ 悬浮胶囊底栏（固定槽位高度，键盘弹出隐藏）
```

要点：
- 页头**不放返回箭头**（tab 页），用 28sp Bold 大标题 + 右侧 44dp 圆形按钮
- LazyColumn 的 `contentPadding.bottom` 必须 ≥ 悬浮底栏高度（约 100dp），否则最后一张卡被挡
- 同一屏 hero 卡**只允许一张**

---

## 1. 首页（仪表盘）

```
LazyColumn
├─ 问候行：日期(`labelSmall` textTertiary) + 姓名(32sp Bold 手写体) + 右上两个圆钮(主题/通知)
├─ 状态胶囊：绿点 + 「监听运行中 」(success 12% 底, r=Circle, 横12 竖6)
├─ 金句卡 SoftCard：左侧引号字形 + 一句话(bodyMedium) + 右下「今日一签」(10sp)
├─ hero 卡（heroStart→heroEnd 对角渐变, r=24dp, glassSheen）
│   ├─ 左：图标 + 标题(17sp Bold) + 「点击开始对话 · 已整理 N 条」(12sp 白 72%)
│   ├─ 右：52dp 半透明白圆 + ›
│   └─ 2×2 统计块（每个 = white 10% 底 + r16 + 数字 26sp Bold + 标签 10sp）
├─ 分组标题「今日概览」+ 「全部 ›」
├─ 2×2 概览卡（SoftCard 内：36dp 圆角图标底 + 数字 + 标题 + 说明）
├─ 分组标题「即将开始」+ 「全部 ›」
├─ 待办卡 ×2（时间 + 竖分隔线 + 标题/来源 + 右侧「本周/逾期」药丸）
└─ 折叠条：「还有 N 条待办 · 展开全部 ⌄」(cardAlt 底, r16, 居中 12.5sp)
```

尺寸记忆点：hero 卡圆角 24dp（比普通卡大）、统计块间距 8dp、概览卡 2 列间距 12dp。

---

## 2. 通知中心

```
LazyColumn
├─ 页头：「通知中心」28sp + 右侧刷新圆钮
├─ 计数行：「已接收 N 条 · 点按卡片查看全文」(11sp textTertiary)
├─ 筛选行：FilterPill ×4（全部/重要/普通/广告）横向 scroll
├─ 通知卡 SoftCard
│   ├─ 左：44dp 圆角方图标（来源应用图标 + 10% 主题底）
│   ├─ 中：来源名(11sp) + 时间 → 标题(16.5sp SemiBold) → 正文(13.5sp, maxLines 2) → 状态药丸组
│   └─ 右上：打开原应用 / 删除 两个 24dp 图标
├─ 展开态（点卡片后）：摘要 / 建议任务 / 截止时间 / 判定依据 四行 label-value
└─ 顶部浮现「↑N 条新消息」胶囊（列表未在顶部时出现）
```

要点：
- 未读用标题前一颗 6dp 圆点，不要整卡变色
- 「广告」类卡片整体 `alpha 0.7`，视觉降权
- 长按卡片复制正文（`combinedClickable`），别做整卡跳转

---

## 3. 任务管理

```
LazyColumn
├─ 页头：「任务管理」28sp + 右侧「＋ 新建」胶囊按钮（accent 底白字）
├─ 完成度卡（hero 渐变）：百分比 26sp + 进度条(6dp, 圆角) + 「已完成 x / y 项」
├─ 筛选行：FilterPill ×4（全部/今日到期/高优先级/进行中）
├─ 任务卡 SoftCard
│   ├─ 左侧 3dp 优先级色条（danger/warning/success）
│   ├─ 标题 15sp SemiBold + 右侧完成勾选 24dp
│   ├─ 副行：截止时间(12sp) + 来源「来自 XX」+ 药丸
│   └─ 底部 3dp 进度条（进行中才有）
└─ 空态 EmptyState(「暂无待办 —— 收到包含任务的通知后会自动整理」)
```

要点：优先级色条**只画左侧**（`drawBehind` 画 3dp 竖条 + 圆角），不要整卡描边；逾期卡整卡 `danger 6%` 底 + 「已逾期」实心药丸。

---

## 4. 课表（周视图）

```
Column
├─ 页头：「课表」28sp + 右「＋」；副标题「共 N 门课 · 点方块可改」
├─ 今日卡（hero 渐变, r24）：日期胶囊 + 「今天有 N 节课」+ 每节一行（色条 + 课名 + 时间/地点/老师 + 右侧「第 X、Y 节」）
├─ 分组标题「本周课表」
└─ Row(横向 scroll)
    ├─ 左列固定 72dp：每格「第 X、Y 节」+ 时间(10sp)
    └─ 7 天 × 6 大节 网格
        ├─ 空格子：卡片色（深色 cardAlt / 浅色白）+ 中心「＋」12sp 极淡
        └─ 课程块：色值 22% 底 + 同色 1dp 描边 + 课名 13sp + 时间 10sp + 地点
```

尺寸记忆点：格高 96dp、格间距 6dp、圆角 14dp、左列与网格间距 8dp；底部 2dp 横向滚动指示条。
**整页只做一层 `verticalScroll`**，网格内部不要再套 `LazyColumn`，否则嵌套滚动会打架。

---

## 5. AI 聊天

```
Column
├─ 头部 Row：48dp 渐变头像 + 名称 17sp + 副行「人格 · 记忆 N 条 · 模型」(10.5sp)
├─ LazyColumn(weight 1f, reverseLayout = false, 自动滚到底)
│   ├─ 对方气泡：左上 12dp 尖角、其余 18dp，`cardAlt` 底，正文 15sp，右下「复制」
│   ├─ 我方气泡：右上 12dp 尖角，accent 底 + onAccent 字
│   └─ 卡片消息：图标 + 标题 + 状态药丸（用于「已新建待办」这类回执）
├─ 快捷 chips 行（首屏引导，横 scroll）
├─ 「深度思考」小胶囊（左侧，28dp 高）
└─ GlowChatInput（贴底 + imePadding）
```

要点：
- 气泡最大宽度 78%，正文行高 1.5 倍；长段落首行不缩进
- 流式输出时用「光标闪烁块」而不是 loading spinner
- 键盘弹出时底栏隐藏、输入框上移，用 `imePadding()` + `WindowInsets` 一次性算好

---

## 6. 我的（设置）

```
LazyColumn(top 8dp)
├─ 装饰卡 MoodFaceCard（顶部，宽 34%，居中）
├─ 渐隐分隔线（横向渐变 transparent → border → transparent, 1dp）
├─ 统计卡 SoftCard：4 个等分（数字 20sp Bold + 标签 10sp）
├─ 权限/开关分组 SoftCard
│   ├─ MenuRow：图标底 36dp + 标题 + 右侧文本/箭头
│   └─ MenuToggleRow：图标 + 标题(+橙色 hint) + 右侧开关（整行 toggleable）
├─ 资料分组 SoftCard：个人资料 / 头像
├─ 行为分组 SoftCard：置信度(带滑块弹窗) / AI 偏好
├─ 外观分组 SoftCard：主题外观（色板 + 明暗）
└─ 危险区：清除全部本地数据（danger 12% 底 + danger 字）
```

要点：
- **不放页面大标题**（靠人脸卡承担视觉重心）
- 分组之间留 12dp，组内行用 1dp 底边分隔（最后一行不画）
- 开关行未授权时显示橙色 hint「需要 XX 权限，点一下去授权」，整行点击触发授权，不要只让小开关可点

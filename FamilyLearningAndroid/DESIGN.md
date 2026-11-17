# DESIGN.md · 学习管理系统家长端

风格方向：**票券 / 档案世界**（明日方舟「众生行记」式的蓝白图纸 + 票根）。
参考方向由需求方钉死，不做风格发散；这里记录的是落地规则，改动请对照本文件。

## 一句话视觉

一张冷白的方格纸，上面钉着几张白色档案卡；卡片用极细的深墨线框住，
左上角一枚金色菱形索引，右上角一个两位编号；需要动作的地方只有一种信号蓝；
照片与印章是这套系统里唯一允许出现的“软”东西。

## 颜色（ui/theme/Color.kt）

| 令牌 | 值 | 用途 |
| --- | --- | --- |
| Ground | #F7FAFC | 页面底 |
| Grid | #EDF3F9 | 12dp 坐标网格 |
| Paper | #FFFFFF | 卡片面 |
| PaperAlt | #F3F8FC | 次级块（孩子行、输入框底） |
| Wash | #E6EEF6 | 中性填充 |
| Hairline | #D5E0EA | 1dp 细线：卡片、行、输入框 |
| HairlineSoft | #E7EEF5 | 禁用态细线 |
| Ink | #0D1319 | 正文与卡片外框（1.2dp） |
| InkSoft | #55616B | 说明文字 |
| InkFaint | #8A959E | 编号、页脚、单位 |
| Signal | #1668B8 | **唯一**的可操作色与数据色 |
| SignalDeep | #0A3F72 | 票根条、页标题 |
| SignalMid | #4E9BD6 | 票根条右侧状态 |
| SignalWash | #E8F1FA | Ghost 按钮底、选中导航底 |
| GoldMark | #C7A253 | **唯一**暖色：索引菱形、印章点缀 |
| Alarm | #AE3B2F | 仅删除/错误 |

规则：一屏之内不出现第二种蓝；金色只做 7dp 的小菱形与素材里的暖调，不做大面积。
红只给删除与错误文案。

## 字体与数字

- 系统无衬线（`FontFamily.SansSerif`），不用像素字体、不引第三方字体。
- 页标题 28sp / 600；面板标题 17sp / 600；正文 14–15sp；说明 12–13sp。
- 所有标题 `letterSpacing = 1.2sp`（tracked），营造图纸标注感。
- 数字一律 `fontFeatureSettings = "tnum"`（numerals），保证列表里分数纵向对齐。

## 结构件（ui/Sheet.kt，唯一皮肤库）

- `SheetBackground`：Ground + 12dp `Grid` + 左侧刻度尺（每 5 根加长）+ 右上双弧 + 四角定位括号。
- `SheetPanel(title, index)`：白面 1.2dp `Ink` 外框；四角内侧 `Signal` 细括号；
  标题左一枚 7dp `GoldMark` 菱形；标题与编号之间一条虚线；编号 `InkFaint`。
- `PageTitle`：`SignalDeep` 大字 + 28dp 蓝引导线 + 虚线收尾。
- `Action(tone)`：Primary 实心 `Signal`；Plain 白底 `Hairline`；Ghost `SignalWash` + `Signal` 边；Danger 实心 `Alarm`。
  按钮不再加装饰刻度（已移除，避免像乱码）。
- `Filter`：选中态白底 + 底部 2dp `Signal` 线 + 金菱形点；未选白底细框。
- `Perforation`：虚线 + 两端半圆撕口，用于票面分割。
- `TicketBar`：`SignalDeep` 深蓝通栏，左侧白色等宽码，右侧 `SignalMid` 状态词。
- `SealRow`：38dp 印章（素材去黑底后的透明 PNG），不加圆底。
- `NavDock`：白底 + 顶部一条细线；选中项 2dp 蓝条 + `SignalWash` 半透明底 + 蓝图标蓝字。

## 素材

`res/drawable-nodpi/`
- `art_header.jpg`（900×239）登录页票面插画，高 112dp，`ContentScale.Crop`。
- `art_tree.jpg`（900×367）首页「学习分析」面板内插画，高 96dp。
- `seal_mail / seal_bunnies / seal_jeep / seal_fish`（透明 PNG，38dp）印章，用于页脚与标题旁。

素材只做插画与印章，不做按钮底纹、不做全屏背景。

## 版式

- 页边距 18dp；面板间距 12dp；面板内边距 14–16dp；列表行内边距 12×10dp。
- 卡片圆角 0；输入框圆角 0；按钮圆角 0。唯一圆角是印章（圆形）。
- 列表行：白底 + 1dp `Hairline`，不再用 2dp 黑框。
- 每个 Tab 底部留 28dp 空白，避免被 `NavDock` 压住。

## 禁忌

- 不用 emoji 当图标；图标一律 `SheetIcon` 的 1.6px 方头线稿。
- 不用渐变文字、不用彩色阴影、不用大圆角卡片、不用卡片左侧粗色条。
- 不给同一个控件同时上边框 + 底色 + 阴影。
- 页面里不出现“eyebrow”式的小英文帽子标题（票根条除外，它是结构件）。

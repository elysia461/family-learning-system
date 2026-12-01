# 学习管理系统 · 网页端（家长端）

与 Android 端同一套视觉语言：**蓝白图纸 + 票券/档案**。白纸、极细描边、直角、加宽字距、
单一信号蓝（可操作与数据）+ 唯一一支暖金（菱形标记 / 印章）。素材只做插画与印章。

## 运行

```powershell
# 1) 后端（另开一个窗口）
cd D:\AndroidProjects\_ref\backend
node src/index.js            # http://127.0.0.1:8080

# 2) 前端
cd D:\AndroidProjects\_ref\frontend
node "D:/Node/node_modules/npm/bin/npm-cli.js" run dev    # http://127.0.0.1:5173
```

演示账号：`demo / demo123`（与 Web 端、Android 端共用同一套后端账号）。

> 说明：本机 `npm` 是 `npm.cmd`，在 MSYS bash 里直接 `npm ...` 会报
> `%1 is not a valid Win32 application`，所以统一走
> `node "D:/Node/node_modules/npm/bin/npm-cli.js"`（Windows 风格路径）。

## 构建

```powershell
node "D:/Node/node_modules/npm/bin/npm-cli.js" run build   # 产物在 dist/
```

`vite.config.js` 里 `minify: 'terser'`：本机 esbuild 在清理临时文件时报
`Access is denied`，改用 terser 规避（Terser 会提示包体积，属正常）。

## 设计令牌（`src/styles/index.css`）

| 令牌 | 值 | 用途 |
|---|---|---|
| `--ground` | `#f7fafc` | 纸面底色 |
| `--grid` | `#edf3f9` | 12/24px 坐标纸网格 |
| `--paper` / `--paper-alt` | `#ffffff` / `#f3f8fc` | 卡片 / 次级块 |
| `--wash` | `#e6eef6` | 轨道、选中背板 |
| `--hair` | `#d5e0ea` | 分隔线、输入框边 |
| `--ink` / `--ink-soft` / `--ink-faint` | `#0d1319` / `#55616b` / `#8a959e` | 三级文字 |
| `--signal` / `--signal-deep` / `--signal-mid` | `#1668b8` / `#0a3f72` / `#4e9bd6` | 主色（唯一信号蓝） |
| `--signal-wash` | `#e8f1fa` | 主色浅底 |
| `--gold` | `#c7a253` | 唯一的暖金（菱形、印章、警示标签） |
| `--alarm` | `#ae3b2f` | 删除 / 错误 |

约定：**圆角 0、阴影 0**；卡片一律 1px `--ink` 描边 + 四角蓝色内括号；表格表头小字宽字距。

## 结构

```
src/
├─ styles/index.css        # 全部令牌与组件收口（唯一皮肤文件）
├─ layout/index.vue        # 顶栏票根条 + 72px 侧栏 + 内容区
├─ views/login/index.vue   # 左侧票面（插画/要点/印章）+ 右侧登录票
├─ views/{dashboard,tasks,grades,analysis,awards,platform}/index.vue
├─ components/BaseChart.vue # ECharts 统一皮肤（蓝/浅蓝/暖金，虚线网格）
└─ assets/                 # 从 Android 端复用的印章与插画
```

## 截图

`D:\AndroidProjects\web_shots.sh` 一键跑：起后端 → 起 vite → 用 Edge headless 截 5 张到
`w1_login.png` … `w5_analysis.png`（1440×960）。

要点：每张图用独立的 `--user-data-dir`（否则 localStorage 里的登录态会让 `/login` 直接跳首页）；
登录态由 `public/preview.html` 调 `/api/auth/login` 写入 localStorage 后再跳目标路由。

## 素材使用守则

- 素材只做**插画与印章**，不做按钮底纹、不做全屏背景。
- 印章位优先用有颜色的三枚（星信封 / 鱼 / 小车）；白线稿类素材只允许放在深色底上。
- 一屏最多两处装饰，多了就变成贴图墙。

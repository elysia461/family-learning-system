# 少儿学习管理系统

少儿学习管理系统：手机（安卓）记录任务与成绩，网页端看趋势、做分析、管奖状。
界面为「蓝白图纸」风——冷白纸面 + 12px 坐标网格 + 细线框 + 深蓝票根条 + 金色小菱形。

## 目录结构

```
FamilyLearningAndroid/   安卓端（Jetpack Compose），DESIGN.md 是视觉规范
_ref/backend/            Node + Express + SQLite，端口 8080，同时托管前端构建产物
_ref/frontend/           Vue 3 + Vite + Element Plus 网页端，dev 端口 5173
```

## 跑起来

后端（同时提供 API 和网页静态托管）：

```bash
cd _ref/backend
npm install
npm start          # http://127.0.0.1:8080
```

网页端开发模式：

```bash
cd _ref/frontend
npm install
npm run dev        # http://127.0.0.1:5173，接口代理到 8080
npm run build      # 产物进 dist/，后端直接托管
```

安卓端：用 Android Studio 打开 `FamilyLearningAndroid/`，或 `./gradlew assembleDebug`。

演示账号：`demo / demo123`（后端首次启动会自动建库并写入示例数据）。
手机连电脑时先执行 `adb reverse tcp:8080 tcp:8080`，App 里服务器地址填 `http://127.0.0.1:8080/`。

## 界面

| 网页端首页 | 成绩趋势 |
| --- | --- |
| ![首页](w2_dash.png) | ![成绩](w4_grade.png) |

| 登录 | 电子奖状 |
| --- | --- |
| ![登录](w1_login.png) | ![奖状](w6_awards.png) |

安卓端截图见 `a1_login.png` ~ `a5_mine.png`。

## 说明

- `_ref/backend/src/auth.js` 里 JWT 密钥有一个开发用默认值，正式部署请用环境变量 `JWT_SECRET` 覆盖。
- 仓库不包含 `node_modules`、构建产物、`_ref/backend/bin`（cloudflared）与 APK，按上面的步骤自行安装/构建。

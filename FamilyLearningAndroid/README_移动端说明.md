# 学习管理系统（Android 家长端）

《家庭少儿智能学习管理系统》的安卓移动端，直接调用原有 Node.js 后端的 `/api` 接口，没有另做一套业务逻辑。

> 应用名（桌面图标下显示）为「学习管理系统」，包名仍是 `com.familylearning.mobile`。

## 一、怎么跑起来

1. 启动后端（在原项目 backend 目录）：

   ```bash
   cd D:\AndroidProjects\_ref\backend
   node src/index.js
   ```

   浏览器访问 http://127.0.0.1:8080/api/health 应返回 `{"code":0,...}`。

2. 模拟器转发端口（每次重启模拟器后都要执行一次）：

   ```bash
   adb reverse tcp:8080 tcp:8080
   ```

3. 用 Android Studio 打开 `D:\AndroidProjects\FamilyLearningAndroid`，运行到模拟器。

   App 默认连 `http://127.0.0.1:8080/`；换真机时在「我的 → 服务器地址」改成电脑的局域网 IP（如 `http://192.168.1.10:8080/`）。

4. 登录账号：`demo` / `demo123`（后端自带演示账号，家长昵称「张女士」）。

## 二、做了什么

| 页面 | 功能 | 用到的接口 |
|---|---|---|
| 登录 / 注册 | 账号密码登录、注册新账号、登录页可改服务器地址 | `POST /api/auth/login`、`POST /api/auth/register` |
| 首页 | 问候、当前孩子信息、孩子切换、任务概况（全部/待完成/进行中/已完成/完成率）、本周学习时长柱状图、学习分析 | `/api/family/children`、`/api/tasks/stats`、`/api/grades/study-time`、`/api/analysis/summary`、`/api/analysis/suggestions` |
| 任务 | 按状态筛选、新建任务（截止时间用滚轮选 年/月/日/时/分）、任务从「待完成 → 进行中 → 已完成」推进 | `GET/POST /api/tasks`、`PATCH /api/tasks/{id}/status` |
| 成绩 | 平均分/最高分、各科平均柱状图、录入成绩（考试日期用滚轮选）、删除成绩 | `GET/POST /api/grades`、`DELETE /api/grades/{id}` |
| 我的 | 账号信息、孩子档案、添加孩子、服务器地址、退出登录 | `/api/auth/userinfo`、`GET/POST /api/family/children` |

### 界面风格

蓝白「图纸」风：浅灰蓝底 + 28dp 细网格 + 细细的深色描边 + 直角 + 加宽字距，标题前有一根蓝色小竖条，底部导航用线性图标。

- 配色在 `ui/theme/Color.kt`（`Grass` 是主蓝 `0xFF1B6DC1`，`Gold` 是标题深蓝），字体在 `ui/theme/Type.kt`（系统无衬线体 + 0.6~1.2sp 字距）。
- 所有皮肤组件集中在 **`ui/Stardew.kt`**（文件名是历史遗留，内容是 `PixelPanel`、`PixelButton`、`PixelChip`、`PixelField`、`PixelStat`、`PixelProgress`、`PixelIcon`、`PixelNavBar`）。想换配色只改 `Color.kt` 就行，页面代码不用动。

### 时间选择器

`ui/WheelDateTimePicker.kt` 里自己实现了两个东西，没有引第三方日期控件：

- `WheelPicker`：一个可上下滑动、松手自动吸附到整格的滚轮（LazyColumn + `rememberSnapFlingBehavior`）。
- `DateTimeWheelDialog`：把 年 / 月 / 日 / 时 / 分 五个滚轮并排放在一个弹窗里，**24 小时制**，返回 `"2027-11-15 20:00"`；`showTime = false` 时只选日期，返回 `"2026-11-15"`（成绩页用这个）。

## 三、代码结构（刻意保持简单）

```
app/src/main/java/com/familylearning/mobile/
├── MainActivity.kt          // 入口，只负责 setContent
├── data/
│   ├── Models.kt            // 后端返回的数据类，字段都有默认值
│   ├── ApiService.kt        // Retrofit 接口，一个方法对应一个后端接口
│   ├── ApiClient.kt         // OkHttp + Retrofit 单例，自动加 Authorization 头
│   └── Session.kt           // SharedPreferences 存 token、服务器地址、昵称
└── ui/
    ├── AppViewModel.kt      // 唯一的 ViewModel，一个 UiState 管所有页面数据
    ├── AppRoot.kt           // 登录页 / 主界面（底部四个 Tab）切换
    ├── LoginScreen.kt       // 登录、注册、改服务器地址
    ├── HomeTab.kt           // 首页
    ├── TaskTab.kt           // 任务页
    ├── GradeTab.kt          // 成绩页
    ├── MineTab.kt           // 我的
    ├── WheelDateTimePicker.kt // 滚轮式日期时间选择器
    ├── Stardew.kt           // 皮肤组件库（面板/按钮/标签/进度条/线性图标/底部导航）
    └── Common.kt            // 共用小组件（孩子切换 chips、统计卡片、提示条）
```

没有 Hilt、没有分 module、没有 MVI，就是「一个 ViewModel + 几个 Composable 页面」。

## 四、依赖

`gradle/libs.versions.toml`：Retrofit 2.11.0、converter-gson、okhttp logging-interceptor 4.12.0、kotlinx-coroutines-android 1.9.0、lifecycle-viewmodel-compose 2.9.0。

`AndroidManifest.xml`：`INTERNET` 权限 + `usesCleartextTraffic="true"`（后端是 http）。

## 五、界面截图

- `D:\AndroidProjects\p1_login.png` 登录页
- `D:\AndroidProjects\p2_home.png` 首页
- `D:\AndroidProjects\p3_task.png` 任务页
- `D:\AndroidProjects\p4_grade.png` 成绩页
- `D:\AndroidProjects\s_mine2.png` 我的（当前版本）
- `D:\AndroidProjects\s_picker2.png` 截止时间的滚轮选择器
- `D:\AndroidProjects\s_datepick.png` 成绩页的日期选择器

## 六、关于实验 4

这个工程最早是「实验4 π 计算」的 JNI 项目，App 只做家庭学习管家以后，实验 4 的界面、Kotlin 原生声明和 CMake 构建都已从 App 中移除（现在 APK 里没有 `libmobile.so`）。`app/src/main/cpp/` 下的 C 代码和 `src/main/jniLibsObf/` 下的混淆库仍留在仓库里备查。

## 七、已知限制 / 可以继续做的

1. 学习时长要真实的「进行中 → 已完成」才会累计，刚演示时是 0 分钟，页面里有提示。
2. 成绩趋势接口 `/api/grades/trend` 已预留，页面暂时只画了各科平均分。
3. 薄弱点分析 `/api/analysis/weakness` 还没做单独页面。
4. 孩子档案暂时只能新增，没做编辑/删除。

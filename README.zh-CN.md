# MineSweeper

[English](README.md)

这是一个使用 Kotlin 和 Jetpack Compose 构建的 Android 扫雷应用。它不只是一个基础版扫雷克隆，而是在经典玩法之上加入了账号体系、金币经济系统、可购买道具、本地历史记录、多语言界面、音频控制以及在线排行榜等功能。

## 项目概览

MineSweeper 采用了较现代的 Android 项目结构，清晰划分了 `presentation`、`domain` 和 `data` 层。核心扫雷循环完全可以在本地离线运行，而登录、进度同步、背包同步和排行榜提交等功能则通过远程 API 提供支持。

应用当前支持：

- 经典扫雷玩法，包含初级、中级和高级三种棋盘
- 首次点击安全，不会直接踩雷
- 长按插旗，以及空白区域自动扩展翻开
- `Shield` 和 `Scanner` 两种道具
- 基于 Room 的本地对局历史记录
- 账号登录与注册
- 每日签到奖励与金币经济系统
- 登录用户的金币和背包同步
- 全球排行榜查看与成绩提交
- 英语、西班牙语和中文界面文案
- 可切换的背景音乐与音效
- 通过截图测试验证的响应式 Compose 布局

## 截图

### 游戏界面

![Game Screen](app/src/test/snapshots/images/GameScreen_PhonePortrait_BEGINNER.png)

### 设置界面

![Settings Screen](app/src/test/snapshots/images/SettingsScreen.png)

### 排行榜界面

![Leaderboard Screen](app/src/test/snapshots/images/LeaderboardScreen.png)

## 玩法特性

### 核心规则

- `Beginner`：`9 x 9` 棋盘，`10` 颗雷
- `Intermediate`：`16 x 16` 棋盘，`40` 颗雷
- `Expert`：`30 x 16` 棋盘，`99` 颗雷
- 玩家第一次点击的格子一定不是地雷
- 长按可对未翻开的格子进行插旗或取消插旗
- 翻开空白格时，会以广度扩展的方式自动翻开相邻安全区域
- 当所有非雷格子都被翻开时判定为胜利
- 当翻开地雷时判定为失败

### 道具系统

这个项目在传统扫雷基础上加入了轻量化成长机制：

- `Scanner`（`100` 金币）：安全翻开一个格子，或将地雷安全处理为已插旗状态
- `Shield`（`200` 金币）：抵消一次踩雷失败，并将该雷格处理为已插旗

只要在对局中使用了任意道具，该局就会被标记为非排位模式，因此不会提交到全球排行榜。

### 成长与联机能力

- 每日签到可获得金币，并累计签到连击
- 金币可在商店中购买道具
- 登录用户可将金币和背包数据同步到后端
- 未使用道具的胜利对局可以提交到排行榜
- 即使不登录，游客模式下也可以体验完整的本地扫雷流程

## 用户流程

1. 启动应用后直接进入游戏界面
2. 以游客身份游玩，或从设置中进入登录/注册
3. 选择难度并开始一局游戏
4. 在历史记录中查看本地对局结果
5. 通过每日签到获取奖励，并在商店购买道具
6. 登录后且未使用道具时，可提交符合条件的排行榜成绩

## 技术栈

- `Kotlin`
- `Jetpack Compose` + `Material 3`
- `Navigation Compose`
- `Hilt` 依赖注入
- `Room` 本地历史记录存储
- `DataStore Preferences` 存储用户会话、经济数据、背包和音频设置
- `Retrofit` + `OkHttp` + `kotlinx.serialization` 负责网络访问
- `Media3` 用于背景音乐和音效播放
- `JUnit`、`MockK`、`Truth`、`Turbine`、`Robolectric`
- `RoBorazzi` 用于 Compose 截图测试

## 架构说明

项目采用分层架构：

- `presentation`：Compose 页面、导航、UI 状态和 ViewModel
- `domain`：模型、仓储接口以及业务用例
- `data`：Room、DataStore、Retrofit API、DTO 和仓储实现
- `di`：Hilt 依赖注入模块

### 高层数据流

```text
Compose UI
  -> ViewModel
  -> Use Case
  -> Repository Interface
  -> Repository Implementation
  -> Local storage / Remote API
```

### 本地持久化

- 对局历史保存在 Room 的 `game_records` 表中
- 用户会话、语言、金币、签到 streak、音频开关和背包数据保存在 DataStore 中
- 即使网络不可用，应用也优先保证本地核心玩法的可用性和流畅度

### 远程接口集成

应用当前通过远程后端提供以下能力：

- `POST /login`
- `POST /register`
- `GET /leaderboard`
- `POST /leaderboard`
- `GET /economy`
- `POST /economy`
- `GET /inventory`
- `POST /inventory`

源码中的当前后端地址：

`https://minesweeperfastifyapi-production.up.railway.app/`

后端仓库：

[Minesweeper_Fastify_API](https://github.com/yeweijiehust/Minesweeper_Fastify_API)

## 项目结构

```text
MineSweeper/
├─ app/
│  ├─ src/main/java/com/example/minesweeper/
│  │  ├─ data/
│  │  ├─ di/
│  │  ├─ domain/
│  │  ├─ presentation/
│  │  ├─ ui/theme/
│  │  ├─ MainActivity.kt
│  │  ├─ MainViewModel.kt
│  │  └─ MinesweeperApplication.kt
│  ├─ src/main/res/
│  │  ├─ raw/                # 背景音乐和音效资源
│  │  └─ values/
│  ├─ src/test/              # 单元测试和截图测试
│  └─ src/androidTest/       # 仪器测试与 Compose UI 测试
├─ gradle/
├─ build.gradle.kts
└─ settings.gradle.kts
```

## 值得关注的实现细节

### 游戏逻辑

- 棋盘会在第一次点击后才正式生成，从而保证首击安全
- 空白区域翻开使用基于队列的 flood-fill 扩展
- 胜负状态由棋盘状态推导得出，而不是手动维护
- 高级棋盘在竖屏下会进行视觉转置，便于在小屏设备中更好显示

### 状态管理

- 每个主要功能模块都有自己的 `ViewModel`
- 界面状态由 `StateFlow` 和 Compose 的状态收集驱动
- 仓储层通过 Flow 暴露金币、背包、语言和当前用户状态

### 音频

- Activity 恢复时播放背景音乐，失去焦点时暂停
- 点击、插旗、胜利和爆炸都带有对应音效
- 用户可以在设置页中独立控制 BGM 和 SFX

## 测试

项目包含多层测试覆盖：

- Domain 用例测试
- Repository 测试
- ViewModel 测试
- Room DAO 仪器测试
- Compose UI 交互测试
- 基于 RoBorazzi 的截图回归测试

常用命令：

```bash
./gradlew test
./gradlew connectedAndroidTest
```

Windows 下：

```powershell
.\gradlew.bat test
.\gradlew.bat connectedAndroidTest
```

## 快速开始

### 环境要求

- 已安装较新的 Android Studio 和对应 SDK
- JDK `17`
- 与项目配置匹配的 Android SDK
- 若要使用登录、同步经济数据或排行榜，需要联网

### 本地运行

1. 克隆仓库
2. 使用 Android Studio 打开项目
3. 等待 Gradle 同步完成
4. 在模拟器或真机上运行 `app` 配置

### 构建配置

- `minSdk`：`26`
- `targetSdk`：`36`
- Java/Kotlin 目标版本：`17`
- `app` 模块已启用 Compose

## 按页面划分的功能摘要

### 游戏页

- 棋盘渲染
- 计时器、状态和旗帜计数
- 难度切换
- 重新开始
- 道具控制
- 游戏结束弹窗

### 设置页

- 登录/登出入口
- 语言切换
- 音频开关
- 每日签到
- 跳转到帮助、商店、历史和排行榜

### 商店页

- 金币余额展示
- `Scanner` 和 `Shield` 的购买流程
- 道具持有数量展示

### 历史记录页

- 本地对局列表
- 胜负结果展示
- 难度与耗时信息
- 按时间倒序显示的记录

### 排行榜页

- 按难度筛选排行榜
- 远程加载与错误状态处理
- 带日期信息的排位结果展示

## 这个项目的亮点

这个项目很好地展示了如何把一个经典小游戏扩展成更完整的产品形态。它把确定性的游戏逻辑、本地持久化、远程同步、响应式 Compose UI、依赖注入和多层测试组合在一个体量适中的 Android 工程中，既容易理解，也具备不错的完整性。

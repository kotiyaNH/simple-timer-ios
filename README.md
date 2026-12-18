# kotiyaの哈基米4.实验室 · 安卓管理后台

面向 `kotiya.kz.ci` 的原生 Android 管理平台（Jetpack Compose + Kyant0 Backdrop 液态玻璃），当前版本 **v2.1.0**（`ci.kz.kotiya.admin`，versionCode 27）。

> 本仓库为私有管理后台，不发布公开 Release；安装包仅通过私有 Actions Artifact 分发。

## 功能概览
- **管理员登录**：对接现有 Supabase Auth（邮箱 + 密码），自动记忆邮箱，401 过期自动清理会话并提示。
- **留言管理**：查看最新 200 条留言、关键词实时搜索（昵称/正文）、一键刷新、删除前二次确认。
- **公告管理**：启动自动读取当前线上公告、首页横幅实时预览、200 字上限实时计数、发布与一键撤下。
- **快捷玻璃卡组（设置页）**：适配 Uiverse.io 扇形液态玻璃卡片组，点击展开后可直达留言板、公告栏或一键同步数据。
- **外观与多端适配**：深色 / 浅色 / 跟随系统切换；窄屏底部悬浮液态玻璃胶囊导航，宽屏（≥840dp）自动切换右侧悬浮导航栏。

## 本地构建与测试
```bash
./gradlew testDebugUnitTest assembleDebug --no-daemon
```
产物位于 `app/build/outputs/apk/debug/app-debug.apk`。

> **签名提示**：本项目的包名为 `ci.kz.kotiya.admin`。若手机上已安装正式签名版旧管理后台，使用 Debug 签名 APK 安装前需先卸载旧版，或使用原有 keystore 重新签名后再覆盖安装。

## 开源协议与致谢
- 本项目沿用 [LICENSE](LICENSE)（GPL-2.0）。
- 液态玻璃折射：[Kyant0 Backdrop](https://github.com/Kyant0/AndroidLiquidGlass)。
- 扇形玻璃卡组组件改编自 Uiverse.io by `codebykay101`（MIT License）。

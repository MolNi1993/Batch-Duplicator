<p align="center">
  <img src="docs/icon.png" width="112" alt="Batch Duplicator 应用图标">
</p>

<h1 align="center">Batch Duplicator</h1>

<p align="center">
  <b>一次将文件夹和文件复制到多个目标文件夹——完全离线。</b><br>
  多个目标 · 勾选文件夹 · 后台复制 · 11 种语言
</p>

<p align="center">
  <a href="LICENSE"><img alt="许可证：Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84">
  <a href="../../releases/latest"><img alt="版本 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="无需网络权限" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <b>中文</b> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Batch Duplicator 可将整个文件夹（含所有子文件夹）和单个文件**一次性复制到任意多个目标文件夹**。它使用 Android 的存储访问框架（Storage Access Framework），因此适用于内部存储、SD 卡、U 盘和文档提供程序，无需宽泛的“所有文件”权限。应用在手机上显示为 **Duplicator**。

**下载：**APK 位于[发布页面](../../releases/latest)。需要 Android 7.0 或更高版本。

## 截图

<p align="center">
  <img src="docs/screenshots/zh/1_language.png" width="250" alt="首次启动：选择语言">
  <img src="docs/screenshots/zh/2_main.png" width="250" alt="复制到两个目标">
  <img src="docs/screenshots/zh/3_settings.png" width="250" alt="设置：语言与调试日志">
</p>

## 功能

- **勾选文件夹，无需逐个选择**——只需授权一次基础文件夹，即可在任意层级勾选任意多个文件夹（“打开”“上一级”“全选此处”“全不选”）。勾选的子文件夹会单独复制，而不是整个基础文件夹。
- **一次复制到多个目标**——内容会复制到每个目标。“全选此处”一键将某文件夹的所有子文件夹设为目标。
- **文件名冲突：**覆盖、跳过或重命名（保留两者）。
- **进度显示**百分比、已用时间和预计剩余时间——在应用内和通知中均可查看。
- **可在后台继续运行**（前台服务）。如果 Android 15 及以上版本在 6 小时限制时结束任务，任务会正常停止；选择“跳过”重新开始即可继续。
- **11 种语言：**英语、德语、普通话、印地语、西班牙语、法语、阿拉伯语、孟加拉语、葡萄牙语、俄语、乌尔都语（支持从右到左书写）。首次启动时选择，可在设置中更改。
- **调试日志（.txt）：**安装后前 24 小时启用，之后在每次启动后的第一分钟启用。在设置中可立即开始记录、设置每次启动后的分钟数（1–525600）或始终记录。可通过菜单查看、分享、保存或删除日志——不会自动发送任何内容。
- **重置**和**退出**按钮始终显示在底部。
- 无网络权限、无广告、无跟踪、不将应用数据备份到云端。

## 使用方法

1. 点按**选择文件夹**并授权一个基础文件夹；勾选要复制的文件夹（或点按**添加文件**）。
2. 点按**选择目标文件夹**，授予访问权限并勾选一个或多个目标。
3. 选择选项（子文件夹、文件名冲突），然后点按**开始复制**。

## 从源代码构建

要求：Android Studio，或 JDK 17+ 加 Android SDK（平台 35）。

```bash
./gradlew assembleRelease        # Windows: gradlew.bat assembleRelease
./gradlew testReleaseUnitTest
```

未作额外配置时，发布版本使用本地调试密钥签名。若要使用自己的密钥，请在项目文件夹中创建 `signing.properties`（已被 git 忽略），填写 `storeFile`、`storePassword`、`keyAlias` 和 `keyPassword`。

界面文本由 `tools/strings_data.py` 生成（`python3 tools/gen_strings.py app/src/main/res`）。

## 技术细节

Kotlin、Views + Material 3，minSdk 24（Android 7.0），targetSdk 35。20 项自动化测试（JUnit + Robolectric）。

## 许可证

Apache License 2.0——参见 [LICENSE](LICENSE)。

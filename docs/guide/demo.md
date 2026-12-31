# 运行 Demo

在 Android Studio 中打开仓库根目录，完成 Gradle Sync，选择 `demo` 模块并运行。

正式提供下载的 Demo APK 随本仓库的 [GitHub Releases](https://github.com/mariamjensen42-glitch/COUI-Kit/releases) 发布，也可从对应的 Actions 构建下载。排查 release 版崩溃时，使用同一次构建的 R8 mapping 文件。[CI 构建与下载](../development/ci.md#触发与产物)

## 本地签名

本地开发可直接使用默认 debug keystore。本仓库的发行 APK 使用 fork 专用证书。同包名的 APK 只有签名匹配才能覆盖安装。维护者可将仓库根目录的 [signing.properties.example](../../signing.properties.example) 复制为 `signing.properties`，填写仓库外的密钥路径、别名和密码。`debug` 和 `release` 共用此配置。

## 查找接入示例

从[组件文档](../components/README.md)或[效果文档](../effects/README.md)查看公开 API 的用法。完整调用可在 [Demo 源码](../../demo/src/main/java/com/itos/coui/demo/)中查阅。

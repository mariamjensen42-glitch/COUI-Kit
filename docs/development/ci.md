# Demo CI 与 PR 检查

指向 main 的 PR 自动运行 Android 与 Note 检查，无需维护者密钥。需要固定签名的开发版 Demo 时，由维护者在 main 的提交标题前加 `[ci]`，或在 Actions 手动选择受信任的分支运行“Demo 打包”。

## 触发与产物

| 操作                     | 结果                                                                               |
|------------------------|----------------------------------------------------------------------------------|
| main 普通 push           | Demo job 跳过，不占用 Android 构建 Runner                                                |
| main 最新提交标题以 `[ci]` 开头 | 构建使用本仓库固定证书签名的 release，上传 APK 与对应 mapping                                 |
| Actions 手动运行 Demo 打包   | 构建所选受信任分支，日常使用 main                                                              |
| 发布 GitHub Release     | 从该 Release 的 Tag 构建固定签名 Demo，验签后将 APK 附到对应 Release                              |
| Actions 手动选择发行 Tag 运行 Demo 打包 | 为已有 Release 补发该 Tag 的签名 APK，同名附件须与新构建的校验和一致 |
| 指向 main 的 PR           | 自动执行 Note、Lint、Demo debug/release、库发行文件和 ABI 检查，保留 Compose 编译报告，Android 检查通过后保留 Demo Release APK |
| Actions 手动运行 Demo 多选弹窗帧时间采集 | 在独立模拟器运行多选弹窗场景，保留 Perfetto trace、帧统计和设备信息 |
| Actions 手动运行发布库预览版     | 构建并检查库产物，上传 GitHub Packages；见[发布指南](publishing.md)                               |
| 推送发行 Tag               | 正式版和 Alpha 的发布渠道见[发布指南](publishing.md#渠道与版本来源) |

前缀判断使用本次 push 最后一个提交的标题，不扫描之前的提交。GitHub 的 startsWith 比较不区分大小写。条件在 job 层执行，因此普通 push 仍可能显示 skipped 工作流记录。PR 检查不受此前缀限制，也不按文档路径整体跳过，避免必需检查一直 Pending。

每次成功构建的 APK 和配套 R8 mapping 都保存在该次 Actions 的 Artifacts，保留期以工作流配置为准。正式版和预览版公开时，同一份签名 APK 会以 `COUI-Demo-<version>.apk` 附到对应 Release。

发行 Tag 必须指向 main 历史中的提交，APK 的 `versionName` 必须等于去掉首字母 `v` 的 Tag。Gradle 直接用当前 HEAD 的完整 Git 历史计数生成 `versionCode`。独立上传 job 核对远端 Tag 的提交和 APK 的 SHA-256。重跑遇到同名同校验和的附件时直接成功，校验和不同时保留已有附件并报告失败。

## 签名凭据

本地配置见 [Demo 签名](../guide/demo.md#本地签名)。CI 与维护者本地发行构建使用同一把 fork 专用密钥，在本仓库的 Actions Secrets 配置：

| Secret                  | 内容                        |
|-------------------------|---------------------------|
| KEYSTORE                | Demo keystore 的 Base64 内容 |
| KEYSTORE_PASSWORD       | keystore 密码               |
| KEYSTORE_ALIAS          | keystore 中的签名别名         |
| KEYSTORE_ALIAS_PASSWORD | key 密码                    |

例如由维护者上传仓库外的已有密钥，命令中的路径替换为实际路径，不将 Base64 写入终端输出或 Git：

~~~sh
base64 < /path/to/coui-demo.jks | gh secret set KEYSTORE --repo mariamjensen42-glitch/COUI-Kit
~~~

其他三个字段通过 GitHub Settings → Secrets and variables → Actions 填写。PR 不注入这些凭据，使用 Runner 默认测试签名；包括 fork PR 在内，都不需要维护者密钥。构建代码通过 pull_request 执行，不使用 pull_request_target 执行贡献者代码。

Demo 工作流将密钥放在 Runner 临时目录，仅在签名步骤传入同名环境字段；缺少 Secret 会失败，不改用临时证书分发。带签名构建关闭 configuration cache，依赖缓存不存储密钥；任务结束清理临时密钥。

## 检查与失败处理

- [PR Android 工作流](../../.github/workflows/pr-checks.yml)持有实际 Gradle 命令，不执行单测、模拟器或真机测试。
- PR 同时执行发行 Tag 版本和渠道的无凭据自检。
- [Note 工作流](../../.github/workflows/verify-notes.yml)检查目录、格式、链接与归档封印，归档比较使用 PR base SHA。
- [Demo 打包工作流](../../.github/workflows/demo-ci.yml)签名并验证 APK，再由独立 job 将发行 Tag 的 APK 附到已有 Release。构建 job 持有只读权限，上传 job 持有 `contents: write`。
- PR Android 检查对 `coui`、`coui-material3` 与 `coui-icons` 分别执行 Lint，生成同版本的本地 Maven 产物及源码、API 文档，并运行共用的[发行检查脚本](../../.github/scripts/verify-maven-artifacts.cjs)。检查覆盖独立坐标、非空归档、模块依赖边界、许可及核心动画依赖版本声明。Maven 产物仅用于本地检查；[预览发布](publishing.md)独立手动触发。
- `:dumpPublishedAbi` 使用与项目 Kotlin 对应的 Kotlin ABI Tools，从三个本地发行 AAR 的 `classes.jar` 生成 JVM ABI。PR 将结果与根目录 `api/` 对比。新增、移除或改变签名都会显示差异。确认兼容性和公开契约后，将改动涉及的 `.api` 文件随 PR 一起更新。ABI 检查覆盖 JVM 签名，组件行为、资源和源码兼容性仍按实际调用方验证。
- PR 在库和 Demo 的 release 构建中通过 `-Pcoui.composeCompilerReports=true` 生成稳定性报告与汇总指标。Debug 构建单独执行，避免共用输出目录的文本报告被覆盖。诊断时用同一工具链的 release 报告定位到具体函数和参数。PR 不按全库比例或 `unstable` 总数设阈值。
- [多选弹窗帧时间工作流](../../.github/workflows/demo-performance.yml)仅手动触发，使用无发行凭据的 Demo Release 和 API 36 x86_64 AOSP 模拟器。模拟器使用 720 × 1600、280 dpi 和 Skia Vulkan，采样前以 ART `speed` 模式编译 Demo 并等待系统启动负载回落，每种窗口配置采集一轮。结果用于检查脚本、交互和 trace，真机基线及发布验收条件见[交互性能验收](validation.md#交互性能验收)。

Demo 分支构建与 PR 检查的新任务取消同一分支的旧任务。同一 Tag 的 Demo 发行串行执行，进行中的任务会继续运行。库发布也保留正在上传的任务并串行执行。失败时查看 Actions 中的报错与诊断附件，修复原因；不关闭 Lint、R8 或增加整包 keep 来使检查表面通过。Lint 警告按其实际影响处理，不新增历史问题 baseline。

配置主分支必需检查时，使用“Android Lint 与 Demo 构建”和“校验 Note 目录、格式与归档”这两个 job 名称，并先确认它们能在 PR 上完成。维护者审核和 bypass 单独配置。

本地检查命令见[验证与评审](validation.md)。CI 编译成功不代表 GPU、触摸、无障碍或原厂 1:1 效果已经验收。

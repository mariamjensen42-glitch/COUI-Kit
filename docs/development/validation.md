# 验证与评审

按改动选择能暴露差异的最小用例。PR 写明实际入口、输入、检查结果，以及相关但未执行的检查、原因和待验收项

## 原厂对照与设备验收

- 按[开发流程](workflow.md#双向核查与交付)完成原厂与移植的双向核查。对比事件前后、动画中段、退出和再次进入，不能只看最终位置
- 视觉和输入对照使用同一原厂版本、尺寸、density、明暗主题、字体和操作序列。按影响检查隐藏恢复、RTL、键盘和无障碍。性能结论须有可复现的设备条件与测量数据
- 分别说明源码核对、原库执行、构建和真机结果。参数一致或 CI 通过不能证明 1:1，具体证据范围见[复刻指南](replication-guide.md#6-验证原理不伪造验收)

## 模拟器启动与验收

以下为本机已验证的配置，按授权范围执行。每条命令中的 `SERIAL` 都要替换为本次确认的模拟器序列号

1. 用 `adb devices -l` 列出设备，对模拟器用 `adb -s SERIAL emu avd name` 核实名称。已有 `Pixel_10` 时复用，未运行时用 `android emulator start --cold Pixel_10` 启动，再查序列号。等待 `adb -s SERIAL shell getprop sys.boot_completed` 返回 `1`
2. 用 `adb -s SERIAL shell getprop ro.build.version.sdk_full` 核实系统。本机已验证 Android 17（37.1）、主机 GPU 加速。用 `adb -s SERIAL shell dumpsys package com.itos.coui.demo` 查看版本和首次安装时间。旧包缺少新入口时先确认是否获准更新
3. 获准构建、签名和安装时，在仓库根目录运行 `./gradlew.bat :demo:assembleDebug --no-configuration-cache`，成功后运行 `adb -s SERIAL install -r demo/build/outputs/apk/debug/demo-debug.apk`。核对安装结果与同目录的 `output-metadata.json`。未提交改动可能共用版本号，须确认本次构建产物已安装。签名冲突时保留旧包并报告
4. 本机 SkiaGL 曾导致底部导航出现黑块。冷启动后检查 `adb -s SERIAL shell getprop debug.hwui.renderer`，需要时在启动 Demo 前运行 `adb -s SERIAL shell setprop debug.hwui.renderer skiavk`。此设置影响模拟器中新启动的应用进程，重启后可能失效
5. 用 `adb -s SERIAL shell am start -W -n com.itos.coui.demo/.MainActivity` 打开 Demo。若旧进程仍使用旧管线，在可中断时加 `-S` 重启 Demo。用 `adb -s SERIAL shell dumpsys gfxinfo com.itos.coui.demo` 确认 `Pipeline=Skia (Vulkan)`
6. 检查底部导航、悬浮按钮、阴影与模糊，再从目录逐项进入新增页面，验证默认值、边界值、交互和返回重进。记录实际运行环境及未覆盖项。模拟器验收与原厂设备对照分别报告

## 交互性能验收

改动弹窗、滚动、手势或共享绘制效果时，先固定输入序列和对照版本。使用同一设备、系统、实际刷新率、渲染管线、主题、动画缩放和编译状态重复测试。保留 APK 校验和和源码版本。先在模拟器检查场景可重跑，再用真机的 Release 包建立基线。高刷机型单独采集。同一操作在 trace 中可重复超时或对照版本确认退化时，先定位并复测再放行。

### 多选弹窗

使用 Demo 的「多选弹窗」和「多选弹窗（长列表）」。每种窗口配置各跑五轮。每轮重启 Demo 进程，导航到弹窗页，再采集普通多选的首次打开、连续勾选、60 项长列表快滑、普通多选四次快速关开。启动应用和进入弹窗页的耗时不计入场景。脚本核对滚动前后固定操作区位置、连续勾选结果和重开后选中状态。

获准测试时，先按已确认的序列号覆盖安装当前 `:demo:assembleRelease` 产物。在 Android 13 或更新的已解锁目标设备上使用竖屏，保留系统动画，等待系统空闲。安装 Perfetto 的 Python 包后运行以下命令。在 PowerShell 中将 `SERIAL` 换成实际序列号，`--out` 指向尚未创建的输出目录。

~~~powershell
python -m pip install perfetto
$perfOut = Join-Path $env:TEMP ('coui-multi-choice-' + [guid]::NewGuid().ToString('N'))
python -X utf8 demo/tools/multi_choice_perf.py --serial SERIAL --out $perfOut
~~~

可用 `--capture-only` 和 `--analyze-only` 分开操作。若已有本机 Trace Processor 二进制，用 `--trace-processor` 指定其路径。[测量脚本](../../demo/tools/multi_choice_perf.py)在设备上注入触摸与返回事件，在每段操作前后记录设备时间，再用 trace 的时钟快照对齐。截图、界面树读取和场景之间的导航都在统计窗口外。

用 `summary.json` 对比每轮应用截止时间错过数、连续超时样本与 P95/P99，用 `frames.csv` 和 `.pftrace` 回溯具体帧。帧统计按场景、Demo 进程和显示帧编号聚合，记录应用图层的实际结束时间与期望截止时间之差。可关联输入和显示帧时，首开还记录应用收到抬手到首个弹窗显示帧结束的时间。实机触摸到屏幕发光的延迟需另行测量。模拟器结果用于发现异常，发布结论以真机复测为准。

也可在 Actions 手动运行「Demo 多选弹窗帧时间采集」。模拟器每种窗口配置采集一轮。下载 `demo-performance-*` 中的 `measurements`、提交 SHA、APK 校验和和渲染信息，核对场景及采样完整性。

## 文档与静态检查

检查 UTF-8 编码、相对链接、章节锚点和目录可达性。示例与当前公开 API 对照，移动页面时检查其他文档、PR 模板、AGENTS 和活跃 Note 的入站链接

在仓库根目录运行 `git diff --check`。复现 Note 检查时使用 Node.js 24，无需安装 npm 依赖

~~~sh
node --experimental-strip-types .agents/skills/write-notes-like-deepseek/scripts/verify-agent-note-tree.ts
node --experimental-strip-types .agents/skills/write-notes-like-deepseek/scripts/verify-agent-note-format.ts
node --experimental-strip-types .agents/skills/write-notes-like-deepseek/scripts/verify-archived-agent-notes.ts
~~~

Note 检查只覆盖目录、格式、链接和归档封印。检查整个分支的归档变动时，将 `AGENT_NOTE_ARCHIVE_BASE_REF` 设为与目标分支的共同基点，PR CI 使用 base SHA

## Android 与远端检查

贡献者可以自行构建 Demo 并在设备上验证，无需维护者密钥。在仓库根目录可复现 [PR 工作流](../../.github/workflows/pr-checks.yml)的主要检查

~~~sh
node .github/scripts/central-release-version.cjs --self-check
./gradlew :demo:lintRelease :demo:assembleRelease :dumpPublishedAbi -Pcoui.composeCompilerReports=true
./gradlew :coui:lintDebug :coui-material3:lintDebug :coui-icons:lintDebug :demo:assembleDebug
node .github/scripts/verify-maven-artifacts.cjs
git diff --no-index -- api build/reports/published-abi
~~~

仅更新 ABI 基线时，运行 `./gradlew :dumpPublishedAbi`，检查差异后从 `build/reports/published-abi` 复制有意更新的 `.api` 文件到根目录 `api/`。Compose 编译报告位于各模块的 `build/reports/compose-compiler/`。

本地 Maven 产物仅用于检查，未上传。PR 自动检查不含单测或设备测试，详见 [CI 与 PR 检查](ci.md)。固定签名与[发布](publishing.md)由维护者负责，带凭据的 Gradle 任务使用 `--no-configuration-cache`

自动化行为测试的选择与建设顺序见[测试建议](testing-plan.md)。

## 开发诊断

[CouiRenderDiagnostics](../../coui/src/main/java/com/itos/coui/diagnostic/CouiRenderDiagnostics.kt) 与 renderDiagnosticProbe 在主线程按需启停。诊断结果用于定位录制、缓存或绘制成本，不成为业务状态，不默认启用截图或逐帧日志。

提交前清理本任务产生的临时检查器、日志和实验入口，保留复现所需的证据及当前有效结果。实际执行的命令、输入、原库对照和待验收项写入 PR。

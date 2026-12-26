# COUI-Kit 协作指南

先读任务涉及的源码、资源和构建配置，核对实际调用方与生效条件。按任务查阅[开发文档](docs/development/README.md)，贡献规则与 AI 模型要求见[贡献指南](CONTRIBUTING.md)

## 从哪里开始

- 组件与效果从 [coui](coui/src/main/java/com/itos/coui/) 的同类实现和 [Demo](demo/src/main/java/com/itos/coui/demo/) 的实际调用查起。新增能力先核对[基础效果复用](docs/development/workflow.md#基础效果复用)
- 改视觉、动画或输入时，按[复刻指南](docs/development/replication-guide.md)追到实际消费者，查相关 Note。主实现者亲自复核原厂关键入口和当前实现，按[开发流程](docs/development/workflow.md)做双向对照
- 改模块或公开接口时核对[架构](docs/development/architecture.md)、[API 设计](docs/development/api-design.md)和受影响的调用方。实现习惯看[代码规范](docs/development/coding-style.md)，改 Demo 时看 [Demo 契约](docs/development/architecture.md#demo-契约)
- 改打包、签名或检查时，对照实际工作流和构建脚本，按需查 [CI](docs/development/ci.md) 与[发布指南](docs/development/publishing.md)

## 新增原厂组件

1. 按[原厂对齐流程](docs/development/workflow.md)固定目标版本、页面、操作和初始状态。先追清调用方、主题覆盖、实际分支和最终绘制或输入处理，再动手实现。缺少关键证据时明确指出缺口，不能凭截图猜参数或用近似控件代替
2. 先查[效果目录](docs/effects/README.md)，满足要求的实现必须复用。逐项对照尺寸与单位、绘制顺序、动画时序、输入中断、状态恢复和无障碍语义。主实现者必须从原厂到移植、再从移植到原厂复核
3. 新增独立公开组件时同步检查 Demo 目录、页面路由、可操作示例、中英文资源、[组件索引](docs/components/README.md)与使用页。检查受影响的旧调用方，执行静态检查
4. 交付时分开报告源码依据、已知差异、构建结果和逐项设备验收结果。未验证的部分明确标出，不得把打包成功当作显示正常或原厂一致的证据

## 启动模拟器

- 获准启动时按[模拟器启动与验收](docs/development/validation.md#模拟器启动与验收)优先复用本机 `Pixel_10`，核对实际序列号、系统版本与 Demo 的 Skia Vulkan 管线。不得默认选中连接的真机
- 启动模拟器不自动授权构建、签名或安装。获准更新时只在目标模拟器保留数据覆盖安装，核对工作区版本与实际安装版本。禁止自行卸载、清数据或强制降级
- 获准验收时逐个打开新增组件并检查实际画面。遇到黑块、缺绘或闪退，先排查版本和渲染环境，不得为模拟器裁减组件效果

## 易错边界

- 同名类、setter、默认资源或截图都不能证明页面走了哪个分支。涉及 JNI 或系统扩展时继续追到 native 消费者。参数一致、动画终点相同或编译通过均不能证明 1:1
- 保留已认可的[项目特化](docs/guide/customizations.md)。公开 API 无法表达原厂路径时说明缺口和影响，不擅自替换算法、削减交互或引入厂商私有依赖
- 复用绘制算法时，每个节点仍须独立持有可变 renderer。检查背景源所在窗口、采样坐标、合成顺序与资源释放
- 输入问题要查父容器接管和未达阈值就抬手的路径。绘制裁剪不限制命中，不能靠禁用 Demo 整页滚动掩盖组件冲突
- 核心不读取宿主偏好或 MaterialTheme。Demo 只使用公开 API，不为示例暴露内部状态或将宿主业务搬进库

## 文档维护

- 按[文档维护规范](docs/development/documentation.md)同步公开契约。长期规则在所属文档原地修订，本文件仅记录代理操作限制、源码入口和易错边界
- 是否写 Note 以[决定记录](docs/development/workflow.md#决定记录)为准。需要时使用仓库内的 [write-notes-like-deepseek](.agents/skills/write-notes-like-deepseek/SKILL.md) 维护格式与生命周期，Skill 不额外触发记录或重复审批
- 文档与实现不符时核实设计意图，不凭历史笔记回退代码，也不把当前行为直接认定为规范

## 代理执行权限

- 输出、文档和提交说明用简体中文，UTF-8 无 BOM。修改前重读有变化的文件，保留已有修改
- 未经用户明确授权，不执行 Git 初始化、创建分支、commit、push、rebase、reset 或 merge。获准创建分支时默认用 `codex/` 前缀，贡献流程不授予 Git 操作权限
- 默认不新增测试，按风险执行[静态检查](docs/development/validation.md)。未经明确授权，不在本地运行 Android 构建、Gradle Sync、Preview、安装、签名或设备操作，不切换外部宿主依赖
- 已配置的 CI 可按既有触发条件运行。未经明确授权，不创建或推送发行 Tag，不新增远端上传任务或执行发布。凭据仅传给必要步骤，不写入仓库、日志或附件

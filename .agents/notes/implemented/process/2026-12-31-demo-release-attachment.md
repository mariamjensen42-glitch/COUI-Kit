# Agent Note: Demo 签名 APK 自动上传 Release

Status: implemented

## Problem

固定签名构建已有可信的 APK，但 Actions 附件与 Release 附件是两个入口。发布者中转同一个文件时需额外下载、核验和上传，网络故障也会延迟 APK 上架。

## Decision

公开 Release 后由现有工作流构建该 Tag 的 Demo，正式版和预览版使用同一入口。只有 APK 验签成功、版本与 Tag 一致的产物才进入上传 job。构建和签名继续使用只读权限，上传 job 只获取本次构建产物，在核对 SHA-256 和远端 Tag 提交后写入对应 Release。

## Alternatives considered

- 在 Gradle 构建 job 内直接上传可以免去一次附件传递，但需要让执行仓库构建脚本的 job 持有 Release 写权限。
- 推送 Tag 时立即上传可以提前构建 APK，但当时 Release 可能仍在起草，也可能尚未创建。

## Consequences

发布者可以直接从发行页提供固定签名 APK，R8 mapping 与配套 APK 仍可在原 Actions 构建获取。Release 先公开，APK 在签名构建通过后进入发行页。已有同名同内容附件可安全重跑，有内容冲突时需要维护者判断；自动任务会保留已有附件。

## Existing-note audit

- [Demo 固定签名与按需 CI](2026-10-25-demo-signing-ci.md) 的触发与全工作流只读决定扩展到 Release 上传，保留分支打包和签名边界。
- [Central Tag 发布](2026-11-01-central-tag-publishing.md) 维护库发行，本篇复用 Tag 版本规则，Demo APK 由各自的工作流发布。

# FCL iOS (AOT 零 DEX + 上游 Patch 仓)

本仓库采用 **“上游源码只读 + 本地 Git Patch + AOT 原生编译 + 薄 iOS 原生壳”** 架构，以最小冲突同步 `FCL-Team/FoldCraftLauncher` 上游核心逻辑（`com.tungsten.fclcore`），并通过 GitHub Actions (`macos-15-intel`) 自动构建未签名 `.ipa`（供 SideStore / AltStore / TrollStore 签名安装）。

## 核心架构

1. **上游同步与补丁层（`upstream.lock`、`scripts/sync_upstream.sh`、`patches/`）**
   - 自动拉取 `FCL-Team/FoldCraftLauncher`，应用 `patches/*.patch`。
   - 自动兼容新版合并后的 `FCL/src/main/java/com/tungsten/fclcore` 与旧版 `FCLCore/` 目录结构。
   - 不解析 DEX，不改动上游仓库历史；后续上游更新只需运行 `./scripts/sync_upstream.sh`。
2. **AOT 原生编译层（`fclcore-aot/`）**
   - 基于 **MobiVM (RoboVM)** 将提取出的 `com.tungsten.fclcore` 及其精简 iOS Shim 直接 AOT 编译为 iOS ARM64 Mach-O 原生代码（零 DEX 运行时）。
3. **薄 iOS 原生宿主层（`ios-host/`）**
   - **权限**：`FCLiOS.entitlements` 已配置 `increased-memory-limit` 与 `extended-virtual-addressing`。
   - **JIT**：`StikDebugJIT.c` 检测 `CS_DEBUGGED` 状态与可用内存，配合 StikDebug 提前获取 JIT。
   - **图形**：`GraphicsBridge.mm` 挂载 `CAMetalLayer`，动态加载并切换 **ANGLE（GLES → Metal）** 与 **MoltenVK（Vulkan → Metal）**。
   - **游戏运行**：`InProcessJVM.m` 通过 `dlopen` 在同进程独立 pthread（8MB 栈）中拉起 iOS arm64 OpenJDK（`libjli.dylib`），规避 iOS 禁止 `fork/exec` 的限制。

## 快速开始

1. 将本压缩包解压并推送到你自己的 GitHub 仓库。
2. 在 GitHub Actions 中运行 **Build FCL iOS Unsigned IPA (AOT Zero-DEX)**：
   - 首次测试可将 `skip_aot_build` 设为 `true`，先验证 `FCLiOS-unsigned.ipa` 打包与真机 StikDebug JIT / 内存权限自检。
   - 接着在 `scripts/exclude_android_files.txt` 与 `fclcore-aot/src/main/java/` 中按编译报错逐步补齐 `fclcore` 依赖的极少量 `android.*` 垫片类，并在 `.github/workflows/build-ios-ipa.yml` 中接入预编译的 `ANGLE`、`libMoltenVK.dylib` 与 iOS arm64 `OpenJDK` 运行时即可进入游戏启动联调。

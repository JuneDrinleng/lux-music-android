# Lux Music 原生 Android 开发计划

## 目标与首版范围

以 Lux Music Mobile 的实际功能为对照，用 Kotlin 和 Jetpack Compose 重建 Android 应用。每个阶段从 `archive` 的功能对照表出发，对照上游源码入口核验用户操作。 [Lux Music Mobile](https://github.com/JuneDrinleng/lux-music-mobile)

**首版交付在线和本地播放闭环。** 用户能搜索歌曲、导入自定义音源、播放设备歌曲、管理收藏和歌单、维护队列，在锁屏和后台继续听歌，并在播放器中查看歌词。LX v4 歌单同步在首版之后交付。

## 开发里程碑

App 内自动更新是工程骨架之后的第一个可用功能，先于本地播放交付。

| 阶段 | 交付内容 | 完成标准 |
| --- | --- | --- |
| 0. 工程与视觉样板 | 建立单一 `app` 模块、Compose 导航和本地检查入口。底栏和迷你播放器直接接入 Backdrop | Debug APK 可安装。浅色、深色、手势导航及大字体下可操作。通过 AAR 兼容检查后锁定 Backdrop 版本。 [Backdrop 底栏教程](https://kyant.gitbook.io/backdrop/tutorials/glass-bottom-bar) |
| 1. App 内自动更新 | 自动检查正式版或开发版渠道，有新版时提示。用户确认后下载 APK，校验版本和签名，交给 Android 系统安装器 | 用同渠道的两个签名版本验证前向更新。无新版时保持当前版本，拒绝不匹配的签名或版本 |
| 2. 本地播放闭环 | MediaStore 设备曲库、Room 收藏与歌单、Media3 后台播放、队列增删排序、顺序／随机／循环播放、迷你和全屏播放器 | 本地歌曲可入队、切歌、拖动进度和在锁屏控制。同一首歌可重复入队，进程结束后可恢复上次队列和位置。 [Media3 后台播放](https://developer.android.com/media/media3/session/background-playback) |
| 3. 在线播放与首版试用 | 接通一个上游目录来源的搜索，支持显式导入自定义音源、解析播放地址、行歌词和基础设置 | 用真实来源验证搜索、解析、播放和收藏，用固定脚本和音频做回归。未配置音源、脚本失败或地址失效时，界面给出可操作的反馈，本地曲库仍可用 |
| 4. LX v4 同步 | 本机资料与独立 LX 资料、连接码认证、歌单双向同步、首次合并或选择覆盖方向、断线恢复 | 与原版 LX 服务验证双向增删改与排序。首次同步可取消，断线重连后数据收敛，资料切换时旧请求不能写入新资料 |
| 5. 补齐 Mobile 功能 | 依次交付更多目录来源与发现页、导入导出与下载、逐字与悬浮歌词、评论与听歌统计、推荐与电台、音效与白噪音，最后接入 Lux 账号、跨设备历史和一起听 | 按实际用户操作和设备能力逐项验收。旧 React Native 私有数据不自动迁移。用户主动导出的文件随导入功能支持 |

## 实现约定

- **状态归属。** Compose 页面订阅只读状态并发送用户操作。Media3 播放服务拥有实时播放队列和时钟，Room 保存歌单、收藏与恢复快照。歌词跟随播放时钟。搜索来源提供歌曲元数据，自定义音源在即将播放时解析地址。
- **原生边界。** 先在单一应用模块内按功能分包。音源脚本使用独立进程和受限宿主。用户输入、外部 API、文件及跨进程消息在入口校验。遵守 `AGENTS.md` 的三处重复门槛和最小修改规则。归档中的协议样例和测试证据可复用，业务代码按新需求逐项实现。
- **视觉与工具链。** 浮动导航、迷你播放器和面板使用 Backdrop，歌曲列表使用普通 Compose 布局。应用 ID 为 `cn.lux.music.android`，`minSdk`、`compileSdk` 和 `targetSdk` 均为 36（Android 16）。若发布的 Backdrop 构件要求更高的编译 SDK，在骨架计划中单列该变更。

## 验证与交付

- 每项功能合入前运行编译、Android Lint、格式、复杂度和相关测试。Post-edit Hook 调用同一检查入口。独立审阅仅检查本次差异中的多余判空、不可达防御和过度抽象，删减后复跑受影响的检查。
- 首版在自用的 Android 16（API 36）手机上验收，覆盖锁屏与通知控制、耳机断开、播放恢复、大字体和深色模式。引入 QuickJS 后检查最终 APK 的 16 KB 页兼容性。
- 在同一台实体设备上用固定数据测量冷启动、长列表滚动和播放器转场。对照 Mobile 的可比场景，记录 Backdrop 开启前后的帧耗时。 [Android Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)

## 分支接续

先核对 GitHub 上旧 `dev` 的提交、现有 `archive`、开放的 PR 和分支保护。获准执行远端变更后，将旧 `dev` 重命名为 `archive-dev`，再从新 `main` 建立 `dev`。此后，每个完成并通过检查的功能从 `dev` 通过 PR 合入正式分支 `main`。 [GitHub 分支改名规则](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-branches-in-your-repository/renaming-a-branch)

实施前按 `AGENTS.md` 提交该批次的文件清单、预计增删行数和验证命令。分支接续后，先搭建原生工程骨架，再单独交付 App 内自动更新。

# Lux Music 工程规范

## 适用范围

- 本文约定原生 Android 应用的架构、界面和交付标准。功能与里程碑见 [开发计划](../plan.md)，协作流程见 [AGENTS.md](../AGENTS.md)。
- Android 的系统交互、无障碍和生命周期遵循 Android 官方指南。液态玻璃的层级和可读性参考 Apple Human Interface Guidelines，由 Kyant Backdrop 在 Compose 中实现。

## 架构与代码

- 从单一 `app` 模块开始，按功能分包。页面使用 Compose，复杂页面的 ViewModel 暴露只读状态并接收操作。UI 按生命周期收集状态。
- 为每类数据指定唯一写入方。Media3 持有实时播放、队列和进度，Room 持有歌单、收藏等持久业务数据及播放恢复快照。
- 数据库、网络与文件访问由具备明确职责的实现负责。采用有业务职责的数据层，纯转发辅助函数、包装层或抽象遵守三处重复规则。
- 信任内部类型契约及框架保证。在网络、用户输入、文件导入和跨进程入口校验，处理受支持的失败路径。
- 改动范围限于本次需求。遇到规范与工作代码冲突，沿用现有实现并报告冲突位置和影响，重写前单独取得确认。

参考 [Android 架构建议](https://developer.android.com/topic/architecture/recommendations) 和 [Android Kotlin 风格指南](https://developer.android.com/kotlin/style-guide)。

## 视觉与无障碍

- 在导航栏、迷你播放器和浮层应用 Backdrop。歌曲列表保持常规内容层，确保正文、封面和控件各有清晰层级。
- 在明暗主题和高对比内容滚动经过时检查玻璃控件上的文字与图标。通过表面着色保持可读性。
- 交互区域至少为 48 × 48 dp。为图标按钮提供可理解的无障碍名称，选中和禁用状态通过 Compose 语义传达。
- 验收覆盖 TalkBack、大字体、系统返回手势和系统栏安全区。布局应保留主要操作的可达性。

参考 [Apple 材质指南](https://developer.apple.com/design/human-interface-guidelines/materials) 和 [Compose 无障碍默认行为](https://developer.android.com/develop/ui/compose/accessibility/api-defaults)。

## 检查与交付

- 本地、CI 和 Post-edit Hook 共用项目的 Gradle 检查入口。编译器负责类型检查，格式检查和静态分析负责代码风格与复杂度，Android Lint 检查平台用法。
- 修改前按 `AGENTS.md` 提交文件清单与验证计划。检查通过后，独立审阅本次 diff 的冗余判空、不可达防御与过度抽象，删减后复跑受影响的检查。
- 在 `dev` 提交并推送已验证的改动。功能通过检查后经 PR 合入 `main`，交付记录列出实际运行的检查和仍待验证的行为。
- 每个完成的功能由 `dev` 的发布工作流在 GitHub Releases 发布一个签名开发预发行版。

参考 [Google 代码审查标准](https://google.github.io/eng-practices/review/reviewer/standard.html) 和 [Codex Hooks](https://developers.openai.com/codex/hooks)。

## 性能与更新验收

- 在同一台实体设备上，以固定数据测量冷启动、长列表滚动和播放器转场。记录构建类型、测试条件和结果，玻璃效果的性能改动使用相同场景做前后比较。
- 播放与系统交互变更要在设备或模拟器上验证对应操作。将构建、静态检查和实际运行的结果分别记录。
- 首个功能是 App 内自动更新。自动检查对应渠道，有新版时提示，用户确认下载后交给 Android 系统安装器。
- 更新验收使用两个包名和签名一致、版本号递增的 APK 验证前向升级，并验证不匹配的签名和旧版本会被拒绝。
- 首次交付自动更新时，把首个包含更新功能的开发版作为基线，以相邻的下一个开发版作为应用内升级目标。

参考 [Android 应用质量指南](https://developer.android.com/docs/quality-guidelines/core-app-quality) 和 [Android Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)。

# Board2Code: 白板 OCR

直接从分屏字段剪贴板，将手绘白板流程图、ERD 实体关系图和网格表格转换为经过验证的 **Mermaid.js**、**Markdown**、**RFC-4180 CSV** 和 **PlantUML**。

## 核心功能

- **四点透视单应性矫正器**：带有磁性角定位圆点和自适应去反光像素矫正的交互式 Compose 画布。
- **离线优先 OCR 与表格聚类**：端侧 ML Kit 文本块聚类、网格线交点检测以及零强制登录墙的确定性语法校验。
- **分屏代码与可视化编辑器**：实时语法高亮的 `JetBrains Mono` 编辑器，搭配内联节点/连线及表格单元格快捷编辑器。
- **Pro AI 与工作区同步**：Gemini 2.5 Flash 多模态拓扑解析器、可选的租户隔离 Google 账号登录 + Cloud Firestore 同步、批量 ZIP 导出以及渲染后的架构评审 PDF 报告。
- **Android 原生集成**：应用快捷方式（`扫描白板`、`扫描表格`）、快捷设置磁贴、接收图片分享目标及 Jetpack Glance 桌面小组件。

## 构建与验证

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## 隐私与支持

由 **Northfield Software LTD** 发布 (`maanindersinghsidhu@gmail.com`)。请参阅 [PRIVACY_POLICY.md](PRIVACY_POLICY.md)。

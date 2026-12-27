# Board2Code: Whiteboard OCR

Turn hand-drawn whiteboard flowcharts, ERDs, and grid tables into validated **Mermaid.js**, **Markdown**, **RFC-4180 CSV**, and **PlantUML** directly from a Split-Pane Field Clipboard.

## Key Capabilities

- **4-Point Perspective Homography Dewarper**: Interactive Compose Canvas with magnetic corner reticles and adaptive glare-removal pixel rectification.
- **Offline-First OCR & Table Clustering**: On-device ML Kit text-block clustering, grid-line intersection detector, and deterministic syntax validation with zero mandatory sign-up wall.
- **Split-Pane Code & Visual Editor**: Live syntax-highlighted `JetBrains Mono` editor alongside an inline Node/Edge and Table Cell quick-editor.
- **Pro AI & Workspace Sync**: Gemini 2.5 Flash multimodal topology parser, optional tenant-scoped Google Sign-In + Cloud Firestore sync, batch ZIP export, and rendered Architecture Review PDF reports.
- **Native Android Integration**: App Shortcuts (`Scan Board`, `Scan Table`), Quick Settings Tile, incoming image Share target, and Jetpack Glance Home Screen Widget.

## Build & Verify

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Privacy & Support

Published by **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`). See [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

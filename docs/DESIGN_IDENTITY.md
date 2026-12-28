# Board2Code — Design Identity (`Developer Drafting Blueprint`)

## 1. Visual Archetype
**Developer Drafting Blueprint** — crisp architectural grid geometry, high-precision technical hairlines (`1dp` blueprint dividers), zero soft-blob decorative clutter, and a split-screen engineering clipboard where raw whiteboard photography meets live, syntax-highlighted Mermaid.js, Markdown, and RFC-4180 CSV code.

## 2. Navigation Paradigm: Split-Pane Field Clipboard
- **Compact Blueprint Header** (`statusBarsPadding()`): Board switcher pill (opens Room-backed Boards History sheet), Capture Mode selector (`Flowchart` / `Table` / `Auto`), Pro/Cloud Sync badge, and Settings trigger.
- **Adaptive Split-Pane Workspace**:
  - **Portrait Phones (`< 600dp` width)**: Vertical split-pane with a draggable/stepped splitter (`35%` / `50%` / `65%`) between the **4-Point Perspective Dewarper Canvas** (top) and the **Live Syntax-Highlighted Code & Node/Cell Inspector** (bottom).
  - **Tablets / Landscape (`>= 600dp` width)**: Side-by-side horizontal split-pane with the Dewarper Canvas on the left and the Live Inspector + Export Dock on the right.
- **Zero Login Wall & Instant Value**: Cold launch opens directly into the Split-Pane Field Clipboard preloaded with an interactive Sample Whiteboard so users can drag the 4 homography reticles, inspect dewarped/de-glared output, edit nodes or table cells, and copy/export `.md` or `.csv` in under 5 seconds without signing in.

## 3. Verified Light & Dark Color Palette (`>= 4.5:1` WCAG AA Contrast)
Material You Dynamic Color is supported as an **optional toggle** in Settings (default **OFF** so the signature Blueprint palette defines first-impression identity).

### Light Mode (`Blueprint Daylight`)
- `background`: `#F8FAFC` (Slate Drafting Paper)
- `surface`: `#FFFFFF` (Crisp Card / Code Pane)
- `surfaceVariant`: `#EFF4FB` (Blueprint Grid Tint)
- `onBackground` / `onSurface`: `#0F172A` (Deep Ink — contrast `17.4:1` on `#F8FAFC`)
- `onSurfaceVariant`: `#334155` (Drafting Slate — contrast `9.8:1` on `#F8FAFC`)
- `primary`: `#2563EB` (Blueprint Cobalt; `onPrimary`: `#FFFFFF` — contrast `5.17:1`)
- `primaryContainer`: `#DBEAFE` (`onPrimaryContainer`: `#1E3A8A` — contrast `8.9:1`)
- `secondary`: `#059669` / `#10B981` (Valid Syntax Emerald; `onSecondary`: `#FFFFFF` on `#047857` `5.4:1` for text badges; `#10B981` for dark-on-emerald or canvas accents with `#064E3B` text `6.8:1`)
- `tertiary`: `#D97706` (Amber Decision Diamond / Warning; `onTertiary`: `#FFFFFF`)
- `error`: `#DC2626` (Syntax Error Crimson; `onError`: `#FFFFFF` — contrast `4.83:1`)
- `outline`: `#CBD5E1` (1dp Blueprint Hairline)

### Dark Mode (`Blueprint Midnight`)
- `background`: `#0F172A` (Midnight Drafting Slate)
- `surface`: `#1E293B` (Elevated Workbench)
- `surfaceVariant`: `#162032` (Code Editor Well)
- `onBackground` / `onSurface`: `#F8FAFC` (Crisp Chalk — contrast `17.4:1` on `#0F172A`)
- `onSurfaceVariant`: `#CBD5E1` (Muted Chalk — contrast `11.5:1` on `#0F172A`)
- `primary`: `#60A5FA` (Luminous Blueprint Blue; `onPrimary`: `#0B192E` — contrast `7.2:1`)
- `primaryContainer`: `#1E3A8A` (`onPrimaryContainer`: `#DBEAFE` — contrast `8.9:1`)
- `secondary`: `#34D399` (Terminal Emerald; `onSecondary`: `#052E16` — contrast `9.8:1`)
- `tertiary`: `#FBBF24` (Warm Amber; `onTertiary`: `#291B02` — contrast `11.2:1`)
- `error`: `#F87171` (Syntax Error Coral; `onError`: `#450A0A` — contrast `6.4:1`)
- `outline`: `#334155` (Subtle Grid Hairline)

## 4. Typography Pairing & Tabular Numerals
- **Display & UI Headers**: `Space Grotesk` (`Regular`, `SemiBold`, `Bold`) — geometric technical character for pane headers, mode pills, and hero titles.
- **Body & Controls**: `Inter` (`Regular`, `Medium`, `SemiBold`) — ultra-legible at small sizes and up to `150%` `fontScale`.
- **Code Editor & Numeric Readouts**: `JetBrains Mono` (`Regular`, `SemiBold`, `Bold`) with `fontFeatureSettings = "tnum"` on all corner `(x, y)` coordinates, homography distortion metrics, node/edge counts, table row/col dimensions, and pricing badges.
- **150% Font Scale Resilience**: All toolbar pills, split-pane tabs, and action buttons allow multi-line wrapping or horizontal scrolling where needed; zero fixed `dp` heights on text containers.

## 5. Signature Custom Compose `Canvas` & Tactile Haptics
1. **Perspective 4-Point Whiteboard Dewarper Canvas**:
   - Interactive quad overlay with 4 corner reticles (`TL`, `TR`, `BR`, `BL`), live diagonal grid lines interpolated across the homography plane, corner magnifier badge with `tnum` coordinates, and `HapticFeedbackType.TextHandleMove` when crossing snap increments + `HapticFeedbackType.LongPress` on lock-in.
   - Toggleable **Glare-Removal & Dewarp Preview** showing the rectified high-contrast whiteboard output rendered via our pure-Kotlin perspective homography + adaptive illumination normalizer.
2. **Dual-Pane Live Syntax-Highlighted Inspector**:
   - Real-time `AnnotatedString` syntax highlighting for Mermaid.js (`flowchart TD`, diamond `{...}`, edges `-->|label|`), PlantUML (`@startuml`), Markdown tables (`| col |`), and RFC-4180 CSV with line-number gutter (`tnum`) and live structural validity indicator.

## 6. Native Android Superpowers
1. **App Shortcuts (`res/xml/shortcuts.xml`)**: Static shortcuts for **Scan Board** (`action = com.northfield.board2code.ACTION_SCAN_BOARD`) and **Scan Table** (`action = com.northfield.board2code.ACTION_SCAN_TABLE`) launching directly into the respective capture/parse mode.
2. **Quick Settings Tile (`BoardScanTileService`)**: Instant one-tap launcher from the Android Quick Settings shade into Board2Code's whiteboard capture mode.
3. **Share-Intent Receiver & Exporter**: Accepts incoming shared whiteboard photos (`ACTION_SEND` `image/*`) directly into the 4-Point Dewarper, and exports validated `.md`, `.csv`, `.mmd`, `.zip`, and Architecture Review `.pdf` files via `FileProvider` + `ACTION_SEND`.
4. **Jetpack Glance Home Screen Widget (`Board2CodeWidget`)**: Theme-aware Blueprint summary widget displaying the latest captured board title, node/table stats (`tnum`), and quick `Scan Board` / `Scan Table` deep links.

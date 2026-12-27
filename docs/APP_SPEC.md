# Board2Code (`board-2-code`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #49 of 150 (Wave 2 · Position #19/30)
- **Package ID:** `com.northfield.board2code`
- **Google Play Title (`<= 30` chars):** `Board2Code: Whiteboard OCR`
- **Cluster & Pillar:** `B5` — CameraX Optical Rulers, Spatial Layout, Diagram OCR & Assistive Vision (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `board-2-code-3yq5p`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `board-2-code`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#board-2-code`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Turn hand-drawn whiteboard flowcharts, ERDs, and tables into clean Mermaid, CSV, and Markdown.
- **Competitor Gap Verified:** Whiteboard OCR apps on Play Store lock basic SVG/PDF/text exports behind steep trial traps, mis-snap rough hand-drawn arrows into broken shapes, and fail to output developer-native Mermaid.js or Markdown tables.
- **Primary ASO Keyword:** `whiteboard to mermaid ocr`
- **Secondary ASO Keywords:** `flowchart scanner markdown`, `handwritten table to csv`, `diagram ocr studio`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Split-Pane Field Clipboard**
- **Design Archetype:** Developer Drafting Blueprint
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F8FAFC` · Dark Surface: `#0F172A`
  - Primary Accent: `#2563EB` · Secondary Accent: `#10B981`
- **Typography Pairing:** Space Grotesk (UI headers) + Inter (body) + JetBrains Mono (Mermaid/Markdown/CSV code editor) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Perspective 4-Point Whiteboard Dewarper and Dual-Pane Live Syntax-Highlighted Mermaid/CSV Inspector
- **Native Android Superpower:** App Shortcuts ('Scan Board', 'Scan Table'), Quick Settings Tile, and Share-Intent .md/.csv Export
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
On-device perspective homography dewarp and glare-removal pipeline paired with local ML Kit text-block clustering, grid-line intersection table detector, and deterministic Mermaid/Markdown/CSV syntax validator.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline perspective glare-corrected whiteboard and notebook capture with zero ads and zero login wall
- On-device OCR grid-table parser outputting clean Markdown tables and RFC-4180 CSV
- Interactive node/edge quick-editor for hand-drawn flowcharts with Mermaid syntax copy and share
- Single-board local history with instant .md and .csv share sheet export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`board2code_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`board2code_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`board2code_pro_lifetime`): `$69.99`
- **Pro Features:**
- Gemini 2.5 Flash multimodal topology parser converting messy arrows, swimlanes, ERDs, and sequence diagrams into valid Mermaid.js and PlantUML JSON
- Cross-device developer workspace sync via Firebase Auth and Cloud Firestore
- Batch multi-board session ZIP and branded architecture-review PDF export with rendered SVG diagrams
- Custom Mermaid theme presets, GitHub-flavored Markdown templates, and unlimited searchable diagram archive
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Gemini 2.5 Flash diagram topology and messy-handwriting recognizer extracting nodes, diamond decision branches, edge labels, and table cells into validated Mermaid.js, PlantUML, and CSV structured JSON.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/diagram_captures`, `users/{uid}/mermaid_templates`, `users/{uid}/export_batches`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-dewarp-table-to-csv.yaml`
- `.maestro/02-flowchart-mermaid-edit.yaml`
- `.maestro/03-pro-batch-markdown-export.yaml`

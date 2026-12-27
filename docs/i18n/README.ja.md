# Board2Code: ホワイトボードOCR

手書きのホワイトボードフローチャート、ER図、テーブルグリッドを、スプリットペインのフィールドクリップボードから直接、検証済みの **Mermaid.js**、**Markdown**、**RFC-4180 CSV**、**PlantUML** に変換します。

## 主な機能

- **4点パースペクティブ射影歪み補正**：磁気コーナーレティクルと適応型映り込み除去ピクセル補正を備えたインタラクティブなComposeキャンバス。
- **オフラインファーストOCR & テーブルクラスタリング**：オンデバイスML Kitテキストブロッククラスタリング、グリッド線交差検出、および強制ログインなしの決定論的構文検証。
- **スプリットペインコード & ビジュアルエディター**：ライブシンタックスハイライト対応の `JetBrains Mono` エディターと、インラインのノード/エッジおよびテーブルセルクイックエディター。
- **Pro AI & ワークスペース同期**：Gemini 2.5 Flashマルチモーダル・トポロジパーサー、オプショナルなテナントスコープGoogleサインイン＋Cloud Firestore同期、一括ZIPエクスポート、レンダリング済みアーキテクチャレビューPDFレポート。
- **ネイティブAndroid統合**：アプリショートカット（`ボードスキャン`、`テーブルスキャン`）、クイック設定タイル、画像共有ターゲット、Jetpack Glanceホーム画面ウィジェット。

## ビルド & 検証

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## プライバシー & サポート

発行元：**Northfield Software LTD** (`maanindersinghsidhu@gmail.com`)。[PRIVACY_POLICY.md](PRIVACY_POLICY.md) を参照してください。

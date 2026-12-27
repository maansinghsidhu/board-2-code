# Board2Code: Whiteboard-OCR

Verwandeln Sie handgezeichnete Whiteboard-Flussdiagramme, ERDs und Tabellengitter direkt aus einer geteilten Zwischenablage in validiertes **Mermaid.js**, **Markdown**, **RFC-4180-CSV** und **PlantUML**.

## Hauptfunktionen

- **4-Punkt-Perspektiven-Entzerrer**: Interaktive Compose-Leinwand mit magnetischen Eckpunkten und adaptiver Entblendung.
- **Offline-First OCR & Tabellen-Cluster**: On-Device ML-Kit Texterkennung, Gitternetz-Erkennung und deterministische Syntaxvalidierung ohne Anmeldezwang.
- **Geteilter Code- & Visueller Editor**: Live syntaxhervorgehobener `JetBrains Mono`-Editor neben einem schnellen Knoten-/Kanten- und Tabellenzellen-Editor.
- **Pro KI & Arbeitsbereich-Sync**: Gemini 2.5 Flash multimodaler Topologie-Parser, optionale Google-Anmeldung + Cloud-Firestore-Sync, ZIP-Export und gerenderte Architektur-PDF-Berichte.
- **Native Android-Integration**: App-Verknüpfungen (`Whiteboard scannen`, `Tabelle scannen`), Schnellzugriffskachel, Bild-Teilen-Ziel und Jetpack Glance Startbildschirm-Widget.

## Erstellen & Überprüfen

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Datenschutz & Support

Herausgegeben von **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`). Siehe [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

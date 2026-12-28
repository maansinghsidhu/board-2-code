# Board2Code: OCR Lavagna

Trasforma diagrammi di flusso, ERD e tabelle a griglia disegnati a mano su lavagna in **Mermaid.js**, **Markdown**, **CSV RFC-4180** e **PlantUML** convalidati direttamente da un pannello appunti diviso.

## Funzionalità principali

- **Raddrizzatore di prospettiva a 4 punti**: Canvas Compose interattivo con mirini magnetici e correzione pixel dei riflessi adattiva.
- **OCR offline e clustering tabelle**: Raggruppamento blocchi di testo ML Kit on-device, rilevatore di intersezioni a griglia e convalida sintattica deterministica senza obbligo di registrazione.
- **Editor visivo e codice a doppio riquadro**: Editor `JetBrains Mono` con evidenziazione della sintassi in tempo reale insieme a un quick-editor per nodi/bordi e celle di tabella.
- **IA Pro e sincronizzazione area di lavoro**: Parser topologico multimodale Gemini 2.5 Flash, Google Sign-In opzionale + sync Cloud Firestore, esportazione ZIP batch e report PDF di revisione dell'architettura renderizzati.
- **Integrazione Android nativa**: Scorciatoie app (`Scansiona lavagna`, `Scansiona tabella`), riquadro Impostazioni rapide, destinazione di condivisione immagine in entrata e widget schermata iniziale Jetpack Glance.

## Compilazione e verifica

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Privacy e supporto

Pubblicato da **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`). Vedi [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

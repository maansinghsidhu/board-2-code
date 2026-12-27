# Board2Code : Tableaux OCR

Transformez des organigrammes, ERD et tableaux dessinés sur des tableaux blancs en **Mermaid.js**, **Markdown**, **CSV RFC-4180** et **PlantUML** directement depuis un presse-papiers à double volet.

## Fonctionnalités Clés

- **Redresseur de Perspective Homographique à 4 Points** : Canvas Compose interactif avec repères magnétiques et correction adaptative des reflets.
- **OCR Hors-Ligne & Regroupement de Tableaux** : Regroupement de blocs de texte ML Kit sur l'appareil et validation syntaxique déterministe sans inscription obligatoire.
- **Éditeur de Code et Visuel en Double Volet** : Éditeur en direct avec coloration syntaxique `JetBrains Mono` et éditeur rapide intégré de nœuds et de cellules.
- **IA Pro & Synchronisation de l'Espace de Travail** : Analyseur de topologie multimodal Gemini 2.5 Flash, connexion Google optionnelle + synchronisation Cloud Firestore, export ZIP par lot et rapports PDF d'architecture.
- **Intégration Android Native** : Raccourcis d'application (`Scanner tableau`, `Scanner tableau`), tuile de paramètres rapides, cible de partage d'images et widget d'écran d'accueil Jetpack Glance.

## Compiler & Vérifier

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Confidentialité & Support

Publié par **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`). Voir [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md).

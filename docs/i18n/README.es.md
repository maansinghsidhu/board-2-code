# Board2Code: Pizarras OCR

Convierte diagramas de flujo, ERD y tablas de cuadrícula dibujados a mano en pizarras en **Mermaid.js**, **Markdown**, **CSV RFC-4180** y **PlantUML** directamente desde un portapapeles de campo de doble panel.

## Funciones Principales

- **Enderezador de Perspectiva Homográfica de 4 Puntos**: Canvas Compose interactivo con retículas magnéticas en las esquinas y rectificación de píxeles con eliminación adaptativa de reflejos.
- **OCR Offline y Agrupamiento de Tablas**: Agrupamiento de bloques de texto ML Kit en el dispositivo, detector de intersección de líneas de cuadrícula y validación sintáctica determinista sin ningún muro de registro obligatorio.
- **Editor Visual y de Código de Doble Panel**: Editor en vivo con resaltado de sintaxis `JetBrains Mono` junto con un editor rápido integrado de nodos, bordes y celdas de tabla.
- **IA Pro y Sincronización de Workspace**: Analizador de topología multimodal Gemini 2.5 Flash, inicio de sesión opcional en Google con ámbito de inquilino + sincronización con Cloud Firestore, exportación ZIP por lotes e informes PDF de revisión de arquitectura renderizados.
- **Integración Nativa con Android**: Atajos de aplicación (`Escanear pizarra`, `Escanear tabla`), mosaico de ajustes rápidos, destino de compartir de imágenes entrantes y widget de pantalla de inicio Jetpack Glance.

## Compilar y Verificar

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Privacidad y Soporte

Publicado por **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`). Consulta [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md).

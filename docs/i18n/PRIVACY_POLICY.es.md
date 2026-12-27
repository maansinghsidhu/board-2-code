# Política de Privacidad — Board2Code

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (89 Queens Head Road, Birmingham, Reino Unido)  
**Contacto:** maanindersinghsidhu@gmail.com

## 1. Procesamiento Local
Board2Code procesa fotos de pizarras, corrección de perspectiva, eliminación de reflejos, agrupamiento de tablas y generación de código Mermaid/Markdown/CSV localmente en tu dispositivo. Las funciones principales de escaneo y archivo local Room no requieren cuenta ni envían datos a servidores externos.

## 2. Acceso a Cámara y Fotos
El permiso de cámara (`android.permission.CAMERA`) se utiliza únicamente cuando decides explícitamente capturar la foto de una pizarra. Las imágenes de galería importadas permanecen en la memoria caché o almacenamiento local de la aplicación a menos que decidas exportarlas o sincronizarlas explícitamente.

## 3. IA Pro y Sincronización en la Nube Opcionales
Si desbloqueas Board2Code Pro y decides ejecutar **Topología IA** o **Sincronización en la nube**:
- **Firebase AI Logic (Gemini 2.5 Flash):** Envía únicamente la imagen rectificada de la pizarra que envías para la extracción de topología.
- **Inicio de sesión opcional con Google y Cloud Firestore:** Utiliza autenticación aislada por inquilino (`board-2-code-3yq5p`) para almacenar tus pizarras sincronizadas bajo tu registro de usuario privado (`/users/{uid}/...`). Puedes cerrar sesión o usar la aplicación sin conexión en cualquier momento.

## 4. Suscripciones y Facturación
Las suscripciones dentro de la aplicación (`board2code_pro_monthly`, `board2code_pro_yearly`) y los desbloqueos vitalicios (`board2code_pro_lifetime`) son procesados exclusivamente por Google Play Billing. Northfield Software LTD no recopila ni almacena datos de tarjetas de pago.

## 5. Eliminación de Datos y Contacto
Puedes eliminar pizarras locales en cualquier momento en el archivo de pizarras guardadas, o solicitar la eliminación de tu cuenta en la nube o datos enviando un correo electrónico a `maanindersinghsidhu@gmail.com`.

# Informativa sulla privacy — Board2Code

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contatto:** maanindersinghsidhu@gmail.com

## 1. Elaborazione locale
Board2Code elabora foto di lavagne, raddrizzamento prospettico, rimozione riflessi, clustering di tabelle e generazione di codice Mermaid/Markdown/CSV localmente sul tuo dispositivo. Le funzioni di scansione principale e l'archivio Room locale non richiedono alcun account e non inviano dati a server esterni.

## 2. Accesso a fotocamera e foto
L'autorizzazione della fotocamera (`android.permission.CAMERA`) viene utilizzata solo quando si sceglie esplicitamente di catturare una foto della lavagna. Le immagini della galleria importate rimangono nella cache/memoria locale dell'applicazione a meno che non vengano esportate o sincronizzate esplicitamente.

## 3. IA Pro opzionale e sincronizzazione cloud
Se sblocchi Board2Code Pro e scegli di utilizzare **Topologia IA** o **Sync Cloud**:
- **Firebase AI Logic (Gemini 2.5 Flash):** Invia solo l'immagine della lavagna raddrizzata inviata per l'estrazione della topologia.
- **Google Sign-In opzionale e Cloud Firestore:** Utilizza un'autenticazione isolata per tenant (`board-2-code-3yq5p`) per memorizzare le tue lavagne sincronizzate sotto il tuo record utente privato (`/users/{uid}/...`). Puoi uscire o utilizzare l'app offline in qualsiasi momento.

## 4. Abbonamenti e fatturazione
Gli abbonamenti in-app (`board2code_pro_monthly`, `board2code_pro_yearly`) e gli sblocchi a vita (`board2code_pro_lifetime`) sono elaborati esclusivamente da Google Play Billing. Northfield Software LTD non raccoglie né memorizza dettagli di carte di pagamento.

## 5. Cancellazione dei dati e contatti
Puoi eliminare le lavagne locali in qualsiasi momento nell'Archivio lavagne salvate, o richiedere la cancellazione dell'account cloud/dati inviando un'e-mail a `maanindersinghsidhu@gmail.com`.

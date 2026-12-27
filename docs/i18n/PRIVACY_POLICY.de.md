# Datenschutzrichtlinie — Board2Code

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontakt:** maanindersinghsidhu@gmail.com

## 1. Lokale Verarbeitung
Board2Code verarbeitet Whiteboard-Fotos, Perspektivenentzerrung, Blendungsentfernung, Tabellen-Clustering und Mermaid-/Markdown-/CSV-Code-Erzeugung lokal auf Ihrem Gerät. Kernfunktionen erfordern kein Konto und senden keine Daten an externe Server.

## 2. Kamera- & Fotozugriff
Die Kameraberechtigung (`android.permission.CAMERA`) wird nur verwendet, wenn Sie aktiv ein Whiteboard-Foto aufnehmen. Importierte Galeriebilder verbleiben im lokalen App-Cache, es sei denn, Sie exportieren oder synchronisieren sie.

## 3. Optionale Pro-KI & Cloud-Synchronisierung
Wenn Sie Board2Code Pro freischalten und **KI-Topologie** oder **Cloud-Sync** nutzen:
- **Firebase AI Logic (Gemini 2.5 Flash):** Sendet nur das von Ihnen eingereichte entzerrte Whiteboard-Bild zur Topologie-Extraktion.
- **Optionale Google-Anmeldung & Cloud Firestore:** Verwendet eine mandantenisolierte Authentifizierung (`board-2-code-3yq5p`), um Ihre synchronisierten Boards unter Ihrem privaten Datensatz (`/users/{uid}/...`) zu speichern. Sie können sich jederzeit abmelden oder die App offline nutzen.

## 4. Abonnements & Abrechnung
In-app-Abonnements (`board2code_pro_monthly`, `board2code_pro_yearly`) und dauerhafte Freischaltungen (`board2code_pro_lifetime`) werden ausschließlich über Google Play Billing abgewickelt. Northfield Software LTD erfasst oder speichert keine Zahlungskartendaten.

## 5. Datenlöschung & Kontakt
Sie können lokale Boards jederzeit im Archiv für gespeicherte Boards löschen oder die Löschung Ihres Cloud-Kontos per E-Mail an `maanindersinghsidhu@gmail.com` anfordern.

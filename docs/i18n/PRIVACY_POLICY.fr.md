# Politique de Confidentialité — Board2Code

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (89 Queens Head Road, Birmingham, Royaume-Uni)  
**Contact :** maanindersinghsidhu@gmail.com

## 1. Traitement Local
Board2Code traite les photos de tableaux, le redressement de perspective, la suppression des reflets, le regroupement de tableaux et la génération de code Mermaid/Markdown/CSV localement sur votre appareil. Les fonctionnalités de numérisation et d'archivage Room local ne nécessitent aucun compte et n'envoient aucune donnée à des serveurs externes.

## 2. Accès à la Caméra et aux Photos
L'autorisation de la caméra (`android.permission.CAMERA`) est utilisée uniquement lorsque vous choisissez explicitement de capturer la photo d'un tableau blanc. Les images de la galerie importées restent dans le cache ou le stockage local de l'application, sauf si vous décidez explicitement de les exporter ou de les synchroniser.

## 3. IA Pro et Synchronisation Cloud Optionnelles
Si vous débloquez Board2Code Pro et choisissez d'exécuter **Topologie IA** ou **Synchronisation Cloud** :
- **Firebase AI Logic (Gemini 2.5 Flash) :** Envoie uniquement l'image redressée du tableau blanc que vous soumettez pour l'extraction de topologie.
- **Connexion Google optionnelle et Cloud Firestore :** Utilise une authentification isolée par locataire (`board-2-code-3yq5p`) pour stocker vos tableaux synchronisés sous votre dossier utilisateur privé (`/users/{uid}/...`). Vous pouvez vous déconnecter ou utiliser l'application hors-ligne à tout moment.

## 4. Abonnements et Facturation
Les abonnements intégrés (`board2code_pro_monthly`, `board2code_pro_yearly`) et les déblocages à vie (`board2code_pro_lifetime`) sont traités exclusivement par Google Play Billing. Northfield Software LTD ne collecte ni ne stocke les détails des cartes de paiement.

## 5. Suppression des Données et Contact
Vous pouvez supprimer des tableaux locaux à tout moment dans les archives des tableaux enregistrés, ou demander la suppression de votre compte cloud et de vos données en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.

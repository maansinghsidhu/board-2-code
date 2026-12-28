# Kebijakan Privasi — Board2Code (Indonesian)

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontak:** maanindersinghsidhu@gmail.com

## 1. Pemrosesan Berbasis Lokal
Board2Code memproses foto papan tulis, dewarping perspektif, penghilangan silau, pengelompokan tabel, dan pembuatan kode Mermaid/Markdown/CSV secara lokal di perangkat Anda. Fitur pemindaian inti dan arsip Room lokal tidak memerlukan akun dan tidak mengirim data ke server eksternal.

## 2. Akses Kamera & Foto
Izin kamera (`android.permission.CAMERA`) hanya digunakan ketika Anda secara eksplisit memilih untuk mengambil foto papan tulis. Gambar galeri yang diimpor tetap berada di cache/penyimpanan aplikasi lokal kecuali Anda secara eksplisit mengekspor atau menyinkronkannya.

## 3. Opsional Pro AI & Sinkronisasi Cloud
Jika Anda membuka kunci Board2Code Pro dan memilih untuk menjalankan **AI Topology** atau **Cloud Sync**:
- **Firebase AI Logic (Gemini 2.5 Flash):** Hanya mengirim gambar papan tulis yang telah direktifikasi yang Anda serahkan untuk ekstraksi topologi.
- **Google Sign-In Opsional & Cloud Firestore:** Menggunakan autentikasi terisolasi tenant (`board-2-code-3yq5p`) untuk menyimpan papan yang disinkronkan di bawah catatan pengguna pribadi Anda (`/users/{uid}/...`). Anda dapat keluar atau menggunakan aplikasi secara offline kapan saja.

## 4. Langganan & Penagihan
Langganan dalam aplikasi (`board2code_pro_monthly`, `board2code_pro_yearly`) dan pembukaan kunci seumur hidup (`board2code_pro_lifetime`) diproses secara eksklusif oleh Google Play Billing. Northfield Software LTD tidak mengumpulkan atau menyimpan detail kartu pembayaran.

## 5. Penghapusan Data & Kontak
Anda dapat menghapus papan lokal kapan saja di Arsip Papan Tersimpan, atau meminta penghapusan akun/data cloud dengan mengirim email ke `maanindersinghsidhu@gmail.com`.

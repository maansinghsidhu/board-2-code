# Gizlilik Politikası — Board2Code

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**İletişim:** maanindersinghsidhu@gmail.com

## 1. Yerel Öncelikli İşleme
Board2Code; beyaz tahta fotoğraflarını, perspektif düzeltmeyi, parlama gidermeyi, tablo kümelemeyi ve Mermaid/Markdown/CSV kod oluşturmayı doğrudan cihazınızda yerel olarak işler. Temel tarama ve yerel Room arşiv özellikleri hesap gerektirmez ve harici sunuculara veri göndermez.

## 2. Kamera ve Fotoğraf Erişimi
Kamera izni (`android.permission.CAMERA`), yalnızca açıkça bir beyaz tahta fotoğrafı çekmeyi seçtiğinizde kullanılır. İçe aktarılan galeri görselleri, açıkça dışa aktarılmadığı veya senkronize edilmediği sürece yerel uygulama önbelleğinde/depolama alanında kalır.

## 3. İsteğe Bağlı Pro AI ve Bulut Senkronizasyonu
Board2Code Pro'nun kilidini açar ve **Yapay Zeka Topolojisi** veya **Bulut Senkronizasyonu**nu kullanmayı seçerseniz:
- **Firebase AI Logic (Gemini 2.5 Flash):** Topoloji çıkarımı için gönderdiğiniz düzeltilmiş beyaz tahta görselini gönderir.
- **İsteğe Bağlı Google Sign-In ve Cloud Firestore:** Eşitlenen tahtalarınızı özel kullanıcı kaydınız altında (`/users/{uid}/...`) depolamak için kiracı izolasyonlu kimlik doğrulaması (`board-2-code-3yq5p`) kullanır. İstediğiniz zaman oturumu kapatabilir veya uygulamayı çevrimdışı kullanabilirsiniz.

## 4. Abonelikler ve Faturalandırma
Uygulama içi abonelikler (`board2code_pro_monthly`, `board2code_pro_yearly`) ve ömür boyu kilit açmaları (`board2code_pro_lifetime`) yalnızca Google Play Faturalandırma üzerinden işlenir. Northfield Software LTD ödeme kartı bilgilerini toplamaz veya depolamaz.

## 5. Veri Silme ve İletişim
Yerel tahtaları Kaydedilen Tahtalar Arşivi'nden istediğiniz zaman silebilir veya `maanindersinghsidhu@gmail.com` adresine e-posta göndererek bulut hesap/veri silme talebinde bulunabilirsiniz.

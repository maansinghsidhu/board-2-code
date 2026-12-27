# Board2Code: Beyaz Tahta OCR

El çizimi beyaz tahta akış şemalarını, ERD'leri ve ızgara tablolarını bölünmüş panelli bir kod panosundan doğrudan onaylanmış **Mermaid.js**, **Markdown**, **RFC-4180 CSV** ve **PlantUML** formatlarına dönüştürün.

## Temel Yetenekler

- **4 Noktalı Perspektif Düzeltici**: Manyetik köşe hedefleri ve uyarlanabilir parlama giderici piksel düzeltmesine sahip interaktif Compose tuvali.
- **Çevrimdışı İlk OCR & Tablo Kümeleme**: Cihaz içi ML Kit metin bloğu kümeleme, ızgara çizgisi kesişim dedektörü ve zorunlu kayıt duvarı olmaksızın deterministik sözdizimi doğrulaması.
- **Bölünmüş Bölme Kod & Görsel Düzenleyici**: Satır içi Düğüm/Kenar ve Tablo Hücresi hızlı düzenleyicisinin yanı sıra gerçek zamanlı sözdizimi vurgulamalı `JetBrains Mono` düzenleyici.
- **Pro AI & Çalışma Alanı Senkronizasyonu**: Gemini 2.5 Flash çok modlu topoloji ayrıştırıcı, isteğe bağlı kiracı kapsamlı Google Sign-In + Cloud Firestore senkronizasyonu, toplu ZIP dışa aktarımı ve işlenmiş Mimari İnceleme PDF raporları.
- **Yerel Android Entegrasyonu**: Uygulama Kısayolları (`Tahtayı Tara`, `Tabloyu Tara`), Hızlı Ayarlar Kutucuğu, gelen görsel paylaşım hedefi ve Jetpack Glance Ana Ekran Widget'ı.

## Derleme & Doğrulama

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Gizlilik & Destek

**Northfield Software LTD** (`maanindersinghsidhu@gmail.com`) tarafından yayınlanmıştır. Bkz. [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

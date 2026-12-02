# GündemPusula Android uygulaması

Bu depo, mevcut Android uygulamasının devam eden kaynak projesidir. Proje sıfırdan oluşturulmamış; mevcut Android uygulaması geliştirilmiştir.

## Geliştirme ortamı
- Android Studio Hedgehog veya daha yeni
- JDK 17
- Android SDK 35
- Kotlin 2.0.21
- Android Gradle Plugin 8.6.1

## APK derleme
1. Depoyu klonlayın.
2. Android Studio ile `GundemimAndroid` klasörünü açın.
3. Gradle eşitlemesini tamamlayın.
4. Build > Build Bundle(s) / APK(s) > Build APK(s) seçin.
5. APK: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions iş akışı `.github/workflows/build.yml` üzerinden APK derlemesi yapar ve `Gundemim-APK` adlı artifact üretir.

## Mevcut özellikler
- Canlı saat ve tarih.
- Google News RSS üzerinden Türkçe haber akışı.
- Türkiye, dünya, ekonomi, spor ve teknoloji haber kategorileri.
- Open-Meteo üzerinden anlık, saatlik ve günlük hava durumu.
- Şehir seçimi: Ankara, İstanbul, İzmir, Adıyaman, Antalya, Bursa, Diyarbakır, Erzurum, Gaziantep, Konya ve Van.
- Android konum izni verildiğinde cihaz konumuna göre hava durumu.
- USGS GeoJSON akışı üzerinden son 24 saatin dünya deprem listesi.
- Haberlerin açık kaynak bağlantılarına yönlendirme.
- Açık ve pastel renkli kart tabanlı WebView arayüzü.
- Uygulama açık ve görünürken 15 dakikalık yenileme.

## Veri kaynakları ve sınırlar
- Haberler: Google News RSS arama akışları. Kaynak haber sayfası bağlantısı gösterilir; haber metni kopyalanmaz.
- Hava durumu: Open-Meteo Forecast API.
- Depremler: USGS Earthquake Hazards Program, `all_day.geojson`.
- Video: Şimdilik haber başlığına göre YouTube arama bağlantıları; doğrudan yayıncı video entegrasyonu sonraki aşamadır.
- Spor: Şimdilik haber akışı kategorisi vardır; canlı skor ve fikstür entegrasyonu sonraki aşamadır.
- AFAD ve Kandilli verileri henüz doğrudan entegre değildir. USGS listesi Türkiye'deki resmî acil durum bildirimi yerine geçmez.

## Yenileme davranışı
Haber, hava durumu ve deprem verileri uygulama ekranda açık ve görünürken yaklaşık 15 dakikada bir yenilenir. Android arka plan çalışma kısıtlamaları nedeniyle uygulama kapalıyken her 15 dakikada bir kesin yenileme garantisi verilmez.

## Gizlilik ve izinler
Konum özelliği Android'in konum iznini gerektirir. Kullanıcı izin vermezse şehir listesinden manuel seçim yapabilir. Konum bilgisi yalnızca seçilen koordinatlarla hava durumu sorgusu yapmak için kullanılır.

## Sürüm
- Version code: 3
- Version name: 1.2

Bu sürüm geliştirme aşamasındadır. Yayın öncesi farklı Android cihazlarda test, erişilebilirlik kontrolü, gizlilik bildirimi, kaynak lisanslarının incelenmesi ve imzalı release APK hazırlanması gerekir.

# GÜNDEMİM Android uygulama projesi

Bu klasör, Android Studio ile APK'ya dönüştürülebilen kaynak projedir. Burada hazır/imzalı APK bulunmaz.

## Gereksinimler
- Android Studio (Hedgehog veya daha yeni)
- JDK 17
- Android SDK 35

## APK oluşturma
1. ZIP dosyasını çıkarın.
2. Android Studio > Open ile `GundemimAndroid` klasörünü açın.
3. Gradle eşitlemesinin bitmesini bekleyin.
4. Build > Build Bundle(s) / APK(s) > Build APK(s) seçin.
5. APK, `app/build/outputs/apk/debug/app-debug.apk` konumunda oluşur.
6. Telefonunuza aktarın ve Android'in izin verdiği şekilde yükleyin.

## Veri kaynakları
- Haberler: Google News RSS araması (Türkçe/Türkiye).
- Hava durumu: Open-Meteo; Van koordinatları varsayılan olarak tanımlıdır.
- Video: Haber başlığıyla YouTube arama bağlantısı.

## Notlar
- Haber ve hava durumu canlı verileri internet bağlantısı gerektirir.
- RSS akışları ve üçüncü taraf servisler zaman zaman erişilemez olabilir.
- Uygulama şu an Van hava durumunu gösterir; şehir seçimi ve bildirimler sonraki geliştirme adımlarıdır.
- Bu proje bir başlangıç sürümüdür; mağazada yayınlamadan önce paket imzalama, gizlilik bildirimi ve kapsamlı cihaz testleri gerekir.

## 1.1.1 teknik düzeltmesi
- Haber yanıtları kendi kategori bilgileriyle eşleştirilir.
- Kullanıcının son seçtiği kategoriden daha eski gelen yanıtlar ekrandaki akışı değiştirmez.
- APK derlemesi ana dalın kaynak kodunu kullanır; başka bir geliştirme dalına geçiş yapmaz.

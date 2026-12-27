# Online Takip – Android kaynak projesi

Bu proje Android için basit, yerel kayıt tutan bir durum günlüğüdür.

## Özellikler
- Çevrimiçi / çevrimdışı olayını düğmelerle manuel kaydetme
- Tarih ve saat damgası
- Çevrimiçi kalınan süreyi hesaplama
- Kayıtları cihazda saklama
- Kayıtları silme

## Önemli sınırlama
Bu uygulama WhatsApp'a bağlanmaz, WhatsApp verilerini okuyamaz ve başka kişilerin çevrimiçi durumunu otomatik izlemez. Yalnızca kullanıcının manuel olarak girdiği, kendisine ait veya açık rızayla paylaşılan durumları kaydeder.

## APK oluşturma
1. Android Studio'yu kur: https://developer.android.com/studio
2. Android Studio'da **Open** seçeneğiyle bu klasörü aç.
3. Gradle senkronizasyonunun tamamlanmasını bekle.
4. Menüden **Build > Build Bundle(s) / APK(s) > Build APK(s)** seç.
5. APK genellikle `app/build/outputs/apk/debug/app-debug.apk` konumunda oluşur.
6. APK'yı Android telefonuna aktar ve yükle. Telefonun, yükleme sırasında bu kaynağa izin vermeni isteyebilir.

## Gereksinimler
- Android Studio (güncel sürüm)
- JDK 17
- Android SDK Platform 35

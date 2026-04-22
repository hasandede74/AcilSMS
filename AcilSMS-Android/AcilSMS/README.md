# Acil SMS - Android Uygulaması

## Proje Hakkında
Acil durumlarda tek butona basarak önceden tanımlanmış kişilere SMS gönderen Android uygulaması.

## Özellikler
- ✅ 5 saniyelik geri sayaç (yanlışlıkla tetiklenmeyi önler)
- ✅ Geri sayaç sırasında iptal edebilme
- ✅ 1-3 kişiye aynı anda SMS gönderme
- ✅ Ayarlardan numara ve mesaj tanımlama
- ✅ Kilit ekranında çalışabilme
- ✅ Koyu tema (gece acil durumlarda okunabilirlik)

## Kurulum

### Gereksinimler
- Android Studio Hedgehog veya üzeri
- Android SDK 24+ (Android 7.0)
- Kotlin 1.9+

### Adımlar
1. Projeyi Android Studio'da açın
2. `AcilSMS/` klasörünü açın
3. Gradle sync bekleyin
4. Telefonu USB ile bağlayın (USB hata ayıklama açık olmalı)
5. Run (▶) butonuna basın

## Kullanım
1. Uygulamayı ilk açtığınızda **Ayarlar** butonuna basın
2. En az 1 telefon numarası girin (başında 0 veya +90 ile)
3. Gönderilecek acil mesajı yazın
4. **Kaydet** butonuna basın
5. Ana ekrana dönün — artık hazır!

### Acil durum anında:
- Kırmızı **ACİL YARDIM** butonuna basın
- 5 saniyelik geri sayaç başlar
- Yanlışlıkla bastıysanız **İPTAL ET** butonuna basın
- 5 saniye dolunca SMS otomatik gönderilir

## İzinler
Uygulama yalnızca şu izni talep eder:
- `SEND_SMS` — SMS göndermek için (zorunlu)

## Proje Yapısı
```
AcilSMS/
├── app/
│   ├── src/main/
│   │   ├── java/com/acilsms/app/
│   │   │   ├── MainActivity.kt       ← Ana ekran + geri sayaç + SMS
│   │   │   └── SettingsActivity.kt   ← Numara ve mesaj ayarları
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   └── activity_settings.xml
│   │   │   └── values/
│   │   │       ├── colors.xml
│   │   │       └── themes.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle
└── README.md
```

## Sıradaki Adımlar (iOS & Pardus)
- iOS versiyonu: Swift + MessageUI framework
- Pardus versiyonu: Python + GTK4 arayüzü + gammu/python-sms

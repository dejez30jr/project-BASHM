# Hanz Manajemen

Native Android WebView wrapper untuk [hanz.vanila.app](https://hanz.vanila.app/).

Bukan hybrid (Cordova/Capacitor/Ionic). Murni Kotlin + Android WebView bawaan sistem.


## Kenapa Dibikin

Website manajemen UMKM ini butuh diakses cepat dari home screen tanpa harus buka browser. Dibanding bikin ulang semua fitur jadi native app, lebih masuk akal membungkus web yang sudah jalan ke dalam APK ringan dengan beberapa enhancement.


## Stack

- Kotlin
- Android SDK (min API 26 / Android 8)
- AndroidX WebView, SplashScreen, SwipeRefreshLayout
- Gradle Kotlin DSL


## Arsitektur

Single Activity. Tidak ada fragment, tidak ada navigation component.

```
MainActivity
 └── SwipeRefreshLayout
      └── WebView
           ├── CSS Injection (inject.css)
           ├── JS Injection (inject.js)
           ├── Image Handler (image-handler.js)
           ├── Download Handler
           └── Network Monitor
```


## Fitur

**WebView**
- Hardware accelerated
- Persistent cookie/session (login tidak hilang)
- Pull to refresh
- Zoom support
- Custom User-Agent

**Download**
- File biasa via DownloadManager
- Blob URL via JS bridge (fetch blob, convert ke base64, simpan dari native)

**Image Handler**
- Logo/gambar dari domain sendiri yang gagal load di WebView di-fetch ulang dari native
- Diinject kembali sebagai base64 ke halaman

**Offline**
- Deteksi koneksi hilang, tampilkan halaman error lokal
- Auto-reload begitu koneksi kembali

**File Upload**
- Support pilih dari gallery
- Support ambil foto langsung dari kamera

**Deep Link**
- App Links untuk `hanz.vanila.app`
- Custom scheme `hanz://`

**External Link**
- Link ke sosial media (Twitter, Facebook, Instagram, Discord, Reddit) dibuka di browser luar

**Permission**
- Internet, kamera, audio, lokasi, storage (diminta saat pertama buka)


## Struktur File

```
app/src/main/
├── java/com/hanz/management/
│   ├── MainActivity.kt        # Activity utama, file chooser, permission
│   ├── WebViewManager.kt      # Setup WebView, interceptor, injection, network monitor
│   ├── Config.kt              # URL, domain list, user agent
│   └── DownloadHandler.kt     # Handle download via DownloadManager
├── assets/
│   ├── inject.css             # Sembunyikan elemen ads/sponsored
│   ├── inject.js              # Intercept blob download
│   ├── image-handler.js       # Force load logo yang gagal
│   └── error.html             # Halaman offline
├── res/
│   ├── drawable/              # Splash image, launcher icon
│   ├── values/                # Theme, strings
│   └── xml/                   # Backup rules, file provider paths
└── AndroidManifest.xml
```


## Konfigurasi

Untuk mengganti URL target WebView, edit file `app/src/main/java/com/hanz/management/Config.kt`:

```kotlin
object Config {
    const val BASE_URL = "https://hanz.vanila.app/"  // ganti URL disini
    // ...
}
```

Kalau domain berubah, update juga:
- `EXTERNAL_DOMAINS` di `Config.kt` (daftar domain yang dibuka di browser luar)
- `android:host` di `AndroidManifest.xml` (untuk deep link / App Links)


## Build

```bash
./gradlew assembleRelease
```

Release build sudah dikonfigurasi dengan:
- minify enabled
- shrink resources
- ProGuard

Output APK ada di `app/build/outputs/apk/release/`.

Untuk panduan lengkap setup environment, signing key, dan build dari nol, lihat [docs/setup.md](docs/setup.md).


## Catatan

- Login Google mungkin perlu fallback ke browser eksternal karena limitasi WebView.
- Kalau UI website berubah, selector di `inject.css` dan `image-handler.js` mungkin perlu diupdate.
- WebView debugging dimatikan di production.

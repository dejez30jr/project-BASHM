# Setup Development Environment

Panduan lengkap untuk menyiapkan environment, menjalankan, dan membuild release APK project ini.


## Prasyarat

- macOS / Linux / Windows
- Java Development Kit (JDK) 17
- Android Studio (Hedgehog 2023.1.1 atau lebih baru)
- Koneksi internet (untuk download Gradle dan dependencies)


## 1. Install Android Studio

Download dari [developer.android.com/studio](https://developer.android.com/studio).

Saat instalasi, pastikan komponen berikut tercentang:
- Android SDK
- Android SDK Platform (API 34)
- Android SDK Build-Tools 34.0.0
- Android Emulator (opsional, untuk testing tanpa device fisik)

Setelah install, buka SDK Manager (`Settings > Languages & Frameworks > Android SDK`) dan pastikan:
- SDK Platforms: Android 14 (API 34) terinstall
- SDK Tools: Android SDK Build-Tools 34, Android SDK Command-line Tools, Android SDK Platform-Tools


## 2. Clone dan Buka Project

```bash
git clone <repository-url>
cd hanz-umkm-apk
```

Buka Android Studio, pilih `Open`, arahkan ke folder project. Tunggu Gradle sync selesai.

Kalau sync gagal karena JDK, pastikan Gradle JDK di `Settings > Build, Execution, Deployment > Build Tools > Gradle` diset ke JDK 17.


## 3. Jalankan di Device/Emulator

**Via Android Studio:**
- Sambungkan device fisik (USB debugging aktif) atau buat emulator via Device Manager
- Klik tombol Run (Shift+F10)

**Via terminal:**

```bash
./gradlew installDebug
```

Pastikan device terhubung (`adb devices` harus menampilkan device).


## 4. Build Release APK

### 4a. Setup Signing Key (sekali saja)

Buat keystore untuk signing release build:

```bash
keytool -genkey -v -keystore release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias hanz
```

Ikuti prompt untuk mengisi password dan informasi sertifikat.

Buat file `keystore.properties` di root project (jangan commit file ini):

```properties
storePassword=password_keystore_kamu
keyPassword=password_key_kamu
keyAlias=hanz
storeFile=../release-key.jks
```

Tambahkan konfigurasi signing di `app/build.gradle.kts`:

```kotlin
android {
    signingConfigs {
        create("release") {
            val keystoreProperties = java.util.Properties()
            val keystoreFile = rootProject.file("keystore.properties")
            if (keystoreFile.exists()) {
                keystoreProperties.load(keystoreFile.inputStream())
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            // ... config lainnya
        }
    }
}
```

### 4b. Build

```bash
./gradlew assembleRelease
```

Output APK:

```
app/build/outputs/apk/release/app-release.apk
```

### 4c. Install Release APK ke Device

```bash
adb install app/build/outputs/apk/release/app-release.apk
```


## 5. Build tanpa Android Studio (CLI only)

Kalau tidak mau install Android Studio, bisa pakai command line saja:

1. Install JDK 17
2. Install Android SDK Command-line Tools dari [developer.android.com/studio#command-line-tools-only](https://developer.android.com/studio#command-line-tools-only)
3. Set environment variable:

```bash
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools
```

4. Install SDK packages:

```bash
sdkmanager "platforms;android-34" "build-tools;34.0.0"
```

5. Build:

```bash
./gradlew assembleRelease
```


## File yang Tidak Boleh Di-commit

Tambahkan ke `.gitignore`:

```
release-key.jks
keystore.properties
```

Simpan keystore dan properties di tempat aman. Kalau hilang, tidak bisa update APK yang sudah dipublish dengan signing key yang sama.


## Troubleshooting

**Gradle sync gagal, error JDK version**
- Pastikan JDK 17 terinstall dan dipilih di Gradle settings

**Build gagal, SDK not found**
- Buat file `local.properties` di root project:
  ```
  sdk.dir=/path/to/Android/Sdk
  ```

**Emulator lambat**
- Aktifkan hardware acceleration (Intel HAXM atau KVM untuk Linux)
- Gunakan x86_64 system image, bukan ARM

**APK tidak bisa diinstall di device**
- Pastikan "Install from unknown sources" aktif di settings device
- Kalau update, pastikan signing key sama dengan versi sebelumnya

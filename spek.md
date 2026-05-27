# CharacterAI Lite Wrapper APK

## Overview
A lightweight Android application that wraps the web version of Character.AI inside a native Android WebView with additional optimizations such as ad blocking, tracker filtering, performance tuning, and cleaner UI behavior.

Target:
- Faster than official app
- Less ads/tracking
- Lower RAM usage
- Cleaner experience
- Personal/private APK usage

---

# Core Stack

## Language
- Kotlin

## Minimum SDK
- Android 8 (API 26)

## Target SDK
- Latest stable Android SDK

## Architecture
Single Activity Architecture

```text
MainActivity
 └── WebView
      ├── AdBlock Engine
      ├── JS Injector
      ├── CSS Injector
      ├── Download Handler
      ├── Permission Manager
      ├── Cache Manager
      └── External Link Handler
````

---

# Main Features

## 1. WebView Wrapper

Loads:
[https://character.ai/](https://character.ai/)

Features:

* Fullscreen mode
* Mobile optimized
* Persistent login
* Cookie/session support
* Hardware acceleration enabled

---

## 2. Ad Blocking

### Method

Request interception:

```kotlin
shouldInterceptRequest()
```

### Blocked Items

* Ads
* Analytics
* Tracking scripts
* Popup scripts
* External sponsored resources

### Filter Strategy

* Domain blacklist
* URL keyword filtering
* Optional hosts-style filtering

Example:

```text
doubleclick.net
googlesyndication.com
analytics
tracker
ads
```

---

# 3. UI Cleanup

## Injected CSS

Purpose:

* Hide annoying banners
* Remove sponsored elements
* Reduce clutter

Example:

```css
.banner,
.ads,
.sponsored {
    display: none !important;
}
```

---

# 4. Performance Optimization

## WebView Settings

```kotlin
javaScriptEnabled = true
domStorageEnabled = true
databaseEnabled = true
cacheMode = LOAD_DEFAULT
loadsImagesAutomatically = true
mediaPlaybackRequiresUserGesture = false
```

## Hardware Acceleration

Enabled.

## Cache

* Local caching enabled
* Faster revisit loading

## Rendering

Uses Android System WebView / Chrome engine directly.

Advantages:

* Smaller APK size
* Lower memory usage
* Faster startup

---

# 5. Security

## Enabled

* HTTPS only
* Safe browsing
* External intent isolation

## Disabled

* File access from unknown sources
* Dangerous debugging in release build

Release:

```kotlin
WebView.setWebContentsDebuggingEnabled(false)
```

---

# 6. Navigation Handling

## Internal

* Character.AI pages stay inside app

## External

External links open in default browser:

* YouTube
* Discord
* Google login fallback
* Other domains

---

# 7. Permissions

## Required

```xml
INTERNET
ACCESS_NETWORK_STATE
```

## Optional

```xml
RECORD_AUDIO
CAMERA
```

Needed only if:

* Voice chat
* Image upload
* Camera access

---

# 8. Splash Screen

## Features

* Custom logo
* Fast startup
* Android 12+ splash support

---

# 9. Theme

## Supported

* Dark Mode
* AMOLED black optional

---

# 10. APK Characteristics

## Estimated Size

10 MB - 20 MB

## RAM Usage

Much lower than official app.

## Startup Speed

Fast because:

* No heavy React Native layer
* No bundled Chromium engine
* Minimal native UI

---

# Project Structure

```text
app/
├── MainActivity.kt
├── WebViewManager.kt
├── AdBlocker.kt
├── JsInjector.kt
├── CssInjector.kt
├── DownloadHandler.kt
├── assets/
│   ├── filters.txt
│   └── inject.js
└── res/
```

---

# How It Works

## Startup Flow

```text
User opens app
    ↓
Splash screen shown
    ↓
WebView initialized
    ↓
Performance settings applied
    ↓
Adblock filters loaded
    ↓
Character.AI website loaded
    ↓
JS/CSS injected
    ↓
User session restored
```

---

# Request Flow

```text
Website requests resource
    ↓
AdBlock interceptor checks URL
    ↓
If blocked:
    return empty response
Else:
    allow request
```

---

# UI Injection Flow

```text
Page fully loaded
    ↓
Inject custom CSS
    ↓
Inject optional JS tweaks
    ↓
Hide ads/banners
    ↓
Optimize mobile experience
```

---

# Future Features

## Optional

* Pull to refresh
* Bottom navigation
* Custom User-Agent
* Reader mode
* DNS-level blocking
* Built-in download manager
* Multi-account support
* Incognito mode

---

# Advantages vs Official App

| Feature       | Official App | Lite Wrapper |
| ------------- | ------------ | ------------ |
| Ads           | More         | Minimal      |
| RAM Usage     | Higher       | Lower        |
| APK Size      | Larger       | Smaller      |
| Tracking      | More         | Reduced      |
| Startup Speed | Slower       | Faster       |
| Customization | Limited      | Flexible     |

---

# Recommended Build Type

## Release Build

```text
Minify Enabled: true
Shrink Resources: true
Proguard Enabled: true
```

Purpose:

* Smaller APK
* Better performance
* Cleaner release build

---

# Notes

* This project is intended for personal use.
* Some site features may break due to WebView limitations.
* Google login may require external browser fallback.
* Character.AI UI changes may require CSS selector updates.

---

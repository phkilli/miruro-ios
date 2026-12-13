# 🐱 Miruro - Ad-Free iOS & Android App

[![Build Miruro IPA](https://github.com/phkilli/miruro-ios/actions/workflows/build.yml/badge.svg)](https://github.com/phkilli/miruro-ios/actions)
[![Build Miruro Android APK](https://github.com/phkilli/miruro-ios/actions/workflows/build-android.yml/badge.svg)](https://github.com/phkilli/miruro-ios/actions)
![Platform](https://img.shields.io/badge/platform-iOS%20%7C%20Android-blue)
![License](https://img.shields.io/badge/license-MIT-green)

> A customized, ad-blocking, native-wrapped application for Miruro (`https://www.miruro.cx`), built for iPhone and Android.

---

## 💡 Why This Was Made

I love **Miruro**. It is one of the best anime streaming sites out there, except for one huge issue: **the ads.**

Every click—pausing, picking an episode, skipping an intro, or switching servers—triggers invisible click-hijacking ads that redirect you everywhere to weird, annoying websites. On mobile, it makes watching almost impossible.

I made this app to fix that for good. By wrapping Miruro in a domain-locked native app with pop-up blocking, it **intercepts and drops invisible redirect ads and pop-unders** before they can open, while keeping video playback, AniList/MAL logins, and Cloudflare verification working smoothly.

Now anyone can use Miruro smoothly on **iOS (iPhone)** and **Android**—with zero invisible redirects.

— *Created by Phkilli*

---

## ✨ Features

- 🚫 **Invisible Redirect Killer**: Hard-locks main navigation to Miruro domains so click-hijack redirects and pop-unders are dropped immediately.
- 📺 **Fullscreen Video**: Edge-to-edge playback with automatic immersive landscape mode on mobile.
- 🫧 **Liquid Glass Floating Navigation**: A translucent floating glass navigation pill that collapses into the corner so it never blocks video controls.
- 🔑 **Cloudflare & Login Friendly**: Full support for Cloudflare Turnstile verification and account syncing (AniList, MyAnimeList).
- ☁️ **Automated Cloud Builds**: Fresh `.ipa` and `.apk` files compiled automatically via GitHub Actions.

---

## 📱 How to Install on iOS (iPhone)

### Step 1: Download the App Bundle (`.ipa`)
1. Open the **Actions** tab at the top of this repository.
2. Click the latest green **Build Miruro IPA** run.
3. Scroll down to **Artifacts** at the bottom and download **`Miruro-IPA`**, then unzip it to get `Miruro.ipa`.

### Step 2: Sideload onto your iPhone
1. Download and install **Sideloadly** from [sideloadly.io](https://sideloadly.io/) (along with the web version of **iTunes** on Windows).
2. Connect your iPhone to your computer via USB.
3. Open Sideloadly and drag **`Miruro.ipa`** into the IPA box.
4. Enter your Apple Account email and click **Start**.
5. On your iPhone:
   - Go to **Settings → General → VPN & Device Management** → Tap your Apple Account → **Trust**.
   - Go to **Settings → Privacy & Security → Developer Mode** → Turn **On** (restart if prompted).
6. Open **Miruro** from your Home Screen.

*(Note: Free Apple developer certificates expire every 7 days. Sideloadly can automatically refresh the app over Wi-Fi whenever your phone and computer are on the same network.)*

---

## 🤖 How to Install on Android

Installing on Android takes less than a minute and never expires.

1. Open the **Actions** tab at the top of this repository.
2. Tap the latest green **Build Miruro Android APK** run.
3. Scroll down to **Artifacts** at the bottom and download **`Miruro-Android-APK`**, then unzip it to get `Miruro.apk`.
4. Open `Miruro.apk` on your Android phone and tap **Install** (if prompted, allow **Install from unknown sources**).

---

## 🛠️ Repository Structure

- `Sources/` — Swift native iOS wrapper with `WKWebView` domain locking and Liquid Glass floating dock UI.
- `android/` — Native Java Android wrapper with hardware-accelerated fullscreen video playback and collapsible glass dock.
- `project.yml` — XcodeGen project configuration for automated iOS builds.
- `.github/workflows/` — GitHub Actions workflows that build the iOS `.ipa` (`macos-26`) and Android `.apk` (`ubuntu-latest`).
- `icon.png` — App icon used across both platforms.

---

## 🤝 Disclaimer & Credits

This is an unofficial, community-made wrapper. All video content, branding, and services belong to Miruro. Made strictly out of love for the site and the need for a clean, redirect-free mobile experience.

Created with ❤️ by **Phkilli**.

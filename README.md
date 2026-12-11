# MatKey — Professional Android Keyboard v1.2.0

Real Android IME built with Kotlin. minSdk 29, targetSdk 35.

## Features implemented

| Feature | Status |
|---------|--------|
| Real IME (`InputMethodService`) | ✅ |
| FA / EN / AR / TR / DE / FR layouts | ✅ |
| Language switch | ✅ |
| Number row (toggle) | ✅ |
| Symbols panel | ✅ |
| **15 themes** with picker | ✅ |
| Key height adjustment | ✅ |
| Haptic feedback | ✅ |
| **Word suggestions** (local FA/EN dictionary) | ✅ |
| **Local learning** of user words | ✅ |
| **Swipe typing** (basic path → word) | ✅ |
| **Clipboard history** (pin / delete / paste) | ✅ |
| Offline emoji catalog + search + recent + favorites | ✅ |
| Personal stickers + `commitContent` send | ✅ |
| Background image (SAF, crash-safe) | ✅ |
| **One-hand modes** (left / right) + compact | ✅ |
| No INTERNET permission | ✅ |
| GitHub Actions APK workflow | ✅ |

## Not claimed as complete

- Neural/ML-level prediction (dictionary + frequency learning only)
- Perfect continuous swipe (basic path tracking)
- Full per-key color/glow/font/video theme editor
- Online GIF marketplace
- Voice typing / translation
- Floating free-drag keyboard
- TalkBack full labeling

## Build

Android Studio: open folder → sync → run.

```bash
gradle assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

GitHub Actions: push to main or run workflow → download `MatKey-debug-apk`.

## Enable

1. Install APK  
2. Open MatKey → enable keyboard → set as default  
3. Type in any field  

## Privacy

No network permission. Typed text never leaves the device. Learning is local only.

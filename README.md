# NEXRA DESKTOP

**NEXRA DESKTOP** is a lightweight, native Android desktop environment built with **Kotlin** and **Jetpack Compose**, inspired by modern desktop paradigms with an original NEXRA identity. It runs seamlessly in **Phone Desktop Mode** and automatically extends an independent desktop session to compatible secondary displays using Android's `DisplayManager` and `Presentation` APIs.

---

## العربية | Arabic Overview

**NEXRA DESKTOP** هو تطبيق Android متكامل يوفر بيئة سطح مكتب (Desktop) خفيفة وسريعة ومستوحاة من أنظمة سطح المكتب الحديثة بهوية أصلية خاصة بـ NEXRA. يعمل التطبيق بطريقتين:

1. **وضع الهاتف (Phone Desktop Mode):** واجهة سطح مكتب متكاملة داخل شاشة الهاتف، تتكيف تلقائياً مع المساحة المتاحة.
2. **وضع الشاشة الخارجية (External Display Mode):** عند اكتشاف شاشة ثانوية متوافقة عبر Android `DisplayManager`، يعرض التطبيق بيئة سطح مكتب مستقلة على الشاشة الخارجية مع إبقاء واجهة الهاتف متاحة.

---

## Key Features / المميزات الرئيسية

- **Desktop Environment / سطح المكتب:**
  - Top Menu Bar with original NEXRA logo, active app indicator, live clock/date, battery status, network status, external display indicator, and Notification Center.
  - Bottom glassmorphic Dock with running/focused indicators and App Launcher.
  - Searchable App Launcher, Desktop Shortcuts (toggleable), and 5 lightweight procedural wallpapers.
  - Full Dark & Light themes, Arabic (RTL) & English (LTR) localization.

- **Real Multi-Window Engine / نظام النوافذ الحقيقي:**
  - Open multiple windows simultaneously with Z-order focus management.
  - Drag title bars to move, resize handles on large screens, minimize to Dock, maximize/restore, and close with proper resource cleanup.
  - Supports touch, external mouse, and keyboard shortcuts (`Alt+Tab` to cycle windows, `Esc` to close overlays).

- **Built-in Native Apps / التطبيقات الداخلية:**
  1. **File Manager:** Browse device folders securely via Android Storage Access Framework (SAF), multi-select, filter, and open compatible files.
  2. **Browser:** `WebView`-based browser with address bar, back/forward/reload, progress indicator, and quick bookmarks.
  3. **Notes:** Create, edit, search, and delete notes with local JSON persistence (`filesDir/nexra_notes.json`).
  4. **Calculator:** Full expression evaluator with parentheses and operation history.
  5. **Settings:** Live wallpaper switcher, Dark/Light/System theme, Arabic/English (RTL/LTR), desktop element visibility toggles, reduced motion mode, and External Display diagnostics.
  6. **About NEXRA:** Version, device/Android info, active display mode, and privacy-first details.

- **Privacy & Performance / الأمان والأداء:**
  - 100% offline-first, zero ads, zero telemetry, zero tracking, zero unnecessary permissions.
  - Pure Kotlin + Jetpack Compose + Material 3 with zero heavy bitmap wallpapers or background polling services, tuned for mid-range devices such as **Samsung Galaxy A72**.

---

## External Display Support & Hardware Limitations / دعم الشاشات الخارجية والقيود

NEXRA DESKTOP uses Android's native `DisplayManager` (`DISPLAY_CATEGORY_PRESENTATION`) and `Presentation` APIs:

1. **Android-recognized secondary displays:** Automatically detected when attached or removed, launching an independent `NexraPresentation` desktop on the external screen.
2. **Wireless Display (Miracast / Smart View / Cast):** Managed by Android system services. NEXRA provides a direct shortcut in **Settings -> External Display** to open the device's system wireless display/cast settings.
3. **Wired USB-C Video Output:** Depends strictly on device hardware support for **DisplayPort Alt Mode** over USB-C. **Important:** Devices such as the **Samsung Galaxy A72** do not support native USB-C DisplayPort Alt Mode, so wired HDMI/DP output via passive USB-C adapters will not work on that hardware. NEXRA does not include fake or unverified DisplayLink drivers.

---

## Requirements & Tech Stack / متطلبات التشغيل والتقنية

- **Android Studio:** Ladybug / Meerkat or newer
- **JDK:** 17
- **Kotlin:** 2.0.21 (with Compose Compiler plugin)
- **Gradle:** 8.11.1 (Kotlin DSL + Version Catalog)
- **Android Gradle Plugin:** 8.7.3
- **Min SDK:** 26 (Android 8.0) | **Target / Compile SDK:** 35 (Android 15)

---

## Project Structure / هيكل المشروع

```text
NEXRA-DESKTOP/
├── .github/workflows/android-ci.yml
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── res/ (drawables, adaptive icons, values, values-ar)
│       └── java/com/nexra/desktop/
│           ├── MainActivity.kt
│           ├── data/ (model, repository, storage)
│           ├── display/ (ExternalDisplayManager, NexraPresentation)
│           ├── engine/ (DesktopEngine, WindowManagerState, SystemStatusMonitor)
│           ├── ui/
│           │   ├── apps/ (FileManagerApp, BrowserApp, NotesApp, CalculatorApp, SettingsApp, AboutNexraApp)
│           │   ├── desktop/ (DesktopEnvironment, MenuBar, DockBar, DesktopIconsGrid, AppLauncherOverlay, NotificationCenterDrawer, WallpaperCanvas)
│           │   ├── theme/ (Color, Theme, Type)
│           │   └── window/ (WindowContainer, WindowTitleBar)
│           └── util/ (LocaleHelper)
├── gradle/libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE (MIT)
└── CHANGELOG.md
```

---

## Build & Installation / طريقة البناء والتثبيت

### Android Studio
1. Extract `NEXRA-DESKTOP.zip` (or clone the repository).
2. Open **Android Studio** -> **Open** -> select the `NEXRA-DESKTOP` folder.
3. Wait for Gradle Sync to complete (JDK 17).
4. Select your device or emulator and click **Run** (`Shift+F10`).

### Command Line
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
The debug APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## License

Released under the [MIT License](LICENSE).

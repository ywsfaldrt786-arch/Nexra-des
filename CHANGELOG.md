# Changelog

All notable changes to **NEXRA DESKTOP** will be documented in this file.

## [1.0.0] - 2026-12-12

### Added
- **Desktop Environment**: macOS-inspired original NEXRA UI with top Menu Bar, live Clock/Date, Battery & Network indicators, Notification Center, bottom translucent Dock, App Launcher, and Desktop Shortcuts.
- **Window Management Engine**: Multi-window support with drag-to-move, resize handles on large screens, minimize to Dock, maximize/restore, close with resource cleanup, and Z-order focus management.
- **External Display Support**: Secondary display detection via `DisplayManager` and independent desktop rendering via `Presentation` API, with hardware-accurate guidance for wireless casting and USB-C limitations.
- **Built-in Apps**:
  - File Manager powered by Android Storage Access Framework (SAF).
  - Web Browser powered by `WebView` with navigation controls and lifecycle cleanup.
  - Notes app with local JSON persistence.
  - Calculator with full expression evaluation.
  - Settings app for wallpapers, Dark/Light theme, Arabic/English (RTL/LTR), desktop customization, and external display management.
  - About NEXRA app with device, build, and privacy details.
- **Localization & Themes**: Full Arabic (RTL) and English (LTR) support, Dark and Light themes, and 5 procedural low-memory wallpapers.

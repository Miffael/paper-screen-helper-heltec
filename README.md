# paper-screen-helper-heltec

Monorepo for a desktop E-Ink display powered by **Heltec Wireless Paper V1.1** (`ESP32-S3FN8`, `250×122`) and its Android companion app.

## Repository Structure

- `firmware/` — ESP32-S3 firmware for Heltec Wireless Paper V1.1 (PlatformIO, Arduino framework).
- `android/` — Android companion app (Material Design 3).

## Core Architectural Principles

- **JSON Card Protocol (`card_type`):** the board receives structured JSON payloads discriminated by a `card_type` field (calendar events initially, with room for future cards such as smart-home status).
- **Power & Placement:** stationary desktop display with continuous USB power.
- **Connectivity:** primary phone-to-board communication uses BLE; future smart-home integrations can fetch data over Wi-Fi, with Wi-Fi provisioning and network switching controlled from the Android app.
- **Android UI:** built with standard Material Design 3 forms and components; custom UI components are introduced only for non-standard features or complex logic.
- **Privacy & Security:** personal data, accounts, tokens, and credentials stay on the phone and are never stored on the board or committed to Git. Only user-defined aliases (or generic defaults such as `email 1`, `profile 1`) are sent to the board, and BLE, Wi-Fi, and local storage are protected.

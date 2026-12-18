# Board Protocol & Card Specification

This document defines the communication contract between the companion app (`android/` and future iOS client) and the **Heltec Wireless Paper V1.1** (`firmware/`) desktop E-Ink display (`250×122`).

## 1. Transport & Security Principles

- **Primary channel:** Bluetooth Low Energy (BLE) GATT server running on the ESP32-S3 board.
- **BLE security:** bonding and encrypted link are required before accepting card payloads or Wi-Fi commands.
- **No PII or cloud secrets on the board:** OAuth tokens, email addresses, real names, and account credentials remain exclusively on the phone. Only user-defined account aliases (or generic fallbacks such as `email 1`, `profile 1`) are transmitted to the board.
- **Power & refresh cadence:** the board operates as a stationary USB-powered desktop display and refreshes the clock/status bar once per minute.

## 2. Common JSON Envelope

Every display payload sent to the board is a UTF-8 JSON object discriminated by `card_type`.

| Field | Type | Required | Description |
|---|---|---|---|
| `version` | integer | Yes | Protocol schema version (`1`). |
| `card_type` | string | Yes | Card discriminator: `"calendar"` initially; future types include `"smart_home"`. |
| `theme` | string | Yes | Synchronized display polarity: `"light"` or `"dark"`. |
| `current_time` | string | Yes | Current local time formatted as `"HH:mm"`. |
| `events` | array | For `calendar` | Ordered list of upcoming calendar events (board renders up to the first 2 visible events). |

## 3. `"calendar"` Card Schema

Each item in `events` has the following fields:

| Field | Type | Required | Description |
|---|---|---|---|
| `day_key` | string | Yes | ISO date key (`YYYY-MM-DD`) used to detect day boundaries. |
| `day_label` | string | Yes | Localized date header (`Weekday DD.MM.YYYY`, e.g. `Monday 15.12.2026`). |
| `time_range` | string | Yes | Event time interval (`HH:mm-HH:mm`) or localized all-day label. |
| `title` | string | Yes | Event summary in UTF-8 (supports English, Polish, Russian, Ukrainian). |
| `alias` | string | Yes | Safe account alias (`work email`) or generic fallback (`email 1`, `profile 1`). |

### Example Payload

```json
{
  "version": 1,
  "card_type": "calendar",
  "theme": "light",
  "current_time": "13:10",
  "events": [
    {
      "day_key": "2026-12-21",
      "day_label": "Monday 21.12.2026",
      "time_range": "11:00-11:30",
      "title": "Daily meeting",
      "alias": "work email"
    },
    {
      "day_key": "2026-12-21",
      "day_label": "Monday 21.12.2026",
      "time_range": "14:00-15:00",
      "title": "Architecture sync",
      "alias": "email 1"
    }
  ]
}
```

## 4. Visual Layout Convention (`250×122` E-Ink)

1. **Top status bar:** current time (`HH:mm`) on the top-left; Bluetooth and Wi-Fi status icons on the top-right.
2. **Opening day divider:** double horizontal line centered with the first event's `day_label` (`======= Monday 15.12.2026 =======`). For example, if today is Saturday and the next event is on Monday, Monday's date divider appears directly above the first event.
3. **Event rows:** up to 2 events fit cleanly on screen, each occupying 2–3 full-width lines (`11:00-11:30 Daily meeting`), followed by a solid horizontal rule ending with the right-aligned `alias` (e.g. `work email`).
4. **Day-end / day-change divider:** when the last event of a day is rendered (or before the next day's events), a double horizontal line separates days, centered with the date label.
5. **Theme polarity:** `"light"` renders dark ink on a light background; `"dark"` inverts polarity to light ink on a dark background.

## 5. Planned BLE GATT Characteristics

| Characteristic | Access | Purpose |
|---|---|---|
| `Card Payload` | Write (chunked UTF-8 JSON) | Delivers the active `card_type` JSON payload to render on the E-Ink screen. |
| `Wi-Fi Config` | Write-only (JSON) | Configures, switches, or clears the board's Wi-Fi credentials (`ssid`, `password`, `action`: `connect` / `switch` / `forget`) for future smart-home integrations. Credentials are stored only in ESP32 NVS and never readable back over BLE. |
| `Device Status` | Read / Notify (JSON) | Reports active `card_type`, BLE/Wi-Fi connection state, connected SSID (never password), IP address, and last refresh timestamp. |

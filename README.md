# SleepFlow — Smart Sleep Cycle Planner & Alarm App

**SleepFlow** is an offline-first sleep planning and alarm application designed to help users schedule their bedtime and wake-up times around estimated **90-minute sleep cycles**.

> **Important Note:** Sleep cycles vary naturally between individuals and across the night. SleepFlow provides **mathematical estimates** for planning purposes—it does not detect actual sleep stages (light, deep, or REM sleep) and does not replace medical advice.

---

## What's Inside This Repository

This repository contains two complete implementations of **SleepFlow**:

1. **Cross-Platform App (Root — Expo / React Native / TypeScript)**
   - Runs on **Android**, **iOS**, and **Web** via Expo Router.
   - Local persistence with `AsyncStorage` and alarm scheduling via `expo-notifications`.
2. **Native Android App (`SleepFlowAndroid/` — Kotlin / Jetpack Compose)**
   - Built with **Material 3** (custom nighttime design system), **MVVM**, **Room Database**, **DataStore**, **Navigation Compose**, and **Android `AlarmManager`**.
   - Includes a dedicated lockscreen-capable `AlarmRingingActivity` and `BootReceiver` for reboot restoration.

---

## Key Features

- **Onboarding:** Short introduction covering sleep planning, cycle estimates, latency, and preferred sleep duration (skippable, stored locally so it only appears once).
- **Home Dashboard:** Time-of-day greeting, current date, next scheduled alarm card, quick **Plan My Sleep** action, planned duration summary, and compact sleep-cycle timeline.
- **Smart Sleep Calculator (2 Modes):**
  - **When should I wake up?** Enter planned bedtime + sleep latency (default `15 min`) to calculate wake-up windows for **3, 4, 5, and 6 cycles**.
  - **When should I sleep?** Enter desired wake-up time + sleep latency to calculate recommended bedtimes.
  - Handles midnight transitions, date rollover, 12-hour/24-hour formats, and custom cycle lengths (default `90 min`).
- **Calculation Results & Timeline:** Circular sleep progress ring, horizontal cycle timeline showing bedtime, estimated sleep onset, and wake-up time, with one-tap alarm creation.
- **Smart Alarms:** Create, edit, delete, enable/disable, repeat weekdays, custom labels, sounds, vibration, and snooze durations.
- **Sleep Insights:** Weekly/monthly/yearly *planned* sleep statistics (average planned duration, bedtime, wake-up time, schedule consistency, and custom purple bar chart) derived strictly from saved sleep plans.
- **Settings:** Dark mode (default) and Light mode, 12h/24h format, default sleep latency, cycle duration, preferred duration, alarm sound, snooze, vibration, and permission shortcuts.

---

## How It Works

### Sleep Cycle Math

Using default values (`latency = 15 min`, `cycle = 90 min`):

- **Mode 1 — When should I wake up?**
  - `estimatedSleepOnset = plannedBedtime + latency`
  - `wakeUpTime = estimatedSleepOnset + (cycles × cycleDuration)`
  - *Example:* Bedtime `23:00` + `15 min` latency → onset `23:15` → 3 cycles: `03:45`, 4 cycles: `05:15`, 5 cycles: `06:45`, 6 cycles: `08:15`.
- **Mode 2 — When should I sleep?**
  - `estimatedSleepOnset = desiredWakeUpTime - (cycles × cycleDuration)`
  - `bedtime = estimatedSleepOnset - latency`

### Alarm Scheduling

- **Native Android (`SleepFlowAndroid/`):** Uses `AlarmManager.setAlarmClock(...)` when `SCHEDULE_EXACT_ALARM` is granted on Android 12+ (with an honest `setAndAllowWhileIdle` fallback if denied). Triggered alarms launch `AlarmForegroundService` (audio + vibration + high-priority notification) and `AlarmRingingActivity` (Snooze / Stop). `BootReceiver` reschedules enabled alarms after reboot, time changes, or timezone changes.
- **Expo App (Root):** Uses `expo-notifications` (`DATE` triggers for one-time alarms and `WEEKLY` triggers for repeating weekday alarms).

---

## Tech Stack

### Root Expo App (`/`)
- **Framework:** Expo SDK 58, React Native, TypeScript
- **Navigation:** Expo Router (file-based tabs & modals)
- **Storage:** `@react-native-async-storage/async-storage`
- **Alarms / Notifications:** `expo-notifications`
- **Visuals:** `expo-linear-gradient`, `react-native-svg`, `expo-haptics`

### Native Android App (`/SleepFlowAndroid`)
- **Language & UI:** Kotlin, Jetpack Compose, custom Material 3 theme
- **Architecture:** MVVM + Unidirectional Data Flow (`StateFlow`)
- **Navigation:** Navigation Compose
- **Storage:** Room Database (`AlarmEntity`, `SleepPlanEntity`) + Jetpack DataStore
- **Alarms:** `AlarmManager`, `BroadcastReceiver`, Foreground Service, `BootReceiver`
- **Min / Target SDK:** Android 8.0 (API 26) → Android 15 (API 35)

---

## Getting Started

### Running the Expo App (Root)

```bash
# 1. Install dependencies
npm install

# 2. Start the Expo dev server (scan QR code with Expo Go on your phone)
npx expo start

# Or run the web preview
npx expo start --web
```

To build a standalone Android `.apk` in the cloud with EAS (no Android Studio required):

```bash
npx eas-cli@latest build -p android --profile preview
```

### Running the Native Android App (`SleepFlowAndroid/`)

1. Open `SleepFlowAndroid/` in **Android Studio**.
2. Wait for Gradle sync to complete.
3. Select an Android emulator (API 26+) or a physical device with USB debugging enabled.
4. Click **Run (`▶`)** or build a debug APK with:
   ```bash
   ./gradlew assembleDebug
   ```

---

## Privacy & Offline Design

SleepFlow requires **no account**, **no internet connection**, and **no cloud sync**. All alarms, sleep plans, and preferences are stored locally on the device.

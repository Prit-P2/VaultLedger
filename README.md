# VaultLedger

VaultLedger is an offline-first personal finance app for Android. It combines a
transaction ledger, savings goals, currency conversion, and financial
calculators in a single Jetpack Compose interface.

## Features

- **Transaction ledger** - Record income and expenses, filter by category or
  transaction type, search entries, and view spending breakdowns.
- **Savings goals** - Create goals, track deposits and withdrawals, and optionally
  add contributions directly to the ledger.
- **Financial calculators** - Calculate margins and markup, compound growth,
  loan/EMI payments, ROI/CAGR, taxes/tips/splits, and 50/30/20 budgets.
- **Currency tools** - Convert across supported currencies and update exchange
  rates from the internet when available.
- **Offline support** - VaultLedger stores transactions, goals, preferences,
  and cached rates locally with Room and DataStore.
- **Responsive UI** - Navigation adapts between a bottom bar on phones and a
  navigation rail on larger screens.

## Tech Stack

- Kotlin
- Jetpack Compose and Material 3
- AndroidX Navigation
- Room
- DataStore Preferences
- Kotlin Coroutines
- Gradle Kotlin DSL
- KSP

## Requirements

- Android Studio with the Android SDK
- JDK 11 or newer
- Android SDK 36
- An Android device or emulator running API 24 or newer

## Getting Started

1. Clone the repository:

   ```bash
   git clone https://github.com/Prit-P2/VaultLedger.git
   cd VaultLedger
   ```

2. Open the project in Android Studio.

3. Sync Gradle when prompted.

4. Run the `app` configuration on an emulator or connected device.

You can also build and install from the command line:

```bash
./gradlew assembleDebug
./gradlew installDebug
```

The debug APK is generated at
`app/build/outputs/apk/debug/app-debug.apk`.

## Exchange Rates

VaultLedger includes built-in fallback currency rates. Live rates can be
refreshed while the device is online. The app tries
`open.er-api.com` first and then falls back to the jsDelivr currency API.
The last successful result is cached locally for offline use.

No API key is required for currency synchronization.

## Optional Environment Configuration

The project includes `.env.example` for optional secrets. The Gradle Secrets
plugin reads local `.env` values when present:

```bash
cp .env.example .env
```

Add secrets only if you enable a feature that uses them. `.env` is ignored by
Git, so secrets are not added to source control.

## Testing

Run the JVM unit tests with:

```bash
./gradlew testDebugUnitTest
```

Run Android instrumentation tests with an emulator or connected device:

```bash
./gradlew connectedAndroidTest
```

## Project Structure

```text
app/src/main/java/com/example/
├── data/       Room entities, DAO, repository, preferences, and rate sync
├── domain/     Currency catalog and financial calculator logic
├── ui/         Navigation, view models, screens, components, and theme
└── MainActivity.kt
```

## Privacy

Transactions, goals, preferences, and cached exchange rates are stored on the
device. Live exchange-rate requests are sent to third-party rate providers only
when a user initiates or an app flow requests synchronization.

## License

Licensed under the [MIT License](LICENSE).

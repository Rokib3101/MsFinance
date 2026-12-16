# MS Finance

A privacy-first personal finance app for Android. Everything stays on your device.

**Tools:** Personal Finance (wallets, income / expense / transfers, insights, profit & loss, assets & net worth, trash),
Cash Counter, Price Comparator, Shopping List (with "record as expense"), PIN + biometric lock, JSON/CSV backup.

## Build

Requirements: Android Studio (current stable) or JDK 17+ with the Android SDK (API 37).

```bash
./gradlew assembleDebug          # debug APK  -> app/build/outputs/apk/debug/
./gradlew testDebugUnitTest      # unit tests
./gradlew assembleRelease        # needs signing properties, see below
```

Release signing (keep these in `~/.gradle/gradle.properties`, never in the repo):

```
RELEASE_STORE_FILE=/path/to/your.jks
RELEASE_STORE_PASSWORD=...
RELEASE_KEY_ALIAS=...
RELEASE_KEY_PASSWORD=...
```

## Upgrading from the previous version

The `applicationId` is unchanged (`com.rokib3101.msfinance`) and the JSON file names / field names are identical,
so installing this build over the old one keeps all existing data. An old plain-text PIN is converted to a salted
hash the first time the app starts. Backups made by older versions can be restored, and new backups use the same
format (version 4).

## Project layout

```
core/      format (Bangla digits, ৳ money), math (expression parser), security (PIN, biometrics), storage (atomic JSON)
data/      model, repo (finance / assets / shopping + pure Ledger math), backup (JSON codec, CSV, SAF import/export), prefs
ui/        theme, components, navigation, one package per feature, viewmodel
```

* One `AppContainer` (created in `MsFinanceApp`) owns the repositories, so every screen sees the same state.
* Repositories change state under a mutex and persist before publishing, so wallet balances and transactions
  cannot drift apart.
* Pure logic (`ExpressionParser`, `Bangla`, `Money`, `Ledger`, `Csv`, `PinHasher`, `BackupCodec`) has unit tests in `app/src/test`.

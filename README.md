# Hriday Calculator Pro

**Powered by Hriday Studio**  
Application ID: `com.hriday.calculatorpro`

An offline-first Android calculator and multi-utility suite built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Room**, **DataStore**, and **Google AdMob** (with Google UMP Consent Management).

> Note: Zero AI / LLM / chatbot APIs are included. All 171+ calculators execute deterministically on-device.

---

## Key Features

- **Premium Dark & Light UI**: Obsidian-indigo dark theme, crisp pearl light theme, glassmorphic cards, **Purple + Cyan** default branding, plus 5 selectable accent gradients.
- **Bilingual (English + বাংলা)**: Instant runtime switching between English and Bengali UI strings, optional Bengali numerals (`০-৯`), and dual Gregorian + revised Bangladesh Bangabda date display.
- **Basic & Scientific Calculator**: Recursive-descent expression engine supporting `+`, `-`, `×`, `÷`, `%`, `^`, `√`, `∛`, `!`, parentheses, implicit multiplication, `sin`/`cos`/`tan`/inverse, `ln`/`log`, `π`, `e`, DEG/RAD toggle, scientific notation toggle, live result preview, memory bar (`MC`, `MR`, `M+`, `M-`), copy/paste/share, haptics, and key sound effects.
- **171 Distinct Functional Calculators** across 12 categories:
  - Core & Math (16), Statistics (12), Finance & Loan (18), Business & Tax (16)
  - Currency & BDT Money (13), Bangladesh Land Measurement (12), Gold & Jewelry (10)
  - Construction & Home (16), Unit Converters (18), Geometry (14), Date & Study (14), Health & Physics (12)
- **Bangladesh Special Hub**: Decimal/Katha/Bigha/Acre/Gonda, Bhori/Ana/Roti/Point/Gram & gold pricing, BDT note counter, bKash/Nagad/Rocket cashout fee estimator, BD residential electricity slab bill, BD salary breakdown, BD income tax slab estimator, NCTB 5.0 GPA, mobile recharge, remittance 2.5% incentive, and more.
- **Smart Utilities**: Searchable Room history with pin/delete/reuse, favorites, PDF & TXT export via zero-permission `FileProvider`, JSON Backup & Restore via Storage Access Framework, optional salted SHA-256 4-digit PIN App Lock, daily calculation stats, and Home Screen Quick Widget.
- **Google AdMob + UMP Consent**: Banner, Native, frequency-capped Interstitial (never interrupts number entry), and Rewarded 24h ad-free unlock. Uses official Google test IDs by default.

---

## Project Structure

```
app/src/main/java/com/example/
├── ads/          # AdConfig, AdManager (UMP + AdMob), Banner & Native Composables
├── calculator/   # ExpressionEngine (basic + scientific recursive-descent parser)
├── components/   # Reusable GlassCard, GradientActionButton, ToolCardRow, etc.
├── database/     # Room entities, DAOs, HridayDatabase
├── navigation/   # AppRoutes constants
├── repository/   # CalculatorRepository + JSON Backup/Restore
├── screens/      # Home, Calculator, Tools, ToolDetail, History, Settings, About, AppLock
├── settings/     # DataStore SettingsRepository, ThemeMode, AccentTheme, AppLanguage
├── tools/        # 171 distinct calculator tools organized into 12 category files
├── ui/           # MainViewModel + theme/ (Color, Type, Theme)
├── utils/        # NumberFormatter, BengaliDateUtils, AppStrings, ExportUtils, FeedbackHelper
└── widget/       # QuickCalcWidgetProvider home screen widget
```

---

## AdMob Production Configuration

`release` builds in `app/build.gradle.kts` are pre-configured with your AdMob unit IDs:
- Banner: `ca-app-pub-7020708438639987/2847623099`
- Interstitial: `ca-app-pub-7020708438639987/4928428311`
- Rewarded: `ca-app-pub-7020708438639987/9965208558`
- Native: disabled in release until `ADMOB_NATIVE_ID` is supplied

`debug` builds automatically use official Google **test** Ad Unit IDs so testing never triggers invalid traffic.

Before publishing a release build, supply your AdMob **App ID** (the `~` ID from AdMob -> App settings) via Gradle properties or CI flags:

```bash
./gradlew bundleRelease \
  -PADMOB_APP_ID=ca-app-pub-7020708438639987~XXXXXXXXXX
```

(You can also override `ADMOB_BANNER_ID`, `ADMOB_INTERSTITIAL_ID`, `ADMOB_NATIVE_ID`, and `ADMOB_REWARDED_ID` the same way.)

---

## Build & Run Instructions

### 1. Run Unit Tests
```bash
./gradlew :app:testDebugUnitTest
```

### 2. Build Debug APK
```bash
./gradlew assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### 3. Build Signed Release APK / AAB
1. Generate your upload keystore (keep it safe and out of Git):
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
2. Export signing environment variables:
   ```bash
   export KEYSTORE_PATH=/path/to/my-upload-key.jks
   export STORE_PASSWORD=your_store_password
   export KEY_PASSWORD=your_key_password
   ```
3. Build release APK or Google Play App Bundle:
   ```bash
   ./gradlew assembleRelease
   ./gradlew bundleRelease
   ```
   Outputs:
   - APK: `app/build/outputs/apk/release/app-release.apk`
   - AAB: `app/build/outputs/bundle/release/app-release.aab`

---

## GitHub Upload Instructions

```bash
git init
git add .
git commit -m "Initial release: Hriday Calculator Pro v1.0.0"
git branch -M main
git remote add origin https://github.com/<your-username>/hriday-calculator-pro.git
git push -u origin main
```

Make sure `.gitignore` excludes `*.jks`, `*.keystore`, `.env`, and `local.properties`.

---

Built by **Hriday Studio**.

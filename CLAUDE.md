# FlowerWorld

Android app in Kotlin + Jetpack Compose. Package: `com.example.flowerworld`.
Communication with the user: in Russian.
Code comments, KDoc, commit messages and this file: in English.

## App idea
A plant tracker. The user adds their own plants and the app reminds them when a plant needs watering.
- The user enters everything themselves: plants, names (species and a personal name), photos, watering period (set per plant by the user), fertilizers, growth-stage photos, notes, etc.
- Watering reminders are the core feature. They are **local notifications** (`AlarmManager` / `WorkManager`), not push: the schedule is known on the device, so FCM is not needed for them.
  - Honor/Huawei firmwares kill background work aggressively: use exact alarms (`setExactAndAllowWhileIdle`, `SCHEDULE_EXACT_ALARM` on Android 12+), reschedule on `BOOT_COMPLETED`, ask for `POST_NOTIFICATIONS` on Android 13+, and show a hint about battery optimization / autostart. Verify reminders on the test device early.
- Photos are stored as compressed files in app storage; the database keeps only the path/id. This keeps backup simple.
- Stage 1 (first): the app works fully offline; the only server feature is **backup/restore** of the user's data (accounts exist only for that).
- Stage 2 (much later): a social part. Users connect by direct invitation (QR code or direct link, i.e. App Links on our own domain) and can view each other's plants and care history. This needs per-user access rules between accounts.
- Local plant catalog (done, text only): the search tab shows only the offline plant guide. The online Trefle search (`feature/onlinesearch/`, `TreflePlantCatalog`, `OnlineCatalogRepository`) is built but hidden on purpose; it can be shown again next to `GuideSearch`. A bundled read-only database of common plants (houseplants first) with care data (watering per season, light, soil, pot, diseases, toxicity, descriptions, localized names), searchable offline and used to prefill the watering interval when adding a plant. Care data comes from public sources (extension services, botanical gardens, PFAF, FAO EcoCrop, ASPCA and others), collected in our own words; the terms of these sources were not checked for commercial use.
  Implementation: `assets/plant_db.json` (980 plants, 14 care fields, descriptions in en + ru + uk + pl + be) is built by `tools/plant_db/build_plant_db.py`; never edit it by hand. Format and codes: `tools/plant_db/SCHEMA.md`, state of the data and known gaps: `tools/plant_db/STATUS.md`. A value without a source stays null and the app shows "No data"; never invent one. `SpeciesJson` parses it (each code is an enum with `code` in `SpeciesTraits.kt`, its label in `ui/labels/SpeciesLabels.kt`), `AssetSpeciesCatalog` loads and searches it in memory; `SpeciesJsonTest` reads the whole file. A new code needs an enum entry and a string in five languages.
  Names: `assets/plant_names.json` (ru/uk/pl/be names and search aliases, built by `tools/build_plant_names.py` + `tools/plant_names_other.txt`; written by hand and NOT reviewed by native speakers; the user sends corrections as bugs are found, and an alias must be a real equivalent in its own language, not a copy of the Russian one).
  User plants keep only the link `Plant.speciesId` (Room v5) and show the current guide data; the watering interval the user set is never overwritten, the plant screen offers the recommended one. The plant type on the plant screen is a button that opens the same species page as the search (without "Add to my plants"); the pencil next to it changes or removes the link. The add-plant form has the same `SpeciesSection`: a choice there fills in the title and the watering interval but keeps what the user typed (`AddPlantUiState.withSpecies`). The guide tab, species screen, care guide and species picker live in `feature/guide/`. Photos are not included yet.
  The old catalog (Luminoid, CC BY-NC-SA 4.0, non-commercial) is only kept in `tools/backup/plant_catalog_v1/` and must not return to the app.
- Future, ON PAUSE (do not start without the user's command): identifying a plant by photo directly on the device (TFLite model for the catalog species). It needs a training set of houseplant photos with usable licences (iNaturalist/GBIF/Commons) and training on a GPU; accuracy must be tested on the user's real photos. Interim idea: the online Pl@ntNet API (free, 500 identifications/day).
- The backend is not chosen yet (see below). Candidates: Supabase (relational model + RLS fits the social stage), Firebase (cheapest for photos at small scale, has FCM), or self-hosted Supabase/PocketBase on a VPS later.

## Environment
- Android Studio + SDK: `C:\Users\Longs\AppData\Local\Android\Sdk` (set in `local.properties`, which is not tracked by git; a git worktree does not have it, so pass `ANDROID_HOME` instead).
- JDK: use the one bundled with Android Studio; set it before calling Gradle:
  `JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"`.
- Versions: AGP 9.5.0, Kotlin 2.2.10, Compose BOM 2026.02.01 (see `gradle/libs.versions.toml`).
- Git: branch `main`, remote `origin` = https://github.com/TheHumankind/FW.git.
  Run `git push` only when the user asks for it.

## Commands
```bash
./gradlew assembleDebug      # build
./gradlew installDebug       # build and install on the connected device
adb devices -l               # check the device
adb shell am start -n com.example.flowerworld/.MainActivity   # launch the app
```
`adb` lives in `<sdk>\platform-tools`; it is not on PATH.

The release build (`assembleRelease`) is shrunk by R8 (3 MB instead of 23) and can crash where the debug build works: always install
and launch it on the phone. It has no signing config yet; the APK given to the user is signed with the local debug key by hand
(`zipalign`, `apksigner`), so it updates the installed app and keeps its data. Google Play needs a real key.

## Test device
Huawei YAL-L21 (Nova 5T / Honor 20, Android 10), connected over USB, USB debugging enabled.
It **has Google services** (Play Services), so FCM and Google sign-in can be tested on it.
Do not assume every target user has them: newer Huawei/Honor devices may not.

## Architecture (agreements)
- MVVM + unidirectional data flow: Compose screen -> `ViewModel` with `StateFlow<UiState>` -> repository.
- Layers: `ui`, `data`, and `domain` when needed. Packages by feature (`feature/<name>/`).
- A single `app` module until there is a reason to split it.
- Packages: `domain/` (models, repository and storage interfaces, use cases; no Android types), `data/` (implementations: repositories, file storage, fake data), `di/` (manual `AppContainer`, ViewModel factories), `feature/<name>/`, `ui/components`, `navigation/`.
- Navigation: Navigation Compose with string routes (`navigation/AppNavigation.kt`); every route has its own ViewModels.
- ViewModels get dependencies from `AppContainer` through `containerViewModelFactory`, the only way to build one (`createSavedStateHandle()` works inside it for navigation arguments, see `DiagnosisViewModel.Factory`); `FlowerWorldApp` owns the container.
- UI state: a ViewModel that owns its state extends `UiStateViewModel`; one that derives it from repository flows ends with `stateInViewModel(this, initial)`. States are named `Loading` / `Success` / `NotFound` (no such entity) / `Error` (reading failed).
- A screen is a stateful `XxxScreen`/`XxxViewer` that talks to the ViewModel plus a private stateless `XxxContent` with a preview. Parameters: data and event lambdas first (required), then `modifier`, then `viewModel`.
- `ui` and `feature` never import `data` (only the fake previews data) and `domain` never knows codes of an external API.
- Search in names goes through `normalizeForSearch` (`domain/model/SearchText.kt`); lengths of days come from `IntervalUnit`, the current season from `Season.current()`.
- Formatting: no trailing comma before a closing bracket, no unused imports.
- Reminders: `reminder/` (`ReminderScheduler` keeps one exact daily alarm at the time chosen in the settings, 09:00 by default; `ReminderReceiver` shows one summary notification "to water today / overdue / sick, need care" (`DailySummary`) and re-arms the next day; `BootReceiver` sets the alarm again after a reboot and a change of the clock or time zone). `FlowerWorldApp` keeps alarms in sync with the database.
- Online plant search (currently hidden): `feature/onlinesearch/` over `OnlineCatalogRepository`; `data/remote/TreflePlantCatalog` (Trefle API, CC-BY-4.0, free token `TREFLE_TOKEN` in `local.properties`/gradle properties -> `BuildConfig`, never committed). Picking a result opens add-plant with the title prefilled. Attribution "Data: Trefle.io (CC-BY-4.0)" must stay on the screen.
- Settings and one-time flags live behind `SettingsRepository` (`PrefsSettingsRepository`, SharedPreferences for now; move to DataStore when real settings arrive).
- Backup: `BackupRepository` (`LocalBackupRepository`) saves plants, photos and settings as one zip (`data/backup/`: `data.json` + `photos/`) to a folder the user picks with the system folder picker, so it survives uninstalling. Manual in the settings (`BackupSection`), automatic once a day from `ReminderReceiver` right after the notification; the 3 newest automatic files are kept, manual ones are never deleted. Restoring replaces all data. A new column of an entity or a new setting must be added to `BackupJson` as an optional field (a change that old versions would misread needs a new `FormatVersion`).
- Photos: picked with the system photo picker (no permission), compressed by `PhotoStorage` (`FilePhotoStorage`: JPEG, max 800 px, `files/photos/`); a plant keeps only the path.
- Plants live behind `PlantRepository`; `RoomPlantRepository` stores them in Room (`data/local/`: entities `plants` + `plant_photos`, DAO, mappers; sync fields `createdAt`/`updatedAt`/`isDeleted`). The database starts empty; `TestPlants` is only for previews.
- Room schemas are exported to `app/schemas/` (commit them). Changing an entity needs a new database version and a migration.
- Theme, colors, fonts and spacing live in `ui/theme`; strings live in `strings.xml`.
- Design rules:
  - White background and white cards with a thin border (`AppCard`, `cardSurface`); green is only for actions and accents, never for large areas. The cards of the user's plants also have a light shadow, and their watering button is green, yellow (20% of the interval or less left) or red (overdue): `Plant.wateringState`. Cards get the current time from `MainUiState.nowMillis` (refreshed every minute); never remember it in a composable.
  - Corners are 4 / 6 / 8 dp through `MaterialTheme.shapes` (`small` chips, `medium` buttons, fields and menus, `large` cards, dialogs and bars). No own `RoundedCornerShape`.
  - Data is grouped into `AppSection`s (title + content). The gap between sections (`Dimens.SectionSpacing`) is twice the gap under a title (`Dimens.SectionTitleSpacing`).
  - What can be tapped looks like it: `AppButton` (main action), `AppOutlinedButton` (secondary), `AppLinkButton` (opens a page). An editable value is an `AppInfoRow` with a pencil; a tap on the row edits it.
  - Bars and floating controls are glass: `AppGlassScreen` / `AppPageScreen` with `Modifier.glass()` / `floatingGlass()`, blurred by our own `GlassBlur` on the GPU (the system blur needs Android 12, and the Haze library showed stale content on the test device). Content scrolls under them and must use the padding it gets (`bottomPadding` in the footer tabs).
- `ui/components` holds the generic `App*` building blocks (every shared one has the prefix; e.g. `AppMenuBox` for a long-press menu, `AppIntervalField`, `AppFilterChip`), `ui/components/plant` the plant cards, `ui/labels` the `nameRes`/label mappers of domain enums (one place, one import: `ui.labels.nameRes`), `ui/AppLanguageContext.kt` the in-app language switch (`Context.withLanguage` outside Compose) and `appLanguageCode()`.
- Disease guide: `Disease.guide` (`ui/labels/DiseaseGuide.kt`) gives the texts of a disease page, null for diseases without one (`Disease.hasPage` tells whether there is a page at all: known symptoms are enough); the texts are in `strings_diseases.xml` of every language. The species page links to `DiseaseScreen`, and the catalog tab (`GuideSearch`, scopes All / Plants / Diseases) lists all diseases of `DiseaseSymptoms`; a disease without texts shows only its symptoms. Only the 12 most common diseases of houseplants are covered.
- Hospital: `Plant.illness` (disease + since) marks a sick plant; it stays in `PlantRepository.plants`, `MainViewModel` splits the list into tabs. `feature/hospital/` has the tab and the diagnosis screen (search by disease name or symptom, `domain/model/DiseaseSearch`). What can be diagnosed, in which order, and with which symptoms is `DiseaseSymptoms` (`domain/model/Symptom.kt`): a new `Disease` needs an entry there. The database stores `Disease.code`.
- Filters of the plants tab: `PlantFilters` + `applyFilters` (`domain/model/PlantFilters.kt`), kept in `MainViewModel` until the app restarts. The filter button and the panel that slides out of the footer are `AppFilterControls`, shared with the catalog tab; they are solid white (`floatingSurface`), because the filters were hard to read on glass. "Watered" means more than half of the interval is left; "not toxic" only what the guide calls safe for adults, children and animals.
- Unit tests (JVM, no Android) are in `app/src/test`: `./gradlew testDebugUnitTest`. Pure logic (watering summary, seasons, interval parsing, guide parsing and suggested watering) is covered; keep new pure logic testable the same way.
- Dependency versions live in `libs.versions.toml`. Add libraries only when needed.

### Localization
- Languages: English (default, `res/values/`), Polish (`values-pl`), Belarusian (`values-be`), Russian (`values-ru`), Ukrainian (`values-uk`).
- All user-facing text goes through string resources (`stringResource`); no hardcoded text in code.
- A new string is added to all five `strings.xml` files at once; find the translations yourself, do not ask the user.
- Use `<plurals>` for quantities and positional `%1$s` for substitutions. A ViewModel never returns ready-made strings, only `@StringRes` or a state type.

### ViewModel and global state
- A screen that has state or logic gets its own ViewModel (one screen, one ViewModel, one `UiState`). A screen without logic (e.g. `WelcomeScreen`) does not need one.
- Small components (`AppButton`, `AppTextField`, `AppPasswordField`, etc.) are "dumb": state comes in as parameters, events go out as lambdas. They have no ViewModel.
- Global state does not live in a ViewModel or in global variables (`object` holding a `var` is forbidden). It lives in singleton repositories; screen ViewModels subscribe to them via `Flow`/`StateFlow`.
  - User settings (theme, language, etc.): `DataStore` + `SettingsRepository`; applied from the top: the `RootViewModel` passes the values to `FlowerWorldTheme`.
  - Current user and session: `SessionRepository` with `StateFlow<User?>`.
  - App data: Room as the single source of truth (local-first).
- Repositories are created once per app. While there are few screens, use a manual `AppContainer`; pick a DI library (Koin or Hilt) when the first real shared state appears, and only on the user's command.

### The server will come, but not right away
For now we work with templates and local data. The code must be ready for a server:
- Screens and ViewModels depend on a repository interface, not on a data source.
  First fake data, then Room, later a network implementation.
- Keep the domain model, the Room entity and the future network DTO separate, with mappers between them.
- Local-first: the UI reads only from the local database; the server later just syncs it.
- Entity ids are string UUIDs, not auto-increment.
- Tables get sync fields from the start (modification time, deleted flag).
- UI state must provide `Loading` / `Success` / `Error`.

### What we do NOT add without the user's command
Firebase, our own server, Google services (the read-only Trefle plant catalog search is allowed: the user asked for it). The backend choice is postponed until the local MVP
(Room, screens, reminders) works. Keep all server access behind repository interfaces (e.g. `SyncRepository`)
so any backend can be plugged in later by one new class; do not tie the code to Firestore-specific features.

## Test data
- `data/fake/TestPlants.kt` and `app/src/main/res/drawable-nodpi/test_plant_1..3.webp`: made-up plants and photos (800 px wide, WebP q75), used only by previews.
  They are not real user content.

## Checkpoints
- [x] Android Studio and SDK installed, `adb` works
- [x] Project created (Empty Activity, Compose), `assembleDebug` passes
- [x] App installed and launched on the phone
- [x] Git repository created, first commit, remote added
- [x] Feature branch `claude/android-app-first-feature-9ead0f` pushed to GitHub and merged into `main`
- [x] Theme (palette, font, light by default), localization (5 languages)
- [x] Components: `AppButton`, `AppOutlinedButton`, `AppLinkButton`, `AppTextField`, `AppPasswordField`, `AppFooter`, `AppIconButton`, `AppTopBar`, `AppPhotoPicker`, `PlantCard`
- [x] Screens: welcome, login form, main (footer only); state-based navigation
- [x] User describes the app idea (plant tracker, see "App idea")
- [x] Skeleton: repository interface + in-memory implementation, Navigation Compose, add-plant flow with photo storage
- [x] Room and local data (plants and photo paths survive restarts)
- [x] Watering reminders: `ReminderScheduler` (exact alarms), notification with a "Watered" action, reschedule on boot (`reminder/`); `Plant.lastWateredAt` (Room v2)
- [x] Plant info screen opened by tapping a plant card
- [x] Long-press menu on a plant card ("Watered", "Dead"); dead plants (`Plant.diedAt`, Room v3) go to the graveyard tab
- [x] Footer tabs: graveyard, hospital, plants (center), plant guide, app settings
- [x] Battery optimization / autostart hint dialog (`ReminderHintDialog`, `ReminderSettings`; shown once via `SettingsRepository`)
- [x] Reminders verified on the Honor: fire on time with the screen off, "Watered" action reschedules, alarms restored after reboot without opening the app
- [x] Hospital tab for sick plants (`Plant.illness`, Room v6), diagnosis by symptoms, daily care reminder in the summary
- [x] Local backup and restore: manual and automatic (daily, together with the reminder)
- [ ] Backend choice and server integration (later)
- [ ] Emulator system image (download was interrupted; optional, a phone is available)

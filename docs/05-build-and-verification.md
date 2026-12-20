# 05 — Build & Verification

## Project Identifiers

- **App Name:** `Burn It` (`app/src/main/res/values/strings.xml`, `settings.gradle.kts`, `metadata.json`)
- **Application ID:** `com.aistudio.burnit.kqfmxv` (`app/build.gradle.kts`)
- **Namespace:** `com.example` (kept unchanged to match source package structure)
- **SDK Levels:** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`
- **Build System:** Gradle Kotlin DSL with Version Catalog (`gradle/libs.versions.toml`) and Jetpack Compose

## Lean Dependency Profile

Because **Burn It** requires zero cloud, database, or networking features, unused template dependencies were commented out in `app/build.gradle.kts` to keep the APK small and build times fast:

- **Active runtime deps:** Compose BOM, `activity-compose`, `material3`, `material-icons-core` & `extended`, `ui`, `ui-graphics`, `ui-tooling-preview`, `core-ktx`, `lifecycle-runtime-*`, `lifecycle-viewmodel-compose`, and `kotlinx-coroutines`.
- **Disabled template deps:** Room, Retrofit, OkHttp, Moshi, Firebase AI / App Check, and KSP compiler hooks.

## Common Gradle Commands

Run from the repository root:

```bash
# Compile and build the debug APK
./gradlew :app:assembleDebug

# Run local JVM unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build release bundle (requires release keystore env vars)
./gradlew :app:bundleRelease
```

## Manual QA Checklist

- [ ] **First launch:** Opens directly onto dark charcoal background with slow-drifting embers/dust motes behind the centered cream paper card.
- [ ] **Empty state:** Placeholder `"What's weighing on you today?"` displays in Newsreader serif; **Burn It** button is visually muted and non-clickable.
- [ ] **Input & cap:** Typing enables **Burn It**; tapping anywhere on the paper focuses the field; input caps cleanly at 300 characters and shows a subtle `200/300` counter at 200+.
- [ ] **Keyboard handling:** Soft keyboard opens without covering the **Burn It** button or clipping against system bars.
- [ ] **Burn ritual:** Tapping **Burn It** fires subtle haptic feedback, hides the keyboard, disables controls, curls/lifts the paper, sweeps the glowing ember front upward, darkens text to ash, emits trailing char edge + 7 curling smoke ribbons + plumes + sparks + ash flakes, and plays the fading crackle sound (~2.5s).
- [ ] **Post-burn closure:** Paper completely disappears, note text is wiped from memory, and `"It's ash now. Rest well."` fades in beneath a gently breathing ember dot.
- [ ] **Reset:** Tapping **Write another** returns cleanly to a fresh blank sheet with a new burn variation seed.
- [ ] **Ephemerality:** Backgrounding/restarting the app never restores previously written or burned notes.
- [ ] **Large screens:** Paper card stays centered and capped at `520.dp` width on tablets and foldables.
- [ ] **Launcher icon:** Custom curling-paper-and-flame adaptive icon displays cleanly across launcher masks with no default green Android icon.

## Ideas for Future Iterations

- Optional quiet mute toggle (only if requested) for silent bedside environments.
- Alternative burn origin based on where the user taps or holds on the paper.
- Subtle procedural wind sway reacting to device tilt/accelerometer (still zero persistence).
- Localized string translations beyond English.

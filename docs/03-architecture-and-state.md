# 03 — Architecture & State

## Philosophy

Because **Burn It** is a single-screen, zero-persistence learning prototype, it avoids unnecessary boilerplate (no ViewModel factories, no repositories, no Hilt/Koin, no Navigation Compose). Every moving part is small, pure, and readable in one sitting.

## Source & Resource Layout

```text
.
├── metadata.json                           # AI Studio platform name & description
├── settings.gradle.kts                     # rootProject.name = "Burn It"
├── docs/                                   # End-to-end Idea to Build documentation
└── app/
    ├── build.gradle.kts                    # Lean Compose-only runtime dependencies
    └── src/main/
        ├── AndroidManifest.xml             # allowBackup="false", zero permissions
        ├── java/com/example/
        │   ├── MainActivity.kt             # Edge-to-edge host rendering BurnItScreen
        │   └── ui/
        │       ├── BurnState.kt            # BurnPhase enum + deterministic particle models
        │       ├── PaperBurnCanvas.kt      # Burn front math, texture, fire/smoke/ash drawing
        │       ├── BurnItScreen.kt         # Single screen, animations, haptics, MediaPlayer
        │       └── theme/
        │           ├── Color.kt            # Charcoal, paper, ember, and ash palette
        │           ├── Type.kt             # Bundled Newsreader + Inter typography
        │           └── Theme.kt            # Dark-only Material 3 theme & shapes
        └── res/
            ├── font/
            │   ├── inter.ttf
            │   └── newsreader.ttf
            ├── raw/
            │   └── burn_crackle.wav        # Synthesized 2.85s fireplace crackle audio
            ├── drawable/
            │   ├── ic_launcher_background.xml
            │   ├── ic_launcher_foreground.xml
            │   └── ic_burnit_foreground_*.jpg
            ├── mipmap-*/                   # Non-adaptive square & round launcher PNGs
            └── values/
                ├── strings.xml             # App name, prompts, labels, content descriptions
                └── themes.xml              # NoActionBar base theme
```

## State Machine (`BurnPhase`)

All runtime state is held inside `BurnItScreen` via `remember` (never `rememberSaveable`):

| State variable | Type | Purpose |
| :--- | :--- | :--- |
| `noteText` | `String` | Current user worry (`0..300` chars); wiped to `""` on burn end |
| `phase` | `BurnPhase` | `WRITING`, `BURNING`, or `ASH` |
| `burnSeed` | `Int` | Incremented on **Write another** so every burn has fresh variation |
| `burnProgress` | `Animatable<Float>` | Smooth `0f -> 1f` driver for the 2.5s burn timeline |
| `ambientTime` | `Float` | Infinite `0f -> 1f` loop (24s cycle) for background embers & dust |
| `activePlayer` | `MediaPlayer?` | Active crackle audio instance, released on completion/dispose |

### Transition Rules

- **`WRITING` → `BURNING`**: Allowed only when `noteText.isNotBlank() && phase == BurnPhase.WRITING`. Triggers haptic feedback, clears focus, hides the soft keyboard, and launches the burn coroutine.
- **`BURNING` (uninterruptible by UI)**: Text field sets `readOnly = true` and `enabled = false`; **Burn It** button sets `enabled = false` and fades out during the first 22% of the burn.
- **`BURNING` → `ASH`**: Once `burnProgress` hits `1f`, `MediaPlayer` stops and releases inside `finally`, `noteText` is overwritten with `""`, `burnProgress` snaps back to `0f`, and `phase` transitions to `BurnPhase.ASH`.
- **`ASH` → `WRITING`**: Tapping **Write another** triggers a light haptic tick, ensures `noteText = ""`, bumps `burnSeed`, and crossfades back to a blank paper sheet.

## Deterministic Particle Models (`BurnState.kt`)

Pre-computing particle data inside `remember(burnSeed)` ensures **zero allocations per animation frame** and predictable, smooth rendering:

- `EmberParticle` (42): Rising sparks spawned along the moving burn edge with sway frequency, drift, lifetime, and radius.
- `SmokeWisp` (22): Soft drifting radial smoke plumes rising behind the flame line.
- `AshFlake` (34): Tumbling dark flakes detaching from consumed paper areas with spin and optional fresh glowing speck.
- `AmbientMote` (44): Slow background dust motes (28) and distant glowing embers (16) using integer cycle multipliers so vertical wrapping loops seamlessly with zero visual jump.

## Ephemerality & Privacy Guarantees

1. **In-memory only:** `remember { mutableStateOf("") }` discards data on process death and rotation.
2. **Immediate wipe:** `noteText` is overwritten with `""` the instant the burn finishes.
3. **No OS backups:** `android:allowBackup="false"` in `AndroidManifest.xml`.
4. **Zero permissions:** No `<uses-permission>` entries declared; Compose `LocalHapticFeedback` and local `res/raw` `MediaPlayer` playback require none.

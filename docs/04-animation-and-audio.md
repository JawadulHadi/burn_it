# 04 — Animation & Audio

The burn ritual is the heart of **Burn It**. Everything is driven by a single `Animatable<Float>` (`burnProgress: 0f -> 1f` over **2,500 ms** with `CubicBezierEasing(0.32f, 0.0f, 0.38f, 1.0f)`), layered across both the paper card and an unclipped root overlay Canvas.

## Timeline Choreography (0.0 → 1.0)

| Progress | Time | What happens |
| :--- | :--- | :--- |
| `0.00 – 0.08` | `0.0 – 0.2s` | Match touches bottom-center; ember line fades in; button fades out (`0.00 – 0.22`); crackle audio starts softly |
| `0.08 – 0.70` | `0.2 – 1.75s` | Jagged flame front climbs upward across the paper; heat curls and lifts the sheet; text darkens to brown then char; trailing ash band, smoke plumes, 7 curling ribbons, sparks, and flakes emit continuously |
| `0.68 – 0.86` | `1.7 – 2.15s` | Last scrap of top edge dims and vanishes into ash; crackle audio begins smooth fade-out at `0.72` |
| `0.86 – 1.00` | `2.15 – 2.5s` | Paper is fully gone; remaining smoke wisps and ash flakes dissolve into dark charcoal; ambient hearth glow cools |

## Rendering Layers (`PaperBurnCanvas.kt`)

### 1. Background Atmosphere (Behind Paper)
- **`drawAmbientHearthGlow(burnIntensity)`**: Radial vignette centered slightly above mid-screen (`0.5, 0.44`). Smoothly lerps from warm charcoal (`#211A16`) toward deep ember (`#6B2810`) peaking mid-burn (`sin(progress * PI)`).
- **`drawAmbientMotes(timeFraction, motes, burnIntensity)`**: Draws 44 slow-moving background particles (16 haloed orange embers + 28 subtle ash-light dust motes). Integer `speedCycles` and `swayCycles` ensure seamless 24-second looping, and `sin(wrappedY * PI)` gently fades motes near screen edges.

### 2. Paper Heat Curl (`graphicsLayer` in `BurnItScreen.kt`)
As `curlAmount = (burnProgress / 0.85f).coerceIn(0f, 1f)` progresses:
- Subtle counter-clockwise tilt (`rotationZ` up to `-2.2°`)
- Perspective tilt back from heat (`rotationX` up to `11°`, `cameraDistance = 12f * density`)
- Gentle upward lift (`translationY` up to `-18.dp`) and slight shrinkage (`scaleX = 0.96f`, `scaleY = 0.94f`)
- Paper drop shadow fades away linearly by `progress = 0.55f` so no empty shadow rectangle lingers.

### 3. Organic Burn Front (`computeBurnFrontY`)
Instead of a flat horizontal wipe, the edge combines:
- An arch curve so the **center ignites slightly ahead of the corners**.
- Three harmonic sine waves (`3.1x`, `7.3x`, `13.7x`) animated over `progress` for lively flickering tongues.
- Normalized travel scaled by `progress / 0.78f` with exponent `0.90f` so the entire sheet clears before the smoke finishes fading.

### 4. Clipped Paper, Scorch, Char Edge & Ember Line (`burnPaperClipAndScorch`)
- **Trailing char/ash band**: Drawn just *below* the flame line (`~28.dp` tall with jagged offsets) transitioning from `CharBlack` to `AshDark`, sprinkled with flickering smoldering orange flecks.
- **Unburned paper & text clip**: `clipPath(unburnedPath)` calls `this@drawWithContent.drawContent()` so the **real user text** stays in exact position while:
  - A `112.dp` vertical scorch gradient (`Transparent -> ScorchBrown -> CharBlack`) darkens words to ash ahead of the edge.
  - A `58.dp` backlit orange glow (`EmberDeep -> EmberPrimary -> EmberBright`) bleeds warmly into the paper fiber.
- **Four-layer molten ember edge**: Stacked rounded strokes along `emberEdgePath` (`24.dp` deep glow → `9.dp` primary orange → `3.6.dp` bright amber → `1.4.dp` white-gold core) modulated by a subtle flicker pulse.

### 5. Unclipped Overlay Atmosphere (`drawBurnAtmosphere`)
Positioned accurately over the paper using root-relative bounds measured via `onGloballyPositioned`:
- **22 radial smoke plumes** drifting upward and expanding softly.
- **7 curling smoke wisp ribbons** drawn with opposing cubic Bézier curves, varying widths, heights, and vertical gradient alpha fades.
- **34 crumbling ash flakes** spinning and drifting outward/upward, transitioning from `EmberDeep` with a tiny glowing core into cool `AshDark`.
- **42 rising sparks/embers** swaying with sine breeze curves as they cool from `EmberCore` → `EmberBright` → `EmberPrimary`.

## Synthesized Crackling Audio (`res/raw/burn_crackle.wav`)

- **Format:** Mono, `22050 Hz`, 16-bit PCM WAV (`~125 KB`, `2.85s`).
- **Sound design layers:**
  1. Soft dual low-pass filtered distant hearth rumble.
  2. Gentle modulated band-limited flame air/hiss following a soft arc.
  3. Sparse organic crackle pops (`2.5–9.5 ms` exponential decay bursts).
  4. Fine high-frequency paper-fiber sizzles.
  5. Normalized conservatively (`0.72` peak) with smooth fade-in (`0.22s`) and fade-out (`0.75s`).

### `MediaPlayer` Lifecycle Safety
- Created with `context.applicationContext` inside `runCatching` so missing audio hardware never crashes the app.
- Played at calm base volume (`0.42f`), fading smoothly down inline inside the `animateTo` frame callback (`progress: 0.72f -> 1.0f`)—avoiding per-frame coroutine restarts.
- Always stopped and released inside both a `try/finally` block and a `DisposableEffect` `onDispose` handler to prevent leaks.

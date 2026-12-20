# 02 — Design & UX

## Visual Direction: Warm Charcoal Hearth & Aged Paper

The visual system balances two contrasting tactile surfaces so the worry feels grounded on physical paper while the surrounding screen feels like a dark, quiet room lit by a dying hearth.

- **Mood:** Minimal, warm, restorative, unhurried.
- **No clutter:** No app bars, navigation bars, icons grids, drawers, or secondary actions.
- **Edge-to-edge:** Dark transparent status and navigation bars blend seamlessly into the radial charcoal gradient (`enableEdgeToEdge`).

## Color Tokens (`app/src/main/java/com/example/ui/theme/Color.kt`)

| Role | Token | Hex | Usage |
| :--- | :--- | :--- | :--- |
| Background | `CharcoalNight` | `#12100E` | Deep obsidian charcoal base |
| Hearth glow | `WarmHearthGlow` | `#261710` | Subtle warm ambient center vignette |
| Surface | `CharcoalElevated` | `#1D1916` | Elevated dark container token |
| Disabled control | `CharcoalSoft` | `#28221E` | Disabled **Burn It** button fill |
| Paper base | `PaperCream` | `#F3ECE0` | Aged cream writing sheet |
| Paper border | `PaperEdgeTint` | `#E5DAC8` | Delicate inner stationery hairline |
| Ruled lines | `PaperRuleLine` | `#1C5A4632` | Faint horizontal writing lines |
| Ink | `PaperInk` | `#2A221C` | Typed worry text |
| Placeholder / counter | `PaperInkMuted` | `#8C7E70` | Prompt text and subtle `200+/300` count |
| Primary accent | `EmberPrimary` | `#E86A2C` | **Burn It** button, cursor, ember line |
| Deep ember | `EmberDeep` | `#B83B14` | Outer glow bloom and heated shadow |
| Bright ember | `EmberBright` | `#FFAE4A` | Inner flame highlight and breathing dot |
| Molten core | `EmberCore` | `#FFE199` | Hottest spark and thin edge core |
| Scorch / Char | `ScorchBrown` / `CharBlack` | `#5A2A12` / `#1A1412` | Text darkening & trailing ash ribbon |
| Ash neutrals | `AshLight` / `AshMid` / `AshDark` | `#B9AFA6` / `#7B726B` / `#342D29` | Resting copy, smoke, and ash flakes |

## Typography (`app/src/main/java/com/example/ui/theme/Type.kt`)

Custom Google Fonts are bundled locally in `app/src/main/res/font/` (no downloadable font network dependency):

- **Newsreader** (`res/font/newsreader.ttf`) — Contemplative editorial serif used for the paper note (`19.sp`, `30.sp` line height) and the resting line `"It's ash now. Rest well."` (`30.sp`).
- **Inter** (`res/font/inter.ttf`) — Clean, grounded sans-serif used for the quiet uppercase header (`BURN IT`, wide letter spacing) and button labels (`Burn It`, `Write another`).

## Single-Screen Flow

```text
+-----------------------------------+
|            WRITING                |
|  - Faint "BURN IT" header         |
|  - Centered cream paper card      |
|  - Multiline input (max 300)      |
|  - Rounded "Burn It" button       |
|    (disabled while blank)         |
+-----------------+-----------------+
                  | Tap "Burn It"
                  | (haptic + hide keyboard)
                  v
+-----------------------------------+
|            BURNING (~2.5s)        |
|  - Controls disabled & button     |
|    fades out                      |
|  - Paper curls & lifts slightly   |
|  - Ember front climbs upward      |
|  - Text scorches & chars to ash   |
|  - 7 smoke wisp ribbons + plumes  |
|  - Soft MediaPlayer crackle audio |
+-----------------+-----------------+
                  | Progress reaches 1.0
                  | (noteText wiped to "")
                  v
+-----------------------------------+
|              ASH                  |
|  - Breathing warm ember dot       |
|  - "It's ash now. Rest well."     |
|  - Hairline divider               |
|  - Outlined "Write another" btn   |
+-----------------+-----------------+
                  | Tap "Write another"
                  | (new particle seed)
                  v
              WRITING
```

## Adaptive Layout & Accessibility

- **Safe areas & keyboard:** Uses `WindowInsets.safeDrawing` and `imePadding()` so the paper sheet and **Burn It** button stay comfortable with the soft keyboard open and never collide with notches or gesture bars.
- **Large screens:** Content column is constrained with `Modifier.widthIn(max = 520.dp)` so tablets and foldables keep book-like reading proportions.
- **Touch targets:** Primary actions use `heightIn(min = 56.dp)` (**Burn It**) and `heightIn(min = 52.dp)` (**Write another**); tapping anywhere on the paper card focuses the text field.
- **Semantics & test tags:**
  - `contentDescription` on flame icon (`cd_flame_icon`) and burning Canvas overlay (`cd_burning_paper`).
  - `testTag` identifiers: `worry_input`, `burn_button`, `ash_message_text`, `write_another_button`.
- **Launcher Icon:** Custom adaptive icon combining a curling cream paper corner with a warm amber flame on solid `#181412`, with matching non-adaptive PNGs and circular masks generated across `mdpi` through `xxxhdpi`.

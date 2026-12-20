# 01 — Idea & Concept

## The Idea

**Burn It** is a minimal, single-screen Android app designed as a quiet nightly ritual for letting go of worries. Instead of journaling, analyzing, or storing stressful thoughts, the user writes what is weighing on them onto a sheet of paper and burns it away—watching it char, smoke, and crumble into ash before being permanently discarded from memory.

## Why It Exists

Most wellness and journaling apps reward accumulation: streaks, history logs, cloud backups, accounts, and reminders. That runs counter to the moment a person actually wants at midnight after a hard day:

- **Low friction:** Open the app, write a thought, let it go.
- **Emotional closure:** Physical-feeling visual and auditory cues make "letting go" tangible.
- **Radical ephemerality:** Knowing nothing is saved—not even on the device—encourages complete honesty.

## Target User & Moment

- **When:** Before sleep or right after a stressful event.
- **Duration:** ~30–60 seconds from launch to closure.
- **Mindset:** Tired, overstimulated, wanting calm and simplicity.

## Core Feature Scope

1. **Single-screen paper canvas:** One centered sheet of cream paper on a deep charcoal background with the prompt `"What's weighing on you today?"`.
2. **Short-form input:** Multiline text input capped at **300 characters**, with a subtle counter appearing only once the note reaches **200 characters**.
3. **Burn trigger:** A rounded **Burn It** button below the paper, disabled when blank and during an active burn.
4. **Visceral ~2.5s burn animation:** Organic glowing ember front, text darkening to ash, trailing charred edge, rising curling smoke wisps, drifting sparks, paper heat-curl, and crumbling ash flakes—paired with subtle haptic feedback and a soft crackling fire sound.
5. **Calm resting state:** After the burn completes, the text is wiped from memory and `"It's ash now. Rest well."` fades in with a **Write another** button to reset.
6. **Living atmosphere:** Slow, seamlessly looping warm embers and dust motes drift behind the paper card throughout the ritual.

## Explicit Non-Goals

To protect serenity and keep the project readable as a focused learning prototype, **Burn It** intentionally excludes:

- Databases, Room, DataStore, SharedPreferences, or file storage
- Network calls, accounts, sign-in, or analytics
- Navigation graphs, menus, settings screens, tooltips, or splash screens
- Notifications, reminders, or history logs
- Dangerous or install-time Android permissions

## Success Criteria

- Launches straight to an inviting blank sheet of paper with zero setup.
- Typing feels tactile, calm, and unhurried.
- Tapping **Burn It** delivers an unmistakable, smooth 2.5-second release animation with subtle audio and haptics.
- Once burned, the text is unrecoverable from app state, backups, or restarts.
- Compiles cleanly with lean Compose-only runtime dependencies.

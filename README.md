# Burn It

A minimal, single-screen Android app for a quiet nightly ritual: write down what is weighing on you, tap **Burn It**, watch it char and drift away into smoke and ash, and rest well.

Everything lives strictly in memory—no database, no network, no accounts, no history, and no permissions.

## Documentation (Idea → Build)

| # | Document | Summary |
| :--- | :--- | :--- |
| 01 | [Idea & Concept](docs/01-idea-and-concept.md) | Vision, target moment, feature scope, non-goals, and success criteria |
| 02 | [Design & UX](docs/02-design-and-ux.md) | Charcoal & cream paper palette, Newsreader/Inter typography, flow, and accessibility |
| 03 | [Architecture & State](docs/03-architecture-and-state.md) | File layout, `BurnPhase` state machine, particle models, and privacy guarantees |
| 04 | [Animation & Audio](docs/04-animation-and-audio.md) | 2.5s Compose Canvas burn timeline, smoke/ember layers, and synthesized `MediaPlayer` crackle |
| 05 | [Build & Verification](docs/05-build-and-verification.md) | App identifiers, lean dependencies, Gradle commands, and manual QA checklist |

## Quick Start

```bash
./gradlew :app:assembleDebug
```

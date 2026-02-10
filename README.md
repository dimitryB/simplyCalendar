# Simply Calendar (Offline Android)

Android calendar app for `minSdk 14` / `targetSdk 35`.  
Super simple and lightweight, small footprint, and offline-only.
OpenDyslexic font.

## Compliance highlights

- Offline-only architecture (no network permissions, no networking dependencies, no cloud backup)
- Internal SQLite storage only
- CSV export written to internal cache and shared via `FileProvider`
- Dark theme
- OpenDyslexic font is enabled globally

## Project documentation

- Functionality and features:
  - `docs/01-functionality-and-features.md`
- High-level design and architecture:
  - `docs/02-high-level-architecture.md`
- Detailed design:
  - `docs/03-detailed-design.md`
- API and DB appendix:
  - `docs/04-api-and-db-appendix.md`
- Architecture diagram (Mermaid):
  - `docs/05-architecture-diagram.md`

## Font setup

Default font file is configured at:

`app/src/main/assets/fonts/OpenDyslexic-Regular.ttf`

## Font attribution (OpenDyslexic)

OpenDyslexic is licensed under the SIL Open Font License, Version 1.1.
See `app/src/main/assets/fonts/OFL.txt` for the license text.

Sources and updates:
- https://opendyslexic.org
- https://forge.hackers.town/antijingoist/opendyslexic

## Build notes

- Requires Android SDK configured locally (`ANDROID_SDK_ROOT` or `local.properties`)
- Release build is signed with the debug keystore config and uses R8 minification

## License

Licensed under the Apache License, Version 2.0.

- Full text: `LICENSE`
- Notices: `NOTICE`

## Copyright

Copyright 2026 dbur.

## Acknowledgements

This project was developed with assistance from OpenAI Codex 5.3, yey.

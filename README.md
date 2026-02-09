# Simply Calendar (Offline Android)

Android calendar app scaffold for `minSdk 14` / `targetSdk 35`.

## Compliance highlights

- Offline-only architecture (no network permissions, no networking dependencies)
- Internal SQLite storage only
- CSV export written to internal cache and shared via `FileProvider`
- Dark theme forced via AppCompat night mode
- OpenDyslexic font hook is enabled globally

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

Use your font file at:

`app/src/main/assets/fonts/OpenDyslexic-Regular.ttf`

## Font attribution (OpenDyslexic)

OpenDyslexic usage information provided by the font author:

- OpenDyslexic can be downloaded and used for free (no mandatory fees).
- Donations are optional and appreciated.
- Donations can be made when downloading from Itch.io.
- Support is also available via Patreon.
- Alternative donation/contact: `support@abbiecod.es`.

Before publishing, verify the OpenDyslexic license terms and required attribution for your specific font file.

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

This project was developed with assistance from OpenAI Codex 5.3.

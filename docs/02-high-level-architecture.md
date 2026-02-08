# Simply Calendar: High-Level Architecture

## 1. Architecture Style

Single-module layered architecture (`:app`):

- `ui`: activities, fragments, adapters, dialog/custom views
- `domain`: models + use cases
- `data`: SQLite helper, DAO, mapper, repository
- `util`: recurrence engine, datetime, CSV, fonts, guards

## 2. Composition Root

`OfflineCalendarApp` wires:

- `CalendarDbHelper`
- `EventDao`
- `EventRepositoryImpl`
- `RecurrenceSerializer` / `RecurrenceEngine`
- use cases (`Add`, `Update`, `Delete`, `GetEventsForRange`, `ExportFutureEventsCsv`)

## 3. Main UI Components

- `MainActivity`
  - Home controls for Month/Week + Prev/Next + Today/Add/Export
  - Hosts `MonthFragment` and `WeekFragment`
  - Opens `DayTimelineActivity` and export flow

- `MonthFragment`
  - uses a `ViewPager` for continuous month paging
  - Monday-first month grid + weekday header
  - day taps open day timeline

- `WeekFragment`
  - Monday-based week range
  - day buckets with event summaries
  - day taps open day timeline

- `DayTimelineActivity`
  - dedicated timeline screen (24-hour)
  - cross-midnight day scrolling

- `EventEditActivity`
  - updated form with split date/time, timezone selector,
    birthday date-only mode, and green-category toggle

## 4. Data and Domain Updates

- New marker model:
  - `EventMarkerCategory` (`DEFAULT`, `GREEN`)
- DB schema includes marker category (v2 migration)
- `EventInstance` carries marker category for UI marker rendering

## 5. Flow Summary

- Home month/week/day selection flow:
  - UI -> `GetEventsForRangeUseCase` -> repository -> DAO + recurrence engine
- Edit flow:
  - UI -> add/update/delete use case -> repository -> DAO
- Export flow:
  - dialog -> export use case -> repository -> CSV writer -> FileProvider share

## 6. Platform/Compliance

- `minSdk` 14
- `targetSdk` 35
- dark mode forced at runtime
- no network permissions/dependencies
- internal storage only

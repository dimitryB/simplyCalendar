# Simply Calendar: High-Level Architecture

## 1. Architectural Style

The app uses a layered, package-oriented architecture inside a single module (`:app`):

- `ui`: Activities, Fragments, Adapters, dialog/custom views
- `domain`: models and use cases
- `data`: DB helper, DAO, repository, mappers
- `util`: recurrence engine, datetime helpers, CSV writer, font helpers, manifest guards

This structure keeps Android UI concerns separate from recurrence/data logic and makes core logic reusable between views and export.

## 2. Runtime Composition

`OfflineCalendarApp` acts as the composition root:

- initializes persistence and utilities
- wires repository and use cases
- enforces dark mode default
- runs manifest permission guard checks

Created singletons include:

- `CalendarDbHelper`
- `EventDao`
- `RecurrenceSerializer`
- `RecurrenceEngine`
- `EventRepositoryImpl`
- use cases (`Add`, `Update`, `Delete`, `GetEventsForRange`, `ExportFutureEventsCsv`)

## 3. High-Level Component Map

## 3.1 UI Layer

- `MainActivity`
  - hosts view mode switching and top-level actions
  - routes to `MonthFragment`, `WeekFragment`, `DayFragment`
  - handles export dialog and file share
- `EventEditActivity`
  - create/edit/delete workflow
  - type-specific behavior (`SINGLE`, `RECURRING`, `BIRTHDAY`)
- `ExportDialogFragment`
  - collects export horizon

## 3.2 Domain Layer

- Models:
  - `Event`, `EventInstance`, `RecurrenceRule`, `DateRange`, `EventType`
- Use cases:
  - `GetEventsForRangeUseCase`
  - `AddEventUseCase`
  - `UpdateEventUseCase`
  - `DeleteEventUseCase`
  - `ExportFutureEventsCsvUseCase`

## 3.3 Data Layer

- `CalendarDbHelper` (`SQLiteOpenHelper`)
- `EventDao` (raw SQL + CRUD + range queries)
- `EventMapper` (cursor to domain model)
- `EventRepositoryImpl`
  - merges single-event overlap query + recurrence expansion
  - returns sorted `EventInstance` list

## 3.4 Utility Layer

- `RecurrenceEngine`: range-limited instance generation
- `RecurrenceSerializer`: compact JSON recurrence storage
- `TimeUtil` / `RangeUtil`: UTC-local conversion and day/week/month ranges
- `CsvWriter`: UTF-8 CSV writing with escaping
- `TypefaceUtil` / `CustomTypefaceSpan`: OpenDyslexic application

## 4. Primary Data Flows

## 4.1 Load Calendar Screen Data

1. UI computes a `DateRange` (month/week/day)
2. `GetEventsForRangeUseCase` calls repository
3. Repository:
   - loads overlapping single events
   - loads possible series rows
   - expands series into instances for requested range
   - sorts and returns final list
4. Fragment/adapters render result

## 4.2 Create or Update Event

1. `EventEditActivity` collects user input
2. Maps input to `Event` model
3. Applies type-specific recurrence rules
4. Calls `AddEventUseCase` or `UpdateEventUseCase`
5. Main screen refreshes active fragment after return

## 4.3 Export CSV

1. User selects horizon in `ExportDialogFragment`
2. `ExportFutureEventsCsvUseCase` fetches future instances from repository
3. `CsvWriter` writes CSV to `cache/exports`
4. `MainActivity` shares file via `FileProvider`

## 5. Platform and Compliance Posture

- `minSdkVersion`: 14
- `targetSdkVersion`: 35
- dark mode forced at runtime
- no network permissions/dependencies
- app-private storage only
- release build configured with v1 + v2 signing enabled

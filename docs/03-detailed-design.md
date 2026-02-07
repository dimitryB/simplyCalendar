# Simply Calendar: Detailed Design

## 1. Project Structure

- Package root: `com.kitten.offlinecalendar`
- Single Gradle module: `:app`
- Key package layout:
  - `ui` (screens/components)
  - `domain/model` and `domain/usecase`
  - `data/db`, `data/repository`, `data/mapper`
  - `util/datetime`, `util/recurrence`, `util/csv`, `util/font`, `util/guards`

## 2. Data Model and Persistence

## 2.1 SQLite Database

Database helper: `CalendarDbHelper`

- DB name: `calendar.db`
- version: `1`
- table: `events`

Schema:

- `id INTEGER PRIMARY KEY AUTOINCREMENT`
- `type TEXT NOT NULL` (`SINGLE | RECURRING | BIRTHDAY`)
- `title TEXT NOT NULL`
- `notes TEXT NULL`
- `all_day INTEGER NOT NULL` (0/1)
- `start_utc_millis INTEGER NOT NULL`
- `end_utc_millis INTEGER NULL`
- `timezone_id TEXT NULL`
- `recurrence_json TEXT NULL`
- `recurrence_until_utc_millis INTEGER NULL`
- `recurrence_count INTEGER NULL`
- `created_utc_millis INTEGER NOT NULL`
- `updated_utc_millis INTEGER NOT NULL`

Indexes:

- `idx_events_start` on `start_utc_millis`
- `idx_events_type` on `type`

## 2.2 Recurrence JSON Format

`recurrence_json` stores compact rule data serialized by `RecurrenceSerializer`:

- `freq`: `DAILY|WEEKLY|MONTHLY|YEARLY`
- `interval`: integer >= 1
- `byWeekDays`: array of `Calendar` weekday ints (weekly)
- `byMonthDay`: integer day of month
- `byMonth`: integer month (birthday/yearly use)
- `endCondition`: `NONE|UNTIL|COUNT`
- `untilUtcMillis`: UTC millis
- `count`: max occurrence count

## 3. Query and Expansion Pipeline

Implemented in `EventRepositoryImpl.getEventsForRange(...)`.

## 3.1 Single Events

DAO query selects `SINGLE` rows overlapping range.

Overlap behavior:

- starts before range end
- and either:
  - no end and start >= range start
  - or end >= range start

## 3.2 Series Events

DAO fetches non-single rows that may produce occurrences in range.

Each series is expanded in-memory by `RecurrenceEngine`:

- computes effective stop limit from:
  - row-level `recurrence_until_utc_millis`
  - rule-level `untilUtcMillis`
- computes effective count limit from:
  - row-level `recurrence_count`
  - rule-level `count`
- generates only occurrences within requested range

## 3.3 Sorting

Instances sorted by:

1. all-day before timed
2. start time ascending
3. title (case-insensitive)

## 4. Recurrence Engine Details

## 4.1 Daily

- step by `interval` days from base start
- stop on range end, until date, or count

## 4.2 Weekly

- supports multi-weekday selection
- defaults to base start weekday when no weekdays chosen
- checks week interval alignment from normalized week start

## 4.3 Monthly

- uses `byMonthDay` or base day
- if day exceeds month max, clamps to month end

## 4.4 Yearly

- uses `byMonth` + `byMonthDay` when provided
- day-of-month clamps to month end if needed

## 4.5 Occurrence Materialization

`EventInstance` is created with:

- source series id (`seriesId`)
- derived occurrence start/end
- original event metadata (`type`, `title`, `notes`, `timezoneId`)

## 5. UI Design Details

## 5.1 Main Activity

`MainActivity` responsibilities:

- mode switching (`MONTH`, `WEEK`, `DAY`)
- anchor date navigation
- start create/edit flow
- start export flow and share result URI

## 5.2 Month Fragment

- computes 42-cell month grid window
- marks cells with event presence
- keeps selected day state
- shows selected day event list below grid

## 5.3 Week Fragment

- computes week range
- groups instances into 7 day buckets
- renders compact per-day event summary

## 5.4 Day Fragment

- computes day range
- renders sorted list via `DayAdapter`
- item click triggers edit

## 5.5 Event Editing

`EventEditActivity` maps form input to domain object:

- `SINGLE`: clears recurrence fields
- `RECURRING`: uses `RecurrenceEditorView` values
- `BIRTHDAY`: forces yearly/all-day recurrence and month/day from selected start date

Validation and normalization:

- title required
- timed end auto-corrected if before start
- timezone defaults to device timezone id

Delete semantics:

- delete removes entire event row (full series for recurring/birthday)

## 6. CSV Export Design

Use case: `ExportFutureEventsCsvUseCase`

- input: horizon in days
- range: `[now, now + horizon]`
- source: repository range expansion pipeline
- output folder: `cache/exports`
- filename format: `calendar_export_YYYYMMDD_HHMM.csv`

CSV writer:

- UTF-8 output
- RFC4180-style escaping for commas/quotes/newlines
- all-day rows use date-only local formatting
- timed rows use local date-time formatting

## 7. Theming and Font Application

- app theme: `Theme.OfflineCalendar.Dark` (`NoActionBar`)
- runtime mode force: `MODE_NIGHT_YES`
- OpenDyslexic application:
  - toolbar title via `CustomTypefaceSpan`
  - recursive view tree application via `TypefaceUtil.applyToViewTree(...)`
- fallback font behavior:
  - if custom font unavailable, defaults to `Typeface.SANS_SERIF`

## 8. Manifest and Share Configuration

Manifest characteristics:

- no network permissions
- no storage permissions
- `FileProvider` authority: `${applicationId}.fileprovider`
- provider paths file: `res/xml/file_paths.xml` with `cache-path` for `exports/`

Share intent:

- `ACTION_SEND`
- `text/csv`
- stream extra with content URI
- `FLAG_GRANT_READ_URI_PERMISSION`

## 9. Testing Assets

Current tests include:

- recurrence engine behavior:
  - weekly multi-day generation
  - monthly 31st fallback to month-end
  - count-based stop
- manifest permission guard test:
  - verifies absence of network/storage permissions in manifest text

## 10. Extension Points

Recommended next enhancements:

- recurrence exceptions table for per-instance edits/deletes
- DB schema migration path (`onUpgrade`) for future versions
- instrumentation/UI tests for API 14/16/19 compatibility matrix
- optional import capability from CSV/ICS while preserving offline constraints

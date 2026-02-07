# Simply Calendar: API and DB Appendix

## 1. Internal API Surface (Use Cases)

This app is offline and has no network API. The practical internal API is the use-case layer exposed from `OfflineCalendarApp`.

## 1.1 AddEventUseCase

- Input: `Event`
- Output: `long` (new row id)
- Behavior: persists a new event row, including serialized recurrence JSON when applicable

## 1.2 UpdateEventUseCase

- Input: `Event` (must include `id`)
- Output: none
- Behavior: updates existing row by id

## 1.3 DeleteEventUseCase

- Input: `long eventId`
- Output: none
- Behavior: deletes one row by id
- Note: for recurring and birthday rows, this deletes the entire series (v1 semantics)

## 1.4 GetEventsForRangeUseCase

- Input: `DateRange` or `(long rangeStartUtc, long rangeEndUtc)`
- Output: `List<EventInstance>`
- Behavior:
  - queries overlapping single events
  - queries recurring/birthday candidates
  - expands recurring candidates into in-range instances
  - returns sorted list

## 1.5 ExportFutureEventsCsvUseCase

- Input: `Context`, `int horizonDays`
- Output: `File` (CSV)
- Behavior:
  - expands future events in `[now, now + horizonDays]`
  - writes CSV to `cache/exports/`
  - returns file for sharing via `FileProvider`

## 2. Data Objects

## 2.1 Event (stored row model)

- `id`
- `type`
- `title`
- `notes`
- `allDay`
- `startUtcMillis`
- `endUtcMillis`
- `timezoneId`
- `recurrenceRule`
- `recurrenceUntilUtcMillis`
- `recurrenceCount`
- `createdUtcMillis`
- `updatedUtcMillis`

## 2.2 EventInstance (derived model)

- `eventId`
- `seriesId`
- `type`
- `title`
- `notes`
- `allDay`
- `occurrenceStartUtcMillis`
- `occurrenceEndUtcMillis`
- `timezoneId`

## 2.3 RecurrenceRule

- `frequency`: `DAILY | WEEKLY | MONTHLY | YEARLY`
- `interval`
- `byWeekDays`
- `byMonthDay`
- `byMonth`
- `endCondition`: `NONE | UNTIL | COUNT`
- `untilUtcMillis`
- `count`

## 3. Database Appendix

## 3.1 DB Info

- DB file: `calendar.db`
- Helper: `CalendarDbHelper`
- Table: `events`
- Version: `1`

## 3.2 Table Definition

```sql
CREATE TABLE events (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  type TEXT NOT NULL,
  title TEXT NOT NULL,
  notes TEXT NULL,
  all_day INTEGER NOT NULL,
  start_utc_millis INTEGER NOT NULL,
  end_utc_millis INTEGER NULL,
  timezone_id TEXT NULL,
  recurrence_json TEXT NULL,
  recurrence_until_utc_millis INTEGER NULL,
  recurrence_count INTEGER NULL,
  created_utc_millis INTEGER NOT NULL,
  updated_utc_millis INTEGER NOT NULL
);
```

## 3.3 Indexes

```sql
CREATE INDEX idx_events_start ON events(start_utc_millis);
CREATE INDEX idx_events_type ON events(type);
```

## 3.4 Query Patterns

- single overlap query
- series candidate query for recurrence expansion
- point lookup by id
- full list for diagnostics

## 4. CSV Contract Appendix

Columns are emitted in this order:

1. `occurrence_start_local`
2. `occurrence_end_local`
3. `all_day`
4. `type`
5. `title`
6. `notes`
7. `series_id`
8. `timezone_id`

Date formatting:

- all-day: `yyyy-MM-dd`
- timed: `yyyy-MM-dd HH:mm`

## 5. Manifest/Permission Appendix

- Forbidden permissions not present:
  - `android.permission.INTERNET`
  - `android.permission.ACCESS_NETWORK_STATE`
  - external storage permissions
- Export relies on:
  - `androidx.core.content.FileProvider`
  - cache path mapping in `res/xml/file_paths.xml`

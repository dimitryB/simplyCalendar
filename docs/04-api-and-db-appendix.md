# Simply Calendar: API and DB Appendix

## 1. Internal API Surface (Use Cases)

No network API exists. Core app API is the use-case layer.

## 1.1 AddEventUseCase

- Input: `Event`
- Output: `long` row id

## 1.2 UpdateEventUseCase

- Input: `Event` (with `id`)
- Output: none

## 1.3 DeleteEventUseCase

- Input: `long eventId`
- Output: none
- Notes: recurring/birthday delete removes full series row

## 1.4 GetEventsForRangeUseCase

- Input: `DateRange` or `(rangeStartUtc, rangeEndUtc)`
- Output: `List<EventInstance>`
- Pipeline:
  - query single overlaps
  - query candidate series
  - expand recurrences in range
  - sort and return

## 1.5 ExportFutureEventsCsvUseCase

- Input: `Context`, `horizonDays`
- Output: CSV `File`
- Writes into `cache/exports/`

## 2. Data Objects

## 2.1 Event

Includes:

- core fields (`id`, type, title, notes, allDay)
- time fields (`startUtcMillis`, `endUtcMillis`, `timezoneId`)
- recurrence fields
- `markerCategory` (`DEFAULT`, `GREEN`)

## 2.2 EventInstance

Includes:

- source identifiers (`eventId`, `seriesId`)
- occurrence window
- event metadata
- `markerCategory`

## 2.3 EventMarkerCategory

- `DEFAULT`
- `GREEN`

## 3. Database Appendix

## 3.1 DB Info

- DB: `calendar.db`
- helper: `CalendarDbHelper`
- table: `events`
- DB version: `2`

## 3.2 Table Definition (current)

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
  marker_category TEXT NOT NULL DEFAULT 'DEFAULT',
  created_utc_millis INTEGER NOT NULL,
  updated_utc_millis INTEGER NOT NULL
);
```

## 3.3 Migration

```sql
ALTER TABLE events ADD COLUMN marker_category TEXT NOT NULL DEFAULT 'DEFAULT';
```

## 3.4 Indexes

```sql
CREATE INDEX idx_events_start ON events(start_utc_millis);
CREATE INDEX idx_events_type ON events(type);
```

## 4. UI Marker Contract

Marker color mapping:

- birthday type -> red
- green category -> green
- recurring type -> black
- default -> blue

Rendered order per month cell:

- red, green, black, blue

## 5. CSV Contract

Column order:

1. `occurrence_start_local`
2. `occurrence_end_local`
3. `all_day`
4. `type`
5. `title`
6. `notes`
7. `series_id`
8. `timezone_id`

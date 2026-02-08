# Simply Calendar: Detailed Design

## 1. Module and Packages

- Module: `:app`
- Root package: `com.kitten.offlinecalendar`
- Key packages:
  - `ui`
  - `domain/model`, `domain/usecase`
  - `data/db`, `data/mapper`, `data/repository`
  - `util/datetime`, `util/recurrence`, `util/csv`, `util/font`, `util/guards`

## 2. Database Design

Helper: `CalendarDbHelper`

- DB file: `calendar.db`
- version: `2`
- table: `events`

Columns:

- `id`, `type`, `title`, `notes`, `all_day`
- `start_utc_millis`, `end_utc_millis`, `timezone_id`
- `recurrence_json`, `recurrence_until_utc_millis`, `recurrence_count`
- `marker_category` (`DEFAULT` or `GREEN`)
- `created_utc_millis`, `updated_utc_millis`

Migration:

- v1 -> v2 adds `marker_category` with default `DEFAULT`

Indexes:

- `idx_events_start`
- `idx_events_type`

## 3. Domain Model Details

- `Event`
  - persisted row model
  - includes `markerCategory`
- `EventInstance`
  - in-range expanded occurrence model
  - includes `markerCategory`
- `EventMarkerCategory`
  - enum: `DEFAULT`, `GREEN`
- `RecurrenceRule`
  - frequency/interval/byWeekDays/byMonthDay/end condition

## 4. Home and Calendar UX Design

## 4.1 MainActivity

- two home rows:
  - row 1: mode selector (`Month`, `Week`) + `Prev/Next`
  - row 2: `Today`, `Add Event`, `Export CSV`
- `Today` opens `DayTimelineActivity`
- in month mode, `Prev/Next` pages month pager
- in week mode, `Prev/Next` shifts week anchor

## 4.2 MonthFragment

- month paging via `ViewPager`
- each page uses `view_month_page.xml`
- weekday header fixed Mon..Sun
- grid starts from Monday offset
- day-cell markers are computed from in-range instances
- marker rendering priority:
  - birthday -> red
  - green category -> green
  - recurring -> black
  - default -> blue

## 4.3 WeekFragment

- week range uses Monday-first calculation (`RangeUtil.weekRange`)
- day rows are clickable and open day timeline

## 4.4 DayTimelineActivity

- timeline data is generated as hourly slots over a moving window
- when user scrolls near window edges, window reloads centered on visible day
- supports natural cross-midnight exploration into neighboring days
- top date label tracks currently visible day

## 5. Event Editor Design

`EventEditActivity` changes:

- title auto-focused on open
- start/end split into date and time controls
- date display `dd MMM yyyy`
- timezone spinner shown above start/end
- `Save` and `Cancel` buttons

Behavior by event type:

- Birthday:
  - date-only start
  - time controls hidden
  - all-day enforced
  - marker category forced default (red marker via type)

- Non-birthday:
  - optional all-day
  - optional `Green category`

Persistence:

- editor maps UI fields to `Event`
- save uses add/update use cases
- delete keeps v1 series-delete semantics for recurring/birthday rows

## 6. Marker Rendering Rules

In month cells markers are rendered in this exact order:

1. red (birthday)
2. green (non-birthday with green category)
3. black (recurring not already mapped above)
4. blue (default single events)

## 7. Timeline and Date/Time Format Rules

- timeline hour labels use 24-hour format (`HH:00`)
- timeline event times use 24-hour format (`HH:mm`)
- editor date buttons use `dd MMM yyyy`

## 8. Testing and Build Verification

Validated locally:

- `./gradlew :app:assembleDebug`
- `./gradlew :app:testDebugUnitTest`

Existing unit tests still cover recurrence correctness and manifest permission checks.

# Simply Calendar: Functionality and Features

## 1. Product Summary

Simply Calendar is an **offline-only** Android calendar application focused on:

- API 14+ compatibility (Android 4.0+)
- no network access
- no dangerous permissions
- dark-only visual design
- OpenDyslexic typography support

The app stores all data in private app storage and exports CSV files using `FileProvider` sharing, without external storage permissions.

## 2. Core User Features

## 2.1 Calendar Navigation

- View selector with three modes:
  - `Month`
  - `Week`
  - `Day`
- Global navigation controls:
  - `Today` (jump to current date)
  - `Prev` / `Next` (moves by month/week/day based on active mode)
- Actions:
  - `Add Event`
  - `Export CSV`

## 2.2 Month View

- 7-column monthly calendar grid (6 rows / 42 cells)
- Day cells include:
  - day number
  - visual marker for days containing events
- Selecting a day updates the event list shown below the grid

## 2.3 Week View

- Seven day buckets shown for the selected week
- Each day displays ordered event lines (time/title)
- All-day entries are labeled `All-day`

## 2.4 Day View

- List of events for selected date
- Sorting behavior:
  - all-day items first
  - timed items by start time
  - then title
- Tapping an item opens edit flow

## 2.5 Event CRUD

Event editor supports:

- create event
- edit event
- delete event

Common fields:

- title (required)
- notes (optional)
- all-day flag
- start datetime
- end datetime (for timed events)
- timezone id (captured from device timezone)

## 2.6 Event Types

### Single

- one-time event
- recurrence fields cleared

### Recurring

- recurrence rule editor supports:
  - frequency: daily / weekly / monthly / yearly
  - interval >= 1
  - weekly weekdays selection
  - monthly day-of-month
  - end condition: none, until date, or count

### Birthday

- modeled as yearly recurring all-day event
- recurrence auto-forced to yearly

## 2.7 Recurrence Behavior

- occurrences are generated **on demand** for requested date ranges
- monthly edge case handling:
  - if target day does not exist in month (e.g. 31 in April), event is placed on month end
- series delete behavior in v1:
  - deleting recurring/birthday event removes entire series

## 2.8 Export CSV

- export horizon options:
  - 30 / 90 / 180 / 365 / custom days
- export includes future events in selected horizon
- output location:
  - app internal cache: `cache/exports/`
- file naming:
  - `calendar_export_YYYYMMDD_HHMM.csv`
- share mechanism:
  - `ACTION_SEND` with `content://` URI from `FileProvider`
  - `FLAG_GRANT_READ_URI_PERMISSION`

CSV columns:

- `occurrence_start_local`
- `occurrence_end_local`
- `all_day`
- `type`
- `title`
- `notes`
- `series_id`
- `timezone_id`

## 3. Security, Privacy, and Compliance Features

- no `INTERNET` permission
- no `ACCESS_NETWORK_STATE` permission
- no external storage permissions
- no network SDKs or remote resources
- all persistence via internal SQLite DB (`calendar.db`)
- export via app-private cache + `FileProvider`

## 4. Accessibility and Visual Design

- forced dark mode (`MODE_NIGHT_YES`)
- dark theme resource set only
- OpenDyslexic font application:
  - toolbar title
  - text widgets across activity/fragment view trees

## 5. Current v1 Boundaries

- no per-instance recurrence exceptions
- no cross-device sync / cloud backup (by design)
- no in-app reminder/notification scheduling in current implementation

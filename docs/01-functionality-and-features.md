# Simply Calendar: Functionality and Features

## 1. Product Summary

Simply Calendar is an offline-only Android calendar app (API 14+) with:

- dark-only UI
- OpenDyslexic font support
- no dangerous permissions
- internal SQLite storage only
- CSV export through `FileProvider` (no storage permission)

## 2. Home and Navigation

Home screen now has:

- top row: `Month` / `Week` selector (Month default), `Prev`, `Next`
- second row: `Today`, `Add Event`, `Export CSV`

Behavior:

- `Prev/Next` changes week in Week mode
- `Prev/Next` changes month page in Month mode
- Month pages are swipeable forward/backward across many months
- Week and month day taps open the day timeline page for that date

## 3. Month View

- weekday header is shown: `Mon Tue Wed Thu Fri Sat Sun`
- first day-of-week is Monday
- 6x7 month grid per page
- day markers are shown with fixed priority/order:
  1. red (birthday)
  2. green (green category)
  3. black (recurring)
  4. blue (default event)

## 4. Week View

- 7-day weekly list
- each day row shows event lines (time + title)
- all-day events are labeled
- tapping a day row opens day timeline for that day

## 5. Today / Day Timeline Screen

`Today` opens a dedicated day timeline screen with:

- selected date at top
- `Prev` / `Next`
- `Today` / `Add Event` / `Back`
- 24-hour timeline (`HH:mm`)
- continuous scrolling across midnight into adjacent days

## 6. Event Editing and CRUD

Editor supports create/edit/delete.

Common behavior:

- title required
- title field focused on open (cursor active)
- save and cancel actions

Updated form behavior:

- separate date and time controls for start/end
- date display format: `dd MMM yyyy`
- timezone shown above start/end and editable

Birthday behavior:

- date only (no time controls)
- marker is always red

Non-birthday behavior:

- optional `Green category` checkbox
- green category appears as green month dot

## 7. Event Types and Recurrence

Supported types:

- `SINGLE`
- `RECURRING` (daily/weekly/monthly/yearly)
- `BIRTHDAY` (yearly all-day)

Recurrence expansion is on-demand by date range.
Monthly edge case is handled (e.g., 31st rolls to month end).
Delete semantics remain series-level for recurring/birthday in v1.

## 8. Data and Export

Storage:

- app-private SQLite database (`calendar.db`)
- DB now includes marker category field for dot rendering

Export:

- horizon options: 30/90/180/365/custom days
- CSV generated in internal cache (`cache/exports/`)
- shared via `ACTION_SEND` + `FileProvider` URI grant

## 9. Compliance

- no `INTERNET`
- no `ACCESS_NETWORK_STATE`
- no external storage permissions
- no network SDKs

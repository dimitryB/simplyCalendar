# Simply Calendar: Architecture Diagram

## 1. Component Diagram

```mermaid
flowchart TD
    A["MainActivity"] --> B["MonthFragment"]
    A --> C["WeekFragment"]
    A --> D["DayTimelineActivity"]
    A --> E["EventEditActivity"]
    A --> F["ExportDialogFragment"]

    B --> G["GetEventsForRangeUseCase"]
    C --> G
    D --> G
    E --> H["Add / Update / Delete UseCases"]
    F --> I["ExportFutureEventsCsvUseCase"]

    G --> J["EventRepositoryImpl"]
    H --> J
    I --> J

    J --> K["EventDao"]
    K --> L["CalendarDbHelper (SQLite v2)"]
    K --> M["EventMapper"]

    J --> N["RecurrenceEngine"]
    J --> O["RecurrenceSerializer"]

    I --> P["CsvWriter"]
    P --> Q["cache/exports/*.csv"]
    A --> R["FileProvider share"]
    R --> Q
```

## 2. Sequence: Calendar Range Load

```mermaid
sequenceDiagram
    participant UI as "Month/Week/Timeline UI"
    participant UC as "GetEventsForRangeUseCase"
    participant Repo as "EventRepositoryImpl"
    participant DAO as "EventDao"
    participant RE as "RecurrenceEngine"

    UI->>UC: execute(rangeStart, rangeEnd)
    UC->>Repo: getEventsForRange(...)
    Repo->>DAO: querySinglesOverlapping(...)
    DAO-->>Repo: single rows
    Repo->>DAO: querySeriesPossiblyInRange(...)
    DAO-->>Repo: series rows
    loop each series row
        Repo->>RE: expand(series, range)
        RE-->>Repo: instances
    end
    Repo-->>UC: sorted EventInstance list
    UC-->>UI: instances
```

## 3. Sequence: Day Timeline Navigation

```mermaid
sequenceDiagram
    participant User
    participant Day as "DayTimelineActivity"
    participant UC as "GetEventsForRangeUseCase"

    User->>Day: open with selected date
    Day->>UC: load rolling day window
    UC-->>Day: events in window
    Day->>Day: build hourly slots (24h format)
    User->>Day: scroll near midnight/window edge
    Day->>Day: recenter window around visible day
    Day->>UC: reload events for new window
```

## 4. Sequence: Export CSV

```mermaid
sequenceDiagram
    participant User
    participant Main as "MainActivity"
    participant Dialog as "ExportDialogFragment"
    participant ExportUC as "ExportFutureEventsCsvUseCase"
    participant Repo as "EventRepositoryImpl"
    participant CSV as "CsvWriter"

    User->>Main: tap Export CSV
    Main->>Dialog: show horizons
    Dialog-->>Main: selected days
    Main->>ExportUC: execute(context, days)
    ExportUC->>Repo: getEventsForRange(now, now+horizon)
    Repo-->>ExportUC: expanded instances
    ExportUC->>CSV: write CSV
    CSV-->>Main: file
    Main->>User: share chooser via FileProvider URI
```

## 5. Data and Boundary Notes

- data at rest: private SQLite only
- marker category persisted in DB v2
- month marker priority implemented in UI composition
- sharing boundary: temporary read access through content URI
- no network boundary crossing (no network permission)

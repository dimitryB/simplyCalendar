# Simply Calendar: Architecture Diagram

## 1. Component Diagram

```mermaid
flowchart TD
    A["MainActivity"] --> B["MonthFragment / WeekFragment / DayFragment"]
    A --> C["EventEditActivity"]
    A --> D["ExportDialogFragment"]
    D --> E["ExportFutureEventsCsvUseCase"]

    B --> F["GetEventsForRangeUseCase"]
    C --> G["AddEventUseCase"]
    C --> H["UpdateEventUseCase"]
    C --> I["DeleteEventUseCase"]

    F --> J["EventRepositoryImpl"]
    G --> J
    H --> J
    I --> J
    E --> J

    J --> K["EventDao"]
    K --> L["CalendarDbHelper (SQLite)"]
    K --> M["EventMapper"]

    J --> N["RecurrenceEngine"]
    J --> O["RecurrenceSerializer"]
    E --> P["CsvWriter"]

    P --> Q["cache/exports/*.csv"]
    A --> R["FileProvider share (ACTION_SEND)"]
    R --> Q
```

## 2. Sequence: Load Events for a Screen Range

```mermaid
sequenceDiagram
    participant UI as "Fragment (Month/Week/Day)"
    participant UC as "GetEventsForRangeUseCase"
    participant Repo as "EventRepositoryImpl"
    participant DAO as "EventDao"
    participant RE as "RecurrenceEngine"

    UI->>UC: execute(rangeStart, rangeEnd)
    UC->>Repo: getEventsForRange(range)
    Repo->>DAO: querySinglesOverlapping(range)
    DAO-->>Repo: single rows
    Repo->>DAO: querySeriesPossiblyInRange(range)
    DAO-->>Repo: series rows
    loop for each series
        Repo->>RE: expand(series, range)
        RE-->>Repo: event instances
    end
    Repo-->>UC: sorted EventInstance list
    UC-->>UI: EventInstance list
```

## 3. Sequence: Export CSV

```mermaid
sequenceDiagram
    participant User as "User"
    participant Main as "MainActivity"
    participant Dialog as "ExportDialogFragment"
    participant UC as "ExportFutureEventsCsvUseCase"
    participant Repo as "EventRepositoryImpl"
    participant CSV as "CsvWriter"
    participant FP as "FileProvider"

    User->>Main: tap Export CSV
    Main->>Dialog: show horizon options
    Dialog-->>Main: selected days
    Main->>UC: execute(context, horizonDays)
    UC->>Repo: getEventsForRange(now, now+horizon)
    Repo-->>UC: expanded future instances
    UC->>CSV: write(cache/exports/file.csv)
    CSV-->>UC: File
    UC-->>Main: File
    Main->>FP: getUriForFile(file)
    Main->>User: ACTION_SEND chooser with URI grant
```

## 4. Storage and Trust Boundaries

- Data at rest: private app SQLite (`calendar.db`)
- Export artifact: private app cache (`cache/exports/`)
- Sharing boundary: temporary read grant to selected receiver app via content URI
- Network boundary: no network permission granted in manifest

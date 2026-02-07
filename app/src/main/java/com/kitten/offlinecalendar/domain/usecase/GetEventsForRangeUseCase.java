package com.kitten.offlinecalendar.domain.usecase;

import com.kitten.offlinecalendar.data.repository.EventRepository;
import com.kitten.offlinecalendar.domain.model.DateRange;
import com.kitten.offlinecalendar.domain.model.EventInstance;

import java.util.List;

public class GetEventsForRangeUseCase {
    private final EventRepository repository;

    public GetEventsForRangeUseCase(EventRepository repository) {
        this.repository = repository;
    }

    public List<EventInstance> execute(DateRange range) {
        return repository.getEventsForRange(range);
    }

    public List<EventInstance> execute(long rangeStartUtc, long rangeEndUtc) {
        return repository.getEventsForRange(rangeStartUtc, rangeEndUtc);
    }
}

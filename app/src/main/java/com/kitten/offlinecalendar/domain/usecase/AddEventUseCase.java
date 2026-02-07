package com.kitten.offlinecalendar.domain.usecase;

import com.kitten.offlinecalendar.data.repository.EventRepository;
import com.kitten.offlinecalendar.domain.model.Event;

public class AddEventUseCase {
    private final EventRepository repository;

    public AddEventUseCase(EventRepository repository) {
        this.repository = repository;
    }

    public long execute(Event event) {
        return repository.addEvent(event);
    }
}

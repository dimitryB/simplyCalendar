package com.kitten.offlinecalendar.domain.usecase;

import com.kitten.offlinecalendar.data.repository.EventRepository;

public class DeleteEventUseCase {
    private final EventRepository repository;

    public DeleteEventUseCase(EventRepository repository) {
        this.repository = repository;
    }

    public void execute(long eventId) {
        repository.deleteEvent(eventId);
    }
}

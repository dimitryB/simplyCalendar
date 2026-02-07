package com.kitten.offlinecalendar.data.repository;

import com.kitten.offlinecalendar.domain.model.DateRange;
import com.kitten.offlinecalendar.domain.model.Event;
import com.kitten.offlinecalendar.domain.model.EventInstance;

import java.util.List;

public interface EventRepository {
    long addEvent(Event event);

    void updateEvent(Event event);

    void deleteEvent(long eventId);

    Event getEvent(long eventId);

    List<EventInstance> getEventsForRange(DateRange range);

    List<EventInstance> getEventsForRange(long rangeStartUtc, long rangeEndUtc);

    List<Event> getAllEvents();
}

/*
 * Copyright 2026 dbur
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.kitten.offlinecalendar.data.repository;

import com.kitten.offlinecalendar.data.db.EventDao;
import com.kitten.offlinecalendar.domain.model.DateRange;
import com.kitten.offlinecalendar.domain.model.Event;
import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.domain.model.EventType;
import com.kitten.offlinecalendar.util.recurrence.RecurrenceEngine;
import com.kitten.offlinecalendar.util.recurrence.RecurrenceSerializer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class EventRepositoryImpl implements EventRepository {
    private final EventDao eventDao;
    private final RecurrenceEngine recurrenceEngine;
    private final RecurrenceSerializer recurrenceSerializer;

    public EventRepositoryImpl(EventDao eventDao,
                               RecurrenceEngine recurrenceEngine,
                               RecurrenceSerializer recurrenceSerializer) {
        this.eventDao = eventDao;
        this.recurrenceEngine = recurrenceEngine;
        this.recurrenceSerializer = recurrenceSerializer;
    }

    @Override
    public long addEvent(Event event) {
        String recurrenceJson = recurrenceSerializer.serialize(event.recurrenceRule);
        return eventDao.insert(event, recurrenceJson);
    }

    @Override
    public void updateEvent(Event event) {
        String recurrenceJson = recurrenceSerializer.serialize(event.recurrenceRule);
        eventDao.update(event, recurrenceJson);
    }

    @Override
    public void deleteEvent(long eventId) {
        eventDao.delete(eventId);
    }

    @Override
    public Event getEvent(long eventId) {
        return eventDao.getById(eventId);
    }

    @Override
    public List<EventInstance> getEventsForRange(DateRange range) {
        return getEventsForRange(range.startUtcMillis, range.endUtcMillis);
    }

    @Override
    public List<EventInstance> getEventsForRange(long rangeStartUtc, long rangeEndUtc) {
        List<EventInstance> out = new ArrayList<EventInstance>();

        List<Event> singles = eventDao.querySinglesOverlapping(rangeStartUtc, rangeEndUtc);
        for (Event single : singles) {
            EventInstance instance = toSingleInstance(single);
            long end = instance.occurrenceEndUtcMillis == null ? instance.occurrenceStartUtcMillis : instance.occurrenceEndUtcMillis;
            if (instance.occurrenceStartUtcMillis <= rangeEndUtc && end >= rangeStartUtc) {
                out.add(instance);
            }
        }

        List<Event> seriesItems = eventDao.querySeriesPossiblyInRange(rangeStartUtc, rangeEndUtc);
        for (Event series : seriesItems) {
            if (series.type == EventType.SINGLE || series.recurrenceRule == null) {
                continue;
            }
            out.addAll(recurrenceEngine.expand(series, rangeStartUtc, rangeEndUtc));
        }

        Collections.sort(out, new Comparator<EventInstance>() {
            @Override
            public int compare(EventInstance a, EventInstance b) {
                if (a.allDay != b.allDay) {
                    return a.allDay ? -1 : 1;
                }
                if (a.occurrenceStartUtcMillis < b.occurrenceStartUtcMillis) {
                    return -1;
                }
                if (a.occurrenceStartUtcMillis > b.occurrenceStartUtcMillis) {
                    return 1;
                }
                return safe(a.title).compareToIgnoreCase(safe(b.title));
            }
        });

        return out;
    }

    @Override
    public List<Event> getAllEvents() {
        return eventDao.getAll();
    }

    private EventInstance toSingleInstance(Event event) {
        EventInstance instance = new EventInstance();
        instance.eventId = event.id;
        instance.seriesId = event.id;
        instance.type = event.type;
        instance.title = event.title;
        instance.notes = event.notes;
        instance.allDay = event.allDay;
        instance.markerCategory = event.markerCategory;
        instance.categoryId = event.categoryId;
        instance.categoryColorHex = event.categoryColorHex;
        instance.occurrenceStartUtcMillis = event.startUtcMillis;
        instance.occurrenceEndUtcMillis = event.endUtcMillis;
        instance.timezoneId = event.timezoneId;
        return instance;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}

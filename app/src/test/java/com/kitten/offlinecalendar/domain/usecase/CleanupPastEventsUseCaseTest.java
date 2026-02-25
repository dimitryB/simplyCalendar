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

package com.kitten.offlinecalendar.domain.usecase;

import com.kitten.offlinecalendar.data.repository.EventRepository;
import com.kitten.offlinecalendar.domain.model.DateRange;
import com.kitten.offlinecalendar.domain.model.Event;
import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.domain.model.EventType;
import com.kitten.offlinecalendar.domain.model.RecurrenceRule;
import com.kitten.offlinecalendar.util.recurrence.RecurrenceEngine;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.TimeZone;

public class CleanupPastEventsUseCaseTest {
    @Test
    public void birthdayIsKeptAndPastSingleIsDeleted() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        long now = System.currentTimeMillis();

        Event pastSingle = new Event();
        pastSingle.id = 1L;
        pastSingle.type = EventType.SINGLE;
        pastSingle.startUtcMillis = now - 3_600_000L;

        Event birthday = new Event();
        birthday.id = 2L;
        birthday.type = EventType.BIRTHDAY;
        birthday.startUtcMillis = now - 86_400_000L;

        repository.events.add(pastSingle);
        repository.events.add(birthday);

        CleanupPastEventsUseCase useCase = new CleanupPastEventsUseCase(repository, new RecurrenceEngine());
        int deleted = useCase.execute();

        Assert.assertEquals(1, deleted);
        Assert.assertNull(repository.findById(1L));
        Assert.assertNotNull(repository.findById(2L));
    }

    @Test
    public void recurringWithPastUntilIsDeleted() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        Event recurring = new Event();
        recurring.id = 3L;
        recurring.type = EventType.RECURRING;
        recurring.startUtcMillis = utc(2025, Calendar.JANUARY, 1, 9, 0);
        recurring.timezoneId = "UTC";
        recurring.recurrenceRule = dailyRule();
        recurring.recurrenceUntilUtcMillis = utc(2025, Calendar.JANUARY, 10, 9, 0);
        repository.events.add(recurring);

        CleanupPastEventsUseCase useCase = new CleanupPastEventsUseCase(repository, new RecurrenceEngine());
        int deleted = useCase.execute();

        Assert.assertEquals(1, deleted);
        Assert.assertNull(repository.findById(3L));
    }

    @Test
    public void recurringCountSeriesNotFinishedIsKept() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        long now = System.currentTimeMillis();

        Event recurring = new Event();
        recurring.id = 4L;
        recurring.type = EventType.RECURRING;
        recurring.startUtcMillis = now - 86_400_000L;
        recurring.timezoneId = TimeZone.getDefault().getID();
        recurring.recurrenceRule = dailyRule();
        recurring.recurrenceCount = 5;
        repository.events.add(recurring);

        CleanupPastEventsUseCase useCase = new CleanupPastEventsUseCase(repository, new RecurrenceEngine());
        int deleted = useCase.execute();

        Assert.assertEquals(0, deleted);
        Assert.assertNotNull(repository.findById(4L));
    }

    private RecurrenceRule dailyRule() {
        RecurrenceRule rule = new RecurrenceRule();
        rule.frequency = RecurrenceRule.Frequency.DAILY;
        rule.interval = 1;
        return rule;
    }

    private long utc(int year, int month, int day, int hour, int minute) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month);
        cal.set(Calendar.DAY_OF_MONTH, day);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private static class InMemoryEventRepository implements EventRepository {
        final List<Event> events = new ArrayList<Event>();

        @Override
        public long addEvent(Event event) {
            events.add(event);
            return event.id;
        }

        @Override
        public void updateEvent(Event event) {
        }

        @Override
        public void deleteEvent(long eventId) {
            Iterator<Event> iterator = events.iterator();
            while (iterator.hasNext()) {
                if (iterator.next().id == eventId) {
                    iterator.remove();
                    return;
                }
            }
        }

        @Override
        public Event getEvent(long eventId) {
            return findById(eventId);
        }

        @Override
        public List<EventInstance> getEventsForRange(DateRange range) {
            return new ArrayList<EventInstance>();
        }

        @Override
        public List<EventInstance> getEventsForRange(long rangeStartUtc, long rangeEndUtc) {
            return new ArrayList<EventInstance>();
        }

        @Override
        public List<Event> getAllEvents() {
            return new ArrayList<Event>(events);
        }

        Event findById(long eventId) {
            for (Event event : events) {
                if (event.id == eventId) {
                    return event;
                }
            }
            return null;
        }
    }
}

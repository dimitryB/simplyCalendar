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

package com.kitten.offlinecalendar.util.recurrence;

import com.kitten.offlinecalendar.domain.model.Event;
import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.domain.model.EventType;
import com.kitten.offlinecalendar.domain.model.RecurrenceRule;

import org.junit.Assert;
import org.junit.Test;

import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

public class RecurrenceEngineTest {
    @Test
    public void weeklyMultiDayGeneratesExpectedDays() {
        Event event = baseRecurringEvent();
        event.timezoneId = "UTC";
        event.startUtcMillis = utc(2026, Calendar.JANUARY, 5, 9, 0); // Monday

        RecurrenceRule rule = new RecurrenceRule();
        rule.frequency = RecurrenceRule.Frequency.WEEKLY;
        rule.interval = 1;
        rule.byWeekDays.add(Calendar.MONDAY);
        rule.byWeekDays.add(Calendar.WEDNESDAY);
        event.recurrenceRule = rule;

        RecurrenceEngine engine = new RecurrenceEngine();
        List<EventInstance> out = engine.expand(event,
                utc(2026, Calendar.JANUARY, 4, 0, 0),
                utc(2026, Calendar.JANUARY, 12, 23, 59));

        Assert.assertEquals(3, out.size());
        Assert.assertEquals(utc(2026, Calendar.JANUARY, 5, 9, 0), out.get(0).occurrenceStartUtcMillis);
        Assert.assertEquals(utc(2026, Calendar.JANUARY, 7, 9, 0), out.get(1).occurrenceStartUtcMillis);
        Assert.assertEquals(utc(2026, Calendar.JANUARY, 12, 9, 0), out.get(2).occurrenceStartUtcMillis);
    }

    @Test
    public void monthly31stFallsBackToMonthEnd() {
        Event event = baseRecurringEvent();
        event.timezoneId = "UTC";
        event.startUtcMillis = utc(2026, Calendar.JANUARY, 31, 8, 0);

        RecurrenceRule rule = new RecurrenceRule();
        rule.frequency = RecurrenceRule.Frequency.MONTHLY;
        rule.interval = 1;
        rule.byMonthDay = 31;
        event.recurrenceRule = rule;

        RecurrenceEngine engine = new RecurrenceEngine();
        List<EventInstance> out = engine.expand(event,
                utc(2026, Calendar.FEBRUARY, 1, 0, 0),
                utc(2026, Calendar.APRIL, 30, 23, 59));

        Assert.assertEquals(3, out.size());
        Assert.assertEquals(utc(2026, Calendar.FEBRUARY, 28, 8, 0), out.get(0).occurrenceStartUtcMillis);
        Assert.assertEquals(utc(2026, Calendar.MARCH, 31, 8, 0), out.get(1).occurrenceStartUtcMillis);
        Assert.assertEquals(utc(2026, Calendar.APRIL, 30, 8, 0), out.get(2).occurrenceStartUtcMillis);
    }

    @Test
    public void countLimitStopsExpansion() {
        Event event = baseRecurringEvent();
        event.timezoneId = "UTC";
        event.startUtcMillis = utc(2026, Calendar.JANUARY, 1, 10, 0);

        RecurrenceRule rule = new RecurrenceRule();
        rule.frequency = RecurrenceRule.Frequency.DAILY;
        rule.interval = 1;
        rule.count = 3;
        event.recurrenceRule = rule;

        RecurrenceEngine engine = new RecurrenceEngine();
        List<EventInstance> out = engine.expand(event,
                utc(2026, Calendar.JANUARY, 1, 0, 0),
                utc(2026, Calendar.JANUARY, 10, 0, 0));

        Assert.assertEquals(3, out.size());
    }

    private Event baseRecurringEvent() {
        Event event = new Event();
        event.id = 1L;
        event.type = EventType.RECURRING;
        event.title = "test";
        return event;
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
}

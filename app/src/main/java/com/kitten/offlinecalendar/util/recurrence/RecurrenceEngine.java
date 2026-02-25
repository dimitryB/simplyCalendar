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
import com.kitten.offlinecalendar.domain.model.RecurrenceRule;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

public class RecurrenceEngine {
    public List<EventInstance> expand(Event series, long rangeStartUtc, long rangeEndUtc) {
        List<EventInstance> instances = new ArrayList<EventInstance>();
        if (series == null || series.recurrenceRule == null || rangeStartUtc > rangeEndUtc) {
            return instances;
        }

        RecurrenceRule rule = series.recurrenceRule;
        TimeZone zone = series.timezoneId == null ? TimeZone.getDefault() : TimeZone.getTimeZone(series.timezoneId);
        Calendar base = Calendar.getInstance(zone, Locale.US);
        base.setTimeInMillis(series.startUtcMillis);

        long until = Long.MAX_VALUE;
        if (series.recurrenceUntilUtcMillis != null) {
            until = series.recurrenceUntilUtcMillis;
        }
        if (rule.untilUtcMillis != null && rule.untilUtcMillis < until) {
            until = rule.untilUtcMillis;
        }

        int countLimit = -1;
        if (series.recurrenceCount != null && series.recurrenceCount > 0) {
            countLimit = series.recurrenceCount;
        }
        if (rule.count != null && rule.count > 0 && (countLimit == -1 || rule.count < countLimit)) {
            countLimit = rule.count;
        }

        long duration = 0L;
        if (series.endUtcMillis != null && series.endUtcMillis > series.startUtcMillis) {
            duration = series.endUtcMillis - series.startUtcMillis;
        }

        switch (rule.frequency) {
            case DAILY:
                generateDaily(series, rule, base, rangeStartUtc, rangeEndUtc, until, countLimit, duration, instances);
                break;
            case WEEKLY:
                generateWeekly(series, rule, base, rangeStartUtc, rangeEndUtc, until, countLimit, duration, instances);
                break;
            case MONTHLY:
                generateMonthly(series, rule, base, rangeStartUtc, rangeEndUtc, until, countLimit, duration, instances);
                break;
            case YEARLY:
                generateYearly(series, rule, base, rangeStartUtc, rangeEndUtc, until, countLimit, duration, instances);
                break;
        }

        return instances;
    }

    private void generateDaily(Event series, RecurrenceRule rule, Calendar base, long rangeStartUtc,
                               long rangeEndUtc, long untilUtc, int countLimit, long duration,
                               List<EventInstance> out) {
        Calendar cursor = (Calendar) base.clone();
        int generated = 0;
        while (true) {
            long start = cursor.getTimeInMillis();
            if (countLimit > 0 && generated >= countLimit) {
                return;
            }
            if (start > untilUtc || start > rangeEndUtc) {
                return;
            }
            generated++;
            maybeAdd(series, start, duration, rangeStartUtc, rangeEndUtc, out);
            cursor.add(Calendar.DAY_OF_MONTH, Math.max(1, rule.interval));
        }
    }

    private void generateWeekly(Event series, RecurrenceRule rule, Calendar base, long rangeStartUtc,
                                long rangeEndUtc, long untilUtc, int countLimit, long duration,
                                List<EventInstance> out) {
        Set<Integer> weekdays = new HashSet<Integer>();
        if (rule.byWeekDays != null) {
            weekdays.addAll(rule.byWeekDays);
        }
        if (weekdays.isEmpty()) {
            weekdays.add(base.get(Calendar.DAY_OF_WEEK));
        }

        Calendar cursor = (Calendar) base.clone();
        cursor.set(Calendar.HOUR_OF_DAY, base.get(Calendar.HOUR_OF_DAY));
        cursor.set(Calendar.MINUTE, base.get(Calendar.MINUTE));
        cursor.set(Calendar.SECOND, base.get(Calendar.SECOND));
        cursor.set(Calendar.MILLISECOND, base.get(Calendar.MILLISECOND));

        int generated = 0;
        while (true) {
            long start = cursor.getTimeInMillis();
            if (start > untilUtc || start > rangeEndUtc) {
                return;
            }
            if (start >= base.getTimeInMillis() && isWeeklyMatch(base, cursor, rule.interval, weekdays)) {
                if (countLimit > 0 && generated >= countLimit) {
                    return;
                }
                generated++;
                maybeAdd(series, start, duration, rangeStartUtc, rangeEndUtc, out);
            }
            cursor.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private boolean isWeeklyMatch(Calendar base, Calendar candidate, int interval, Set<Integer> weekdays) {
        if (!weekdays.contains(candidate.get(Calendar.DAY_OF_WEEK))) {
            return false;
        }
        Calendar b = (Calendar) base.clone();
        Calendar c = (Calendar) candidate.clone();
        normalizeWeekStart(b);
        normalizeWeekStart(c);
        long diff = (c.getTimeInMillis() - b.getTimeInMillis()) / (24L * 60L * 60L * 1000L);
        long weeks = diff / 7L;
        return weeks >= 0 && weeks % Math.max(1, interval) == 0;
    }

    private void normalizeWeekStart(Calendar cal) {
        cal.setFirstDayOfWeek(Calendar.SUNDAY);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        int delta = cal.get(Calendar.DAY_OF_WEEK) - cal.getFirstDayOfWeek();
        if (delta < 0) {
            delta += 7;
        }
        cal.add(Calendar.DAY_OF_MONTH, -delta);
    }

    private void generateMonthly(Event series, RecurrenceRule rule, Calendar base, long rangeStartUtc,
                                 long rangeEndUtc, long untilUtc, int countLimit, long duration,
                                 List<EventInstance> out) {
        Calendar cursor = (Calendar) base.clone();
        int day = rule.byMonthDay == null ? base.get(Calendar.DAY_OF_MONTH) : rule.byMonthDay;
        int generated = 0;

        while (true) {
            if (countLimit > 0 && generated >= countLimit) {
                return;
            }
            int max = cursor.getActualMaximum(Calendar.DAY_OF_MONTH);
            cursor.set(Calendar.DAY_OF_MONTH, Math.min(day, max));
            long start = cursor.getTimeInMillis();
            if (start > untilUtc || start > rangeEndUtc) {
                return;
            }
            if (start >= base.getTimeInMillis()) {
                generated++;
                maybeAdd(series, start, duration, rangeStartUtc, rangeEndUtc, out);
            }
            cursor.add(Calendar.MONTH, Math.max(1, rule.interval));
            cursor.set(Calendar.HOUR_OF_DAY, base.get(Calendar.HOUR_OF_DAY));
            cursor.set(Calendar.MINUTE, base.get(Calendar.MINUTE));
            cursor.set(Calendar.SECOND, base.get(Calendar.SECOND));
            cursor.set(Calendar.MILLISECOND, base.get(Calendar.MILLISECOND));
        }
    }

    private void generateYearly(Event series, RecurrenceRule rule, Calendar base, long rangeStartUtc,
                                long rangeEndUtc, long untilUtc, int countLimit, long duration,
                                List<EventInstance> out) {
        Calendar cursor = (Calendar) base.clone();
        int month = rule.byMonth == null ? base.get(Calendar.MONTH) : rule.byMonth;
        int day = rule.byMonthDay == null ? base.get(Calendar.DAY_OF_MONTH) : rule.byMonthDay;
        int generated = 0;

        while (true) {
            if (countLimit > 0 && generated >= countLimit) {
                return;
            }

            cursor.set(Calendar.MONTH, month);
            int max = cursor.getActualMaximum(Calendar.DAY_OF_MONTH);
            cursor.set(Calendar.DAY_OF_MONTH, Math.min(day, max));
            long start = cursor.getTimeInMillis();
            if (start > untilUtc || start > rangeEndUtc) {
                return;
            }
            if (start >= base.getTimeInMillis()) {
                generated++;
                maybeAdd(series, start, duration, rangeStartUtc, rangeEndUtc, out);
            }

            cursor.add(Calendar.YEAR, Math.max(1, rule.interval));
            cursor.set(Calendar.HOUR_OF_DAY, base.get(Calendar.HOUR_OF_DAY));
            cursor.set(Calendar.MINUTE, base.get(Calendar.MINUTE));
            cursor.set(Calendar.SECOND, base.get(Calendar.SECOND));
            cursor.set(Calendar.MILLISECOND, base.get(Calendar.MILLISECOND));
        }
    }

    private void maybeAdd(Event series, long occurrenceStart, long duration,
                          long rangeStartUtc, long rangeEndUtc,
                          List<EventInstance> out) {
        long endForRange = duration > 0 ? occurrenceStart + duration : occurrenceStart;
        if (occurrenceStart > rangeEndUtc || endForRange < rangeStartUtc) {
            return;
        }

        EventInstance instance = new EventInstance();
        instance.eventId = series.id;
        instance.seriesId = series.id;
        instance.type = series.type;
        instance.title = series.title;
        instance.notes = series.notes;
        instance.allDay = series.allDay;
        instance.markerCategory = series.markerCategory;
        instance.categoryId = series.categoryId;
        instance.categoryColorHex = series.categoryColorHex;
        instance.occurrenceStartUtcMillis = occurrenceStart;
        instance.occurrenceEndUtcMillis = duration > 0 ? occurrenceStart + duration : null;
        instance.timezoneId = series.timezoneId;
        out.add(instance);
    }
}

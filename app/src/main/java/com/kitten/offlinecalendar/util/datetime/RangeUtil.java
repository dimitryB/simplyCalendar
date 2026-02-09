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

package com.kitten.offlinecalendar.util.datetime;

import com.kitten.offlinecalendar.domain.model.DateRange;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public final class RangeUtil {
    private RangeUtil() {
    }

    public static DateRange dayRange(long anchorUtcMillis, String timezoneId) {
        Calendar cal = calendar(anchorUtcMillis, timezoneId);
        zeroTime(cal);
        long start = cal.getTimeInMillis();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.add(Calendar.MILLISECOND, -1);
        return new DateRange(start, cal.getTimeInMillis());
    }

    public static DateRange weekRange(long anchorUtcMillis, String timezoneId) {
        Calendar cal = calendar(anchorUtcMillis, timezoneId);
        zeroTime(cal);
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        int delta = cal.get(Calendar.DAY_OF_WEEK) - cal.getFirstDayOfWeek();
        if (delta < 0) {
            delta += 7;
        }
        cal.add(Calendar.DAY_OF_MONTH, -delta);
        long start = cal.getTimeInMillis();
        cal.add(Calendar.DAY_OF_MONTH, 7);
        cal.add(Calendar.MILLISECOND, -1);
        return new DateRange(start, cal.getTimeInMillis());
    }

    public static DateRange monthRange(long anchorUtcMillis, String timezoneId) {
        Calendar cal = calendar(anchorUtcMillis, timezoneId);
        zeroTime(cal);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        long start = cal.getTimeInMillis();
        cal.add(Calendar.MONTH, 1);
        cal.add(Calendar.MILLISECOND, -1);
        return new DateRange(start, cal.getTimeInMillis());
    }

    private static Calendar calendar(long utcMillis, String timezoneId) {
        TimeZone zone = timezoneId == null ? TimeZone.getDefault() : TimeZone.getTimeZone(timezoneId);
        Calendar cal = Calendar.getInstance(zone, Locale.US);
        cal.setTimeInMillis(utcMillis);
        return cal;
    }

    private static void zeroTime(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }
}

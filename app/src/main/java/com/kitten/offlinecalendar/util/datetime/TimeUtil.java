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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class TimeUtil {
    private TimeUtil() {
    }

    public static long nowUtcMillis() {
        return System.currentTimeMillis();
    }

    public static Calendar calendarForZone(String timezoneId) {
        TimeZone zone = timezoneId == null ? TimeZone.getDefault() : TimeZone.getTimeZone(timezoneId);
        return Calendar.getInstance(zone, Locale.US);
    }

    public static long startOfDayUtc(long utcMillis, String timezoneId) {
        Calendar cal = calendarForZone(timezoneId);
        cal.setTimeInMillis(utcMillis);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static long endOfDayUtc(long utcMillis, String timezoneId) {
        Calendar cal = calendarForZone(timezoneId);
        cal.setTimeInMillis(utcMillis);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    public static String formatDayLabel(long utcMillis, String timezoneId) {
        SimpleDateFormat format = new SimpleDateFormat("EEE, MMM d yyyy", Locale.US);
        format.setTimeZone(timezoneId == null ? TimeZone.getDefault() : TimeZone.getTimeZone(timezoneId));
        return format.format(new Date(utcMillis));
    }

    public static String formatMonthLabel(long utcMillis, String timezoneId) {
        SimpleDateFormat format = new SimpleDateFormat("MMMM yyyy", Locale.US);
        format.setTimeZone(timezoneId == null ? TimeZone.getDefault() : TimeZone.getTimeZone(timezoneId));
        return format.format(new Date(utcMillis));
    }

    public static String formatWeekLabel(long startUtcMillis, long endUtcMillis, String timezoneId) {
        SimpleDateFormat format = new SimpleDateFormat("MMM d", Locale.US);
        TimeZone zone = timezoneId == null ? TimeZone.getDefault() : TimeZone.getTimeZone(timezoneId);
        format.setTimeZone(zone);
        return format.format(new Date(startUtcMillis)) + " - " + format.format(new Date(endUtcMillis));
    }

    public static String formatTimeOrAllDay(long utcMillis, boolean allDay, String timezoneId) {
        if (allDay) {
            return "All-day";
        }
        SimpleDateFormat format = new SimpleDateFormat("HH:mm", Locale.US);
        format.setTimeZone(timezoneId == null ? TimeZone.getDefault() : TimeZone.getTimeZone(timezoneId));
        return format.format(new Date(utcMillis));
    }

    public static String formatCsvDateTime(long utcMillis, String timezoneId, boolean allDay) {
        SimpleDateFormat format = allDay
                ? new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                : new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        format.setTimeZone(timezoneId == null ? TimeZone.getDefault() : TimeZone.getTimeZone(timezoneId));
        return format.format(new Date(utcMillis));
    }
}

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
        cal.setFirstDayOfWeek(Calendar.SUNDAY);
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

package com.kitten.offlinecalendar.domain.model;

public class DateRange {
    public final long startUtcMillis;
    public final long endUtcMillis;

    public DateRange(long startUtcMillis, long endUtcMillis) {
        this.startUtcMillis = startUtcMillis;
        this.endUtcMillis = endUtcMillis;
    }
}

package com.kitten.offlinecalendar.domain.model;

public class EventInstance {
    public long eventId;
    public long seriesId;
    public EventType type;
    public String title;
    public String notes;
    public boolean allDay;
    public long occurrenceStartUtcMillis;
    public Long occurrenceEndUtcMillis;
    public String timezoneId;
}

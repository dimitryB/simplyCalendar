package com.kitten.offlinecalendar.domain.model;

public class Event {
    public long id;
    public EventType type;
    public String title;
    public String notes;
    public boolean allDay;
    public long startUtcMillis;
    public Long endUtcMillis;
    public String timezoneId;
    public RecurrenceRule recurrenceRule;
    public Long recurrenceUntilUtcMillis;
    public Integer recurrenceCount;
    public EventMarkerCategory markerCategory = EventMarkerCategory.DEFAULT;
    public long createdUtcMillis;
    public long updatedUtcMillis;

    public Event copy() {
        Event copy = new Event();
        copy.id = this.id;
        copy.type = this.type;
        copy.title = this.title;
        copy.notes = this.notes;
        copy.allDay = this.allDay;
        copy.startUtcMillis = this.startUtcMillis;
        copy.endUtcMillis = this.endUtcMillis;
        copy.timezoneId = this.timezoneId;
        copy.recurrenceRule = this.recurrenceRule;
        copy.recurrenceUntilUtcMillis = this.recurrenceUntilUtcMillis;
        copy.recurrenceCount = this.recurrenceCount;
        copy.markerCategory = this.markerCategory;
        copy.createdUtcMillis = this.createdUtcMillis;
        copy.updatedUtcMillis = this.updatedUtcMillis;
        return copy;
    }
}

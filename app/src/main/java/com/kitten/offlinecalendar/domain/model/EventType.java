package com.kitten.offlinecalendar.domain.model;

public enum EventType {
    SINGLE,
    RECURRING,
    BIRTHDAY;

    public static EventType fromDbValue(String value) {
        if (value == null) {
            return SINGLE;
        }
        try {
            return EventType.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return SINGLE;
        }
    }
}

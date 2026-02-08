package com.kitten.offlinecalendar.domain.model;

public enum EventMarkerCategory {
    DEFAULT,
    GREEN;

    public static EventMarkerCategory fromDbValue(String value) {
        if (value == null) {
            return DEFAULT;
        }
        try {
            return EventMarkerCategory.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return DEFAULT;
        }
    }
}

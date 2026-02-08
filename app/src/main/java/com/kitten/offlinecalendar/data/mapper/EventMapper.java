package com.kitten.offlinecalendar.data.mapper;

import android.database.Cursor;

import com.kitten.offlinecalendar.domain.model.Event;
import com.kitten.offlinecalendar.domain.model.EventMarkerCategory;
import com.kitten.offlinecalendar.domain.model.EventType;
import com.kitten.offlinecalendar.domain.model.RecurrenceRule;
import com.kitten.offlinecalendar.util.recurrence.RecurrenceSerializer;

public class EventMapper {
    private final RecurrenceSerializer recurrenceSerializer;

    public EventMapper(RecurrenceSerializer recurrenceSerializer) {
        this.recurrenceSerializer = recurrenceSerializer;
    }

    public Event fromCursor(Cursor cursor) {
        Event event = new Event();
        event.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        event.type = EventType.fromDbValue(cursor.getString(cursor.getColumnIndexOrThrow("type")));
        event.title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
        event.notes = cursor.getString(cursor.getColumnIndexOrThrow("notes"));
        event.allDay = cursor.getInt(cursor.getColumnIndexOrThrow("all_day")) == 1;
        event.startUtcMillis = cursor.getLong(cursor.getColumnIndexOrThrow("start_utc_millis"));

        int endIdx = cursor.getColumnIndexOrThrow("end_utc_millis");
        event.endUtcMillis = cursor.isNull(endIdx) ? null : cursor.getLong(endIdx);

        event.timezoneId = cursor.getString(cursor.getColumnIndexOrThrow("timezone_id"));

        String recurrenceJson = cursor.getString(cursor.getColumnIndexOrThrow("recurrence_json"));
        RecurrenceRule recurrenceRule = recurrenceSerializer.deserialize(recurrenceJson);
        event.recurrenceRule = recurrenceRule;

        int untilIdx = cursor.getColumnIndexOrThrow("recurrence_until_utc_millis");
        event.recurrenceUntilUtcMillis = cursor.isNull(untilIdx) ? null : cursor.getLong(untilIdx);

        int countIdx = cursor.getColumnIndexOrThrow("recurrence_count");
        event.recurrenceCount = cursor.isNull(countIdx) ? null : cursor.getInt(countIdx);

        event.markerCategory = EventMarkerCategory.fromDbValue(
                cursor.getString(cursor.getColumnIndexOrThrow("marker_category"))
        );

        event.createdUtcMillis = cursor.getLong(cursor.getColumnIndexOrThrow("created_utc_millis"));
        event.updatedUtcMillis = cursor.getLong(cursor.getColumnIndexOrThrow("updated_utc_millis"));
        return event;
    }
}

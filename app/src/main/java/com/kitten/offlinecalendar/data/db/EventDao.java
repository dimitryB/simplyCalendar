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

package com.kitten.offlinecalendar.data.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.kitten.offlinecalendar.data.mapper.EventMapper;
import com.kitten.offlinecalendar.domain.model.Event;

import java.util.ArrayList;
import java.util.List;

public class EventDao {
    private static final String EVENTS_WITH_CATEGORY_TABLE =
            CalendarDbHelper.TABLE_EVENTS + " e LEFT JOIN " + CalendarDbHelper.TABLE_CATEGORIES
                    + " c ON e.category_id = c.id";
    private static final String[] EVENTS_WITH_CATEGORY_COLUMNS =
            new String[]{"e.*", "c.name AS category_name", "c.color_hex AS category_color_hex"};

    private final CalendarDbHelper dbHelper;
    private final EventMapper eventMapper;

    public EventDao(CalendarDbHelper dbHelper, EventMapper eventMapper) {
        this.dbHelper = dbHelper;
        this.eventMapper = eventMapper;
    }

    public long insert(Event event, String recurrenceJson) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toValues(event, recurrenceJson, false);
        return db.insert(CalendarDbHelper.TABLE_EVENTS, null, values);
    }

    public int update(Event event, String recurrenceJson) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toValues(event, recurrenceJson, true);
        return db.update(CalendarDbHelper.TABLE_EVENTS, values, "id=?", new String[]{String.valueOf(event.id)});
    }

    public int delete(long eventId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(CalendarDbHelper.TABLE_EVENTS, "id=?", new String[]{String.valueOf(eventId)});
    }

    public Event getById(long eventId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(EVENTS_WITH_CATEGORY_TABLE, EVENTS_WITH_CATEGORY_COLUMNS, "e.id=?",
                new String[]{String.valueOf(eventId)}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return eventMapper.fromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<Event> getAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(EVENTS_WITH_CATEGORY_TABLE, EVENTS_WITH_CATEGORY_COLUMNS, null,
                null, null, null, "e.start_utc_millis ASC");
        try {
            List<Event> items = new ArrayList<Event>();
            while (cursor.moveToNext()) {
                items.add(eventMapper.fromCursor(cursor));
            }
            return items;
        } finally {
            cursor.close();
        }
    }

    public List<Event> querySinglesOverlapping(long rangeStartUtc, long rangeEndUtc) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = "e.type=? AND e.start_utc_millis<=? AND "
                + "((e.end_utc_millis IS NULL AND e.start_utc_millis>=?) OR "
                + "(e.end_utc_millis IS NOT NULL AND e.end_utc_millis>=?))";
        String[] args = new String[]{
                "SINGLE",
                String.valueOf(rangeEndUtc),
                String.valueOf(rangeStartUtc),
                String.valueOf(rangeStartUtc)
        };
        Cursor cursor = db.query(EVENTS_WITH_CATEGORY_TABLE, EVENTS_WITH_CATEGORY_COLUMNS,
                selection, args, null, null, "e.start_utc_millis ASC");
        try {
            List<Event> items = new ArrayList<Event>();
            while (cursor.moveToNext()) {
                items.add(eventMapper.fromCursor(cursor));
            }
            return items;
        } finally {
            cursor.close();
        }
    }

    public List<Event> querySeriesPossiblyInRange(long rangeStartUtc, long rangeEndUtc) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = "e.type!=? AND e.start_utc_millis<=? "
                + "AND (e.recurrence_until_utc_millis IS NULL OR e.recurrence_until_utc_millis>=?)";
        String[] args = new String[]{"SINGLE", String.valueOf(rangeEndUtc), String.valueOf(rangeStartUtc)};
        Cursor cursor = db.query(EVENTS_WITH_CATEGORY_TABLE, EVENTS_WITH_CATEGORY_COLUMNS,
                selection, args, null, null, "e.start_utc_millis ASC");
        try {
            List<Event> items = new ArrayList<Event>();
            while (cursor.moveToNext()) {
                items.add(eventMapper.fromCursor(cursor));
            }
            return items;
        } finally {
            cursor.close();
        }
    }

    private ContentValues toValues(Event event, String recurrenceJson, boolean updating) {
        ContentValues values = new ContentValues();
        values.put("type", event.type.name());
        values.put("title", event.title);
        values.put("notes", event.notes);
        values.put("all_day", event.allDay ? 1 : 0);
        values.put("start_utc_millis", event.startUtcMillis);

        if (event.endUtcMillis == null) {
            values.putNull("end_utc_millis");
        } else {
            values.put("end_utc_millis", event.endUtcMillis);
        }

        values.put("timezone_id", event.timezoneId);
        values.put("recurrence_json", recurrenceJson);

        if (event.recurrenceUntilUtcMillis == null) {
            values.putNull("recurrence_until_utc_millis");
        } else {
            values.put("recurrence_until_utc_millis", event.recurrenceUntilUtcMillis);
        }

        if (event.recurrenceCount == null) {
            values.putNull("recurrence_count");
        } else {
            values.put("recurrence_count", event.recurrenceCount);
        }
        values.put("marker_category", event.markerCategory == null ? "DEFAULT" : event.markerCategory.name());
        if (event.categoryId == null) {
            values.putNull("category_id");
        } else {
            values.put("category_id", event.categoryId);
        }

        if (!updating) {
            values.put("created_utc_millis", event.createdUtcMillis);
        }
        values.put("updated_utc_millis", event.updatedUtcMillis);
        return values;
    }
}

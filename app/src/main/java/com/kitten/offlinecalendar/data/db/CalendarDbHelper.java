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
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class CalendarDbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "calendar.db";
    public static final int DB_VERSION = 3;

    public static final String TABLE_EVENTS = "events";
    public static final String TABLE_CATEGORIES = "categories";

    public CalendarDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createCategoriesTable(db);
        long defaultCategoryId = insertCategory(db, "General", "#42A5F5", true);
        insertCategory(db, "Green", "#66BB6A", false);

        db.execSQL("CREATE TABLE " + TABLE_EVENTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "type TEXT NOT NULL,"
                + "title TEXT NOT NULL,"
                + "notes TEXT NULL,"
                + "all_day INTEGER NOT NULL,"
                + "start_utc_millis INTEGER NOT NULL,"
                + "end_utc_millis INTEGER NULL,"
                + "timezone_id TEXT NULL,"
                + "recurrence_json TEXT NULL,"
                + "recurrence_until_utc_millis INTEGER NULL,"
                + "recurrence_count INTEGER NULL,"
                + "marker_category TEXT NOT NULL DEFAULT 'DEFAULT',"
                + "category_id INTEGER NULL DEFAULT " + defaultCategoryId + ","
                + "created_utc_millis INTEGER NOT NULL,"
                + "updated_utc_millis INTEGER NOT NULL"
                + ");");

        db.execSQL("CREATE INDEX idx_events_start ON events(start_utc_millis);");
        db.execSQL("CREATE INDEX idx_events_type ON events(type);");
        db.execSQL("CREATE INDEX idx_events_category ON events(category_id);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE events ADD COLUMN marker_category TEXT NOT NULL DEFAULT 'DEFAULT';");
        }
        if (oldVersion < 3) {
            createCategoriesTable(db);
            long defaultCategoryId = insertCategory(db, "General", "#42A5F5", true);
            long greenCategoryId = insertCategory(db, "Green", "#66BB6A", false);

            db.execSQL("ALTER TABLE events ADD COLUMN category_id INTEGER NULL;");
            db.execSQL("UPDATE events SET category_id = CASE "
                    + "WHEN marker_category='GREEN' THEN " + greenCategoryId + " "
                    + "ELSE " + defaultCategoryId + " END;");
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_events_category ON events(category_id);");
        }
    }

    private void createCategoriesTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CATEGORIES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL UNIQUE,"
                + "color_hex TEXT NOT NULL,"
                + "is_default INTEGER NOT NULL DEFAULT 0"
                + ");");
    }

    private long insertCategory(SQLiteDatabase db, String name, String colorHex, boolean isDefault) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("color_hex", colorHex);
        values.put("is_default", isDefault ? 1 : 0);
        long insertedId = db.insertWithOnConflict(TABLE_CATEGORIES, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        if (insertedId > 0) {
            return insertedId;
        }
        Cursor cursor = db.query(TABLE_CATEGORIES, new String[]{"id"}, "name=?",
                new String[]{name}, null, null, null, "1");
        try {
            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
            return -1L;
        } finally {
            cursor.close();
        }
    }
}

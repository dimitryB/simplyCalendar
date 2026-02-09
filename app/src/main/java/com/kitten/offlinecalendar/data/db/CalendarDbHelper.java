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

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class CalendarDbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "calendar.db";
    public static final int DB_VERSION = 2;

    public static final String TABLE_EVENTS = "events";

    public CalendarDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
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
                + "created_utc_millis INTEGER NOT NULL,"
                + "updated_utc_millis INTEGER NOT NULL"
                + ");");

        db.execSQL("CREATE INDEX idx_events_start ON events(start_utc_millis);");
        db.execSQL("CREATE INDEX idx_events_type ON events(type);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE events ADD COLUMN marker_category TEXT NOT NULL DEFAULT 'DEFAULT';");
        }
    }
}

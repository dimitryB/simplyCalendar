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

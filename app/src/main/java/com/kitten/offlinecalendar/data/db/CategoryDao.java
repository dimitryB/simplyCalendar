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

import com.kitten.offlinecalendar.domain.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryDao {
    private final CalendarDbHelper dbHelper;

    public CategoryDao(CalendarDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public long insert(String name, String colorHex, boolean isDefault) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("color_hex", colorHex);
        values.put("is_default", isDefault ? 1 : 0);
        return db.insert(CalendarDbHelper.TABLE_CATEGORIES, null, values);
    }

    public int rename(long categoryId, String newName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", newName);
        return db.update(CalendarDbHelper.TABLE_CATEGORIES, values, "id=?",
                new String[]{String.valueOf(categoryId)});
    }

    public int updateColor(long categoryId, String colorHex) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("color_hex", colorHex);
        return db.update(CalendarDbHelper.TABLE_CATEGORIES, values, "id=?",
                new String[]{String.valueOf(categoryId)});
    }

    public int delete(long categoryId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(CalendarDbHelper.TABLE_CATEGORIES, "id=?",
                new String[]{String.valueOf(categoryId)});
    }

    public Category getById(long categoryId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(CalendarDbHelper.TABLE_CATEGORIES, null, "id=?",
                new String[]{String.valueOf(categoryId)}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public Category getDefaultCategory() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(CalendarDbHelper.TABLE_CATEGORIES, null, "is_default=1",
                null, null, null, "id ASC", "1");
        try {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<Category> getAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(CalendarDbHelper.TABLE_CATEGORIES, null, null, null, null, null,
                "is_default DESC, name COLLATE NOCASE ASC");
        try {
            List<Category> categories = new ArrayList<Category>();
            while (cursor.moveToNext()) {
                categories.add(fromCursor(cursor));
            }
            return categories;
        } finally {
            cursor.close();
        }
    }

    public void reassignEvents(long fromCategoryId, long toCategoryId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("category_id", toCategoryId);
        db.update(CalendarDbHelper.TABLE_EVENTS, values, "category_id=?",
                new String[]{String.valueOf(fromCategoryId)});
    }

    private Category fromCursor(Cursor cursor) {
        Category category = new Category();
        category.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        category.name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        category.colorHex = cursor.getString(cursor.getColumnIndexOrThrow("color_hex"));
        category.isDefault = cursor.getInt(cursor.getColumnIndexOrThrow("is_default")) == 1;
        return category;
    }
}

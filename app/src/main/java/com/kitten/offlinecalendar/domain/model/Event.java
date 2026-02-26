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
    public Long categoryId;
    public String categoryName;
    public String categoryColorHex;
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
        copy.categoryId = this.categoryId;
        copy.categoryName = this.categoryName;
        copy.categoryColorHex = this.categoryColorHex;
        copy.createdUtcMillis = this.createdUtcMillis;
        copy.updatedUtcMillis = this.updatedUtcMillis;
        return copy;
    }
}

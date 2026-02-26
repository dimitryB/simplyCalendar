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

public class EventInstance {
    public long eventId;
    public long seriesId;
    public EventType type;
    public String title;
    public String notes;
    public boolean allDay;
    public EventMarkerCategory markerCategory = EventMarkerCategory.DEFAULT;
    public Long categoryId;
    public String categoryColorHex;
    public long occurrenceStartUtcMillis;
    public Long occurrenceEndUtcMillis;
    public String timezoneId;
}

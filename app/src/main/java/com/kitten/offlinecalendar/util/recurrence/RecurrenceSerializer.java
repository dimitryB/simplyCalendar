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

package com.kitten.offlinecalendar.util.recurrence;

import com.kitten.offlinecalendar.domain.model.RecurrenceRule;

import org.json.JSONArray;
import org.json.JSONObject;

public class RecurrenceSerializer {
    public String serialize(RecurrenceRule rule) {
        if (rule == null) {
            return null;
        }
        try {
            JSONObject obj = new JSONObject();
            obj.put("freq", rule.frequency.name());
            obj.put("interval", Math.max(1, rule.interval));

            if (rule.byWeekDays != null && !rule.byWeekDays.isEmpty()) {
                JSONArray arr = new JSONArray();
                for (Integer day : rule.byWeekDays) {
                    arr.put(day);
                }
                obj.put("byWeekDays", arr);
            }

            if (rule.byMonthDay != null) {
                obj.put("byMonthDay", rule.byMonthDay);
            }
            if (rule.byMonth != null) {
                obj.put("byMonth", rule.byMonth);
            }
            if (rule.endCondition != null) {
                obj.put("endCondition", rule.endCondition.name());
            }
            if (rule.untilUtcMillis != null) {
                obj.put("untilUtcMillis", rule.untilUtcMillis);
            }
            if (rule.count != null) {
                obj.put("count", rule.count);
            }
            return obj.toString();
        } catch (Exception ignored) {
            return null;
        }
    }

    public RecurrenceRule deserialize(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            JSONObject obj = new JSONObject(json);
            RecurrenceRule rule = new RecurrenceRule();
            String freq = obj.optString("freq", RecurrenceRule.Frequency.DAILY.name());
            rule.frequency = RecurrenceRule.Frequency.valueOf(freq);
            rule.interval = Math.max(1, obj.optInt("interval", 1));

            JSONArray arr = obj.optJSONArray("byWeekDays");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    rule.byWeekDays.add(arr.optInt(i));
                }
            }
            if (obj.has("byMonthDay")) {
                rule.byMonthDay = obj.optInt("byMonthDay");
            }
            if (obj.has("byMonth")) {
                rule.byMonth = obj.optInt("byMonth");
            }
            if (obj.has("endCondition")) {
                rule.endCondition = RecurrenceRule.EndCondition.valueOf(obj.optString("endCondition"));
            }
            if (obj.has("untilUtcMillis")) {
                rule.untilUtcMillis = obj.optLong("untilUtcMillis");
            }
            if (obj.has("count")) {
                rule.count = obj.optInt("count");
            }
            return rule;
        } catch (Exception ignored) {
            return null;
        }
    }
}

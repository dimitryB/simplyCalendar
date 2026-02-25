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

package com.kitten.offlinecalendar.domain.usecase;

import com.kitten.offlinecalendar.data.repository.EventRepository;
import com.kitten.offlinecalendar.domain.model.Event;
import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.domain.model.EventType;
import com.kitten.offlinecalendar.util.recurrence.RecurrenceEngine;

import java.util.List;

public class CleanupPastEventsUseCase {
    private final EventRepository repository;
    private final RecurrenceEngine recurrenceEngine;

    public CleanupPastEventsUseCase(EventRepository repository, RecurrenceEngine recurrenceEngine) {
        this.repository = repository;
        this.recurrenceEngine = recurrenceEngine;
    }

    public int execute() {
        long now = System.currentTimeMillis();
        int deleted = 0;
        List<Event> events = repository.getAllEvents();
        for (Event event : events) {
            if (event.type == EventType.BIRTHDAY) {
                continue;
            }
            if (shouldDelete(event, now)) {
                repository.deleteEvent(event.id);
                deleted++;
            }
        }
        return deleted;
    }

    private boolean shouldDelete(Event event, long nowUtcMillis) {
        if (event.type == EventType.SINGLE || event.recurrenceRule == null) {
            return effectiveEndUtcMillis(event) < nowUtcMillis;
        }
        return isRecurringSeriesFullyEnded(event, nowUtcMillis);
    }

    private boolean isRecurringSeriesFullyEnded(Event event, long nowUtcMillis) {
        Long effectiveUntil = resolveEffectiveUntil(event);
        Integer effectiveCount = resolveEffectiveCount(event);
        if (effectiveUntil == null && effectiveCount == null) {
            return false;
        }

        if (effectiveUntil != null && effectiveCount == null) {
            if (effectiveUntil >= nowUtcMillis) {
                return false;
            }
            List<EventInstance> allOccurrences = recurrenceEngine.expand(
                    event, event.startUtcMillis, effectiveUntil
            );
            if (allOccurrences.isEmpty()) {
                return event.startUtcMillis < nowUtcMillis;
            }
            EventInstance last = allOccurrences.get(allOccurrences.size() - 1);
            return occurrenceEndUtcMillis(last) < nowUtcMillis;
        }

        List<EventInstance> occurrencesSoFar = recurrenceEngine.expand(
                event, event.startUtcMillis, nowUtcMillis
        );
        if (effectiveCount != null && occurrencesSoFar.size() < effectiveCount) {
            return false;
        }
        if (occurrencesSoFar.isEmpty()) {
            return false;
        }
        EventInstance last = occurrencesSoFar.get(occurrencesSoFar.size() - 1);
        return occurrenceEndUtcMillis(last) < nowUtcMillis;
    }

    private long effectiveEndUtcMillis(Event event) {
        if (event.endUtcMillis != null) {
            return event.endUtcMillis;
        }
        return event.startUtcMillis;
    }

    private long occurrenceEndUtcMillis(EventInstance instance) {
        if (instance.occurrenceEndUtcMillis != null) {
            return instance.occurrenceEndUtcMillis;
        }
        return instance.occurrenceStartUtcMillis;
    }

    private Long resolveEffectiveUntil(Event event) {
        Long until = event.recurrenceUntilUtcMillis;
        if (event.recurrenceRule != null && event.recurrenceRule.untilUtcMillis != null) {
            if (until == null || event.recurrenceRule.untilUtcMillis < until) {
                until = event.recurrenceRule.untilUtcMillis;
            }
        }
        return until;
    }

    private Integer resolveEffectiveCount(Event event) {
        Integer count = normalizePositive(event.recurrenceCount);
        if (event.recurrenceRule != null) {
            Integer ruleCount = normalizePositive(event.recurrenceRule.count);
            if (count == null) {
                count = ruleCount;
            } else if (ruleCount != null && ruleCount < count) {
                count = ruleCount;
            }
        }
        return count;
    }

    private Integer normalizePositive(Integer value) {
        if (value == null || value <= 0) {
            return null;
        }
        return value;
    }
}

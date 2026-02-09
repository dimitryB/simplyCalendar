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
import com.kitten.offlinecalendar.domain.model.DateRange;
import com.kitten.offlinecalendar.domain.model.EventInstance;

import java.util.List;

public class GetEventsForRangeUseCase {
    private final EventRepository repository;

    public GetEventsForRangeUseCase(EventRepository repository) {
        this.repository = repository;
    }

    public List<EventInstance> execute(DateRange range) {
        return repository.getEventsForRange(range);
    }

    public List<EventInstance> execute(long rangeStartUtc, long rangeEndUtc) {
        return repository.getEventsForRange(rangeStartUtc, rangeEndUtc);
    }
}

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

package com.kitten.offlinecalendar;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.kitten.offlinecalendar.data.db.CalendarDbHelper;
import com.kitten.offlinecalendar.data.db.CategoryDao;
import com.kitten.offlinecalendar.data.db.EventDao;
import com.kitten.offlinecalendar.data.mapper.EventMapper;
import com.kitten.offlinecalendar.data.repository.CategoryRepository;
import com.kitten.offlinecalendar.data.repository.CategoryRepositoryImpl;
import com.kitten.offlinecalendar.data.repository.EventRepository;
import com.kitten.offlinecalendar.data.repository.EventRepositoryImpl;
import com.kitten.offlinecalendar.domain.usecase.AddCategoryUseCase;
import com.kitten.offlinecalendar.domain.usecase.AddEventUseCase;
import com.kitten.offlinecalendar.domain.usecase.CleanupPastEventsUseCase;
import com.kitten.offlinecalendar.domain.usecase.DeleteCategoryUseCase;
import com.kitten.offlinecalendar.domain.usecase.DeleteEventUseCase;
import com.kitten.offlinecalendar.domain.usecase.ExportFutureEventsCsvUseCase;
import com.kitten.offlinecalendar.domain.usecase.GetCategoriesUseCase;
import com.kitten.offlinecalendar.domain.usecase.GetDefaultCategoryUseCase;
import com.kitten.offlinecalendar.domain.usecase.GetEventsForRangeUseCase;
import com.kitten.offlinecalendar.domain.usecase.RenameCategoryUseCase;
import com.kitten.offlinecalendar.domain.usecase.UpdateEventUseCase;
import com.kitten.offlinecalendar.domain.usecase.UpdateCategoryColorUseCase;
import com.kitten.offlinecalendar.util.csv.CsvWriter;
import com.kitten.offlinecalendar.util.guards.ManifestGuards;
import com.kitten.offlinecalendar.util.recurrence.RecurrenceEngine;
import com.kitten.offlinecalendar.util.recurrence.RecurrenceSerializer;

public class OfflineCalendarApp extends Application {
    private EventRepository eventRepository;
    private CategoryRepository categoryRepository;
    private GetEventsForRangeUseCase getEventsForRangeUseCase;
    private AddEventUseCase addEventUseCase;
    private UpdateEventUseCase updateEventUseCase;
    private DeleteEventUseCase deleteEventUseCase;
    private ExportFutureEventsCsvUseCase exportFutureEventsCsvUseCase;
    private GetCategoriesUseCase getCategoriesUseCase;
    private GetDefaultCategoryUseCase getDefaultCategoryUseCase;
    private AddCategoryUseCase addCategoryUseCase;
    private RenameCategoryUseCase renameCategoryUseCase;
    private DeleteCategoryUseCase deleteCategoryUseCase;
    private UpdateCategoryColorUseCase updateCategoryColorUseCase;
    private CleanupPastEventsUseCase cleanupPastEventsUseCase;

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);

        RecurrenceSerializer recurrenceSerializer = new RecurrenceSerializer();
        EventMapper eventMapper = new EventMapper(recurrenceSerializer);
        CalendarDbHelper dbHelper = new CalendarDbHelper(this);
        CategoryDao categoryDao = new CategoryDao(dbHelper);
        EventDao eventDao = new EventDao(dbHelper, eventMapper);

        categoryRepository = new CategoryRepositoryImpl(categoryDao);
        RecurrenceEngine recurrenceEngine = new RecurrenceEngine();
        eventRepository = new EventRepositoryImpl(eventDao, recurrenceEngine, recurrenceSerializer);
        getEventsForRangeUseCase = new GetEventsForRangeUseCase(eventRepository);
        addEventUseCase = new AddEventUseCase(eventRepository);
        updateEventUseCase = new UpdateEventUseCase(eventRepository);
        deleteEventUseCase = new DeleteEventUseCase(eventRepository);
        exportFutureEventsCsvUseCase = new ExportFutureEventsCsvUseCase(eventRepository, new CsvWriter());
        getCategoriesUseCase = new GetCategoriesUseCase(categoryRepository);
        getDefaultCategoryUseCase = new GetDefaultCategoryUseCase(categoryRepository);
        addCategoryUseCase = new AddCategoryUseCase(categoryRepository);
        renameCategoryUseCase = new RenameCategoryUseCase(categoryRepository);
        deleteCategoryUseCase = new DeleteCategoryUseCase(categoryRepository);
        updateCategoryColorUseCase = new UpdateCategoryColorUseCase(categoryRepository);
        cleanupPastEventsUseCase = new CleanupPastEventsUseCase(eventRepository, recurrenceEngine);

        ManifestGuards.assertNoNetworkPermissions(this);
    }

    public EventRepository getEventRepository() {
        return eventRepository;
    }

    public CategoryRepository getCategoryRepository() {
        return categoryRepository;
    }

    public GetEventsForRangeUseCase getGetEventsForRangeUseCase() {
        return getEventsForRangeUseCase;
    }

    public AddEventUseCase getAddEventUseCase() {
        return addEventUseCase;
    }

    public UpdateEventUseCase getUpdateEventUseCase() {
        return updateEventUseCase;
    }

    public DeleteEventUseCase getDeleteEventUseCase() {
        return deleteEventUseCase;
    }

    public ExportFutureEventsCsvUseCase getExportFutureEventsCsvUseCase() {
        return exportFutureEventsCsvUseCase;
    }

    public GetCategoriesUseCase getGetCategoriesUseCase() {
        return getCategoriesUseCase;
    }

    public GetDefaultCategoryUseCase getGetDefaultCategoryUseCase() {
        return getDefaultCategoryUseCase;
    }

    public AddCategoryUseCase getAddCategoryUseCase() {
        return addCategoryUseCase;
    }

    public RenameCategoryUseCase getRenameCategoryUseCase() {
        return renameCategoryUseCase;
    }

    public DeleteCategoryUseCase getDeleteCategoryUseCase() {
        return deleteCategoryUseCase;
    }

    public UpdateCategoryColorUseCase getUpdateCategoryColorUseCase() {
        return updateCategoryColorUseCase;
    }

    public CleanupPastEventsUseCase getCleanupPastEventsUseCase() {
        return cleanupPastEventsUseCase;
    }
}

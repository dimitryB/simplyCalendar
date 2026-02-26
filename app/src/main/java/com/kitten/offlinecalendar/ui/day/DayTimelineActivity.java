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

package com.kitten.offlinecalendar.ui.day;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kitten.offlinecalendar.OfflineCalendarApp;
import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.domain.usecase.GetEventsForRangeUseCase;
import com.kitten.offlinecalendar.ui.BaseActivity;
import com.kitten.offlinecalendar.ui.edit.EventEditActivity;
import com.kitten.offlinecalendar.util.datetime.TimeUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class DayTimelineActivity extends BaseActivity implements DayTimelineAdapter.Listener {
    public static final String EXTRA_SELECTED_DAY_UTC = "extra_selected_day_utc";

    private static final int REQUEST_ADD_EVENT = 2001;
    private static final int REQUEST_EDIT_EVENT = 2002;
    private static final int WINDOW_DAYS_BEFORE = 30;
    private static final int WINDOW_DAYS_AFTER = 30;
    private static final int DEFAULT_OPEN_HOUR = 9;

    private TextView txtTimelineDate;
    private RecyclerView timelineRecycler;
    private LinearLayoutManager layoutManager;
    private DayTimelineAdapter timelineAdapter;
    private GetEventsForRangeUseCase getEventsForRangeUseCase;

    private long selectedDayStartUtcMillis;
    private long currentWindowStartDayUtcMillis;
    private long currentWindowEndDayUtcMillis;

    private final List<DayTimelineAdapter.HourSlot> slots = new ArrayList<DayTimelineAdapter.HourSlot>();
    private final List<EventInstance> events = new ArrayList<EventInstance>();
    private final Map<Long, Integer> dayFirstPosition = new HashMap<Long, Integer>();

    private boolean programmaticScroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_day_timeline);

        OfflineCalendarApp app = (OfflineCalendarApp) getApplicationContext();
        getEventsForRangeUseCase = app.getGetEventsForRangeUseCase();

        long incomingDay = getIntent().getLongExtra(EXTRA_SELECTED_DAY_UTC, TimeUtil.nowUtcMillis());
        selectedDayStartUtcMillis = TimeUtil.startOfDayUtc(incomingDay, null);

        txtTimelineDate = findViewById(R.id.txtTimelineDate);
        timelineRecycler = findViewById(R.id.timelineRecycler);

        layoutManager = new LinearLayoutManager(this);
        timelineRecycler.setLayoutManager(layoutManager);

        timelineAdapter = new DayTimelineAdapter(this);
        timelineRecycler.setAdapter(timelineAdapter);

        setupButtons();
        setupScrollTracking();

        reloadWindow(selectedDayStartUtcMillis);
        scrollToDayWithHour(selectedDayStartUtcMillis, DEFAULT_OPEN_HOUR, false);
        updateSelectedDateLabel();
    }

    private void setupButtons() {
        Button btnPrev = findViewById(R.id.btnTimelinePrev);
        Button btnNext = findViewById(R.id.btnTimelineNext);
        Button btnToday = findViewById(R.id.btnTimelineToday);
        Button btnAdd = findViewById(R.id.btnTimelineAdd);
        Button btnBack = findViewById(R.id.btnTimelineBack);

        btnPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedDayStartUtcMillis = shiftDay(selectedDayStartUtcMillis, -1);
                ensureWindowForSelectedDay();
                scrollToDay(selectedDayStartUtcMillis, true);
                updateSelectedDateLabel();
            }
        });

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedDayStartUtcMillis = shiftDay(selectedDayStartUtcMillis, 1);
                ensureWindowForSelectedDay();
                scrollToDay(selectedDayStartUtcMillis, true);
                updateSelectedDateLabel();
            }
        });

        btnToday.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedDayStartUtcMillis = TimeUtil.startOfDayUtc(TimeUtil.nowUtcMillis(), null);
                ensureWindowForSelectedDay();
                scrollToDay(selectedDayStartUtcMillis, true);
                updateSelectedDateLabel();
            }
        });

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DayTimelineActivity.this, EventEditActivity.class);
                startActivityForResult(intent, REQUEST_ADD_EVENT);
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void setupScrollTracking() {
        timelineRecycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (programmaticScroll || slots.isEmpty()) {
                    return;
                }

                int first = layoutManager.findFirstVisibleItemPosition();
                if (first < 0 || first >= slots.size()) {
                    return;
                }

                long visibleDayStart = slots.get(first).dayStartUtcMillis;
                if (visibleDayStart != selectedDayStartUtcMillis) {
                    selectedDayStartUtcMillis = visibleDayStart;
                    updateSelectedDateLabel();
                }

                if (first < 24 || first > slots.size() - 24) {
                    long keepDay = selectedDayStartUtcMillis;
                    reloadWindow(keepDay);
                    scrollToDay(keepDay, false);
                }
            }
        });
    }

    private void reloadWindow(long centerDayStartUtcMillis) {
        currentWindowStartDayUtcMillis = shiftDay(centerDayStartUtcMillis, -WINDOW_DAYS_BEFORE);
        currentWindowEndDayUtcMillis = endOfDayUtc(shiftDay(centerDayStartUtcMillis, WINDOW_DAYS_AFTER));

        events.clear();
        events.addAll(getEventsForRangeUseCase.execute(currentWindowStartDayUtcMillis, currentWindowEndDayUtcMillis));

        slots.clear();
        dayFirstPosition.clear();

        long cursor = currentWindowStartDayUtcMillis;
        int position = 0;
        while (cursor <= currentWindowEndDayUtcMillis) {
            DayTimelineAdapter.HourSlot slot = new DayTimelineAdapter.HourSlot();
            slot.startUtcMillis = cursor;
            slot.endUtcMillis = cursor + (60L * 60L * 1000L);
            slot.dayStartUtcMillis = TimeUtil.startOfDayUtc(cursor, null);

            Calendar cal = Calendar.getInstance(TimeZone.getDefault(), Locale.US);
            cal.setTimeInMillis(cursor);
            slot.hourOfDay = cal.get(Calendar.HOUR_OF_DAY);

            if (!dayFirstPosition.containsKey(slot.dayStartUtcMillis)) {
                dayFirstPosition.put(slot.dayStartUtcMillis, position);
            }

            slots.add(slot);
            position++;
            cursor += (60L * 60L * 1000L);
        }

        timelineAdapter.setData(slots, events);
    }

    private void ensureWindowForSelectedDay() {
        if (selectedDayStartUtcMillis < currentWindowStartDayUtcMillis
                || selectedDayStartUtcMillis > TimeUtil.startOfDayUtc(currentWindowEndDayUtcMillis, null)) {
            reloadWindow(selectedDayStartUtcMillis);
        }
    }

    private void scrollToDay(long dayStartUtcMillis, boolean smooth) {
        Integer position = dayFirstPosition.get(dayStartUtcMillis);
        if (position == null) {
            return;
        }
        scrollToPosition(position, smooth);
    }

    private void scrollToDayWithHour(long dayStartUtcMillis, int hourOfDay, boolean smooth) {
        Integer dayPosition = dayFirstPosition.get(dayStartUtcMillis);
        if (dayPosition == null) {
            return;
        }
        int targetHour = Math.max(0, Math.min(23, hourOfDay));
        int position = dayPosition + targetHour;
        if (position >= slots.size()) {
            position = slots.size() - 1;
        }
        scrollToPosition(position, smooth);
    }

    private void scrollToPosition(int position, boolean smooth) {
        programmaticScroll = true;
        if (smooth) {
            timelineRecycler.smoothScrollToPosition(position);
            timelineRecycler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    programmaticScroll = false;
                }
            }, 250L);
        } else {
            layoutManager.scrollToPositionWithOffset(position, 0);
            timelineRecycler.post(new Runnable() {
                @Override
                public void run() {
                    programmaticScroll = false;
                }
            });
        }
    }

    private void updateSelectedDateLabel() {
        txtTimelineDate.setText(TimeUtil.formatDayLabel(selectedDayStartUtcMillis, null));
    }

    private long shiftDay(long dayStartUtcMillis, int amount) {
        Calendar cal = Calendar.getInstance(TimeZone.getDefault(), Locale.US);
        cal.setTimeInMillis(dayStartUtcMillis);
        cal.add(Calendar.DAY_OF_MONTH, amount);
        return TimeUtil.startOfDayUtc(cal.getTimeInMillis(), null);
    }

    private long endOfDayUtc(long dayStartUtcMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getDefault(), Locale.US);
        cal.setTimeInMillis(dayStartUtcMillis);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ADD_EVENT || requestCode == REQUEST_EDIT_EVENT) {
            reloadWindow(selectedDayStartUtcMillis);
            scrollToDay(selectedDayStartUtcMillis, false);
        }
    }

    @Override
    public void onEventClicked(long eventId) {
        Intent intent = new Intent(this, EventEditActivity.class);
        intent.putExtra(EventEditActivity.EXTRA_EVENT_ID, eventId);
        startActivityForResult(intent, REQUEST_EDIT_EVENT);
    }
}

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

package com.kitten.offlinecalendar.ui.month;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.kitten.offlinecalendar.OfflineCalendarApp;
import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.domain.model.EventType;
import com.kitten.offlinecalendar.domain.usecase.GetEventsForRangeUseCase;
import com.kitten.offlinecalendar.util.datetime.RangeUtil;
import com.kitten.offlinecalendar.util.datetime.TimeUtil;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;
import java.util.TimeZone;

public class MonthFragment extends Fragment {
    public interface Listener {
        void onOpenDayRequested(long dayStartUtcMillis);
    }

    private static final String ARG_ANCHOR = "arg_anchor";
    private static final int PAGE_COUNT = 2400;
    private static final int CENTER_PAGE = PAGE_COUNT / 2;
    private static final int BIRTHDAY_RED = Color.parseColor("#EF5350");
    private static final int DEFAULT_CATEGORY_BLUE = Color.parseColor("#42A5F5");

    private long baseMonthStartUtcMillis;
    private GetEventsForRangeUseCase getEventsForRangeUseCase;
    private Listener listener;
    private ViewPager monthPager;

    public static MonthFragment newInstance(long anchorUtcMillis) {
        Bundle args = new Bundle();
        args.putLong(ARG_ANCHOR, anchorUtcMillis);
        MonthFragment fragment = new MonthFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Listener) {
            listener = (Listener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_month, container, false);
        TypefaceUtil.applyToViewTree(requireContext(), root);

        OfflineCalendarApp app = (OfflineCalendarApp) requireContext().getApplicationContext();
        getEventsForRangeUseCase = app.getGetEventsForRangeUseCase();

        long anchorUtcMillis = getArguments() == null
                ? TimeUtil.nowUtcMillis()
                : getArguments().getLong(ARG_ANCHOR, TimeUtil.nowUtcMillis());
        baseMonthStartUtcMillis = monthStartUtc(anchorUtcMillis);

        monthPager = root.findViewById(R.id.monthPager);
        monthPager.setAdapter(new MonthPagerAdapter(inflater));
        monthPager.setCurrentItem(CENTER_PAGE, false);
        monthPager.setOffscreenPageLimit(1);

        return root;
    }

    public void moveByMonths(int delta) {
        if (monthPager == null) {
            return;
        }
        monthPager.setCurrentItem(monthPager.getCurrentItem() + delta, true);
    }

    private class MonthPagerAdapter extends PagerAdapter {
        private final LayoutInflater inflater;

        MonthPagerAdapter(LayoutInflater inflater) {
            this.inflater = inflater;
        }

        @Override
        public int getCount() {
            return PAGE_COUNT;
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            View pageView = inflater.inflate(R.layout.view_month_page, container, false);
            TypefaceUtil.applyToViewTree(requireContext(), pageView);

            final long monthStart = monthForPage(position);
            final TextView monthLabel = pageView.findViewById(R.id.txtMonthLabel);
            monthLabel.setText(TimeUtil.formatMonthLabel(monthStart, null));

            GridView monthGrid = pageView.findViewById(R.id.monthGrid);
            final TextView selectedDayEventsLabel = pageView.findViewById(R.id.txtSelectedDayEventsLabel);
            RecyclerView selectedDayEventsRecycler = pageView.findViewById(R.id.selectedDayEventsRecycler);
            selectedDayEventsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));

            final MonthGridAdapter adapter = new MonthGridAdapter(requireContext());
            final MonthDayEventsAdapter eventsAdapter = new MonthDayEventsAdapter(
                    new MonthDayEventsAdapter.Listener() {
                        @Override
                        public void onEventClicked(EventInstance instance) {
                            if (listener != null) {
                                long dayStartUtc = TimeUtil.startOfDayUtc(
                                        instance.occurrenceStartUtcMillis, instance.timezoneId
                                );
                                listener.onOpenDayRequested(dayStartUtc);
                            }
                        }
                    }
            );
            selectedDayEventsRecycler.setAdapter(eventsAdapter);

            final List<MonthGridAdapter.Cell> cells = buildMonthCells(monthStart);
            adapter.setCells(cells);
            monthGrid.setAdapter(adapter);

            final long[] selectedDayStart = new long[]{resolveInitialSelectedDay(cells)};
            applySelectedDay(cells, adapter, selectedDayStart[0]);
            bindSelectedDayEvents(selectedDayStart[0], selectedDayEventsLabel, eventsAdapter);

            monthGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int pagePosition, long id) {
                    MonthGridAdapter.Cell cell = adapter.getItem(pagePosition);
                    selectedDayStart[0] = cell.dayStartUtcMillis;
                    applySelectedDay(cells, adapter, selectedDayStart[0]);
                    bindSelectedDayEvents(selectedDayStart[0], selectedDayEventsLabel, eventsAdapter);
                }
            });

            container.addView(pageView);
            return pageView;
        }

        @Override
        public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
            container.removeView((View) object);
        }
    }

    private long resolveInitialSelectedDay(List<MonthGridAdapter.Cell> cells) {
        long fallback = cells.isEmpty() ? TimeUtil.startOfDayUtc(TimeUtil.nowUtcMillis(), null)
                : cells.get(0).dayStartUtcMillis;
        for (MonthGridAdapter.Cell cell : cells) {
            if (cell.today && cell.inCurrentMonth) {
                return cell.dayStartUtcMillis;
            }
        }
        for (MonthGridAdapter.Cell cell : cells) {
            if (cell.inCurrentMonth) {
                return cell.dayStartUtcMillis;
            }
        }
        return fallback;
    }

    private void applySelectedDay(List<MonthGridAdapter.Cell> cells,
                                  MonthGridAdapter adapter,
                                  long selectedDayStartUtcMillis) {
        for (MonthGridAdapter.Cell cell : cells) {
            cell.selected = cell.dayStartUtcMillis == selectedDayStartUtcMillis;
        }
        adapter.notifyDataSetChanged();
    }

    private void bindSelectedDayEvents(long dayStartUtcMillis,
                                       TextView label,
                                       MonthDayEventsAdapter eventsAdapter) {
        label.setText(TimeUtil.formatDayLabel(dayStartUtcMillis, null));
        List<EventInstance> events = getEventsForRangeUseCase.execute(RangeUtil.dayRange(dayStartUtcMillis, null));
        eventsAdapter.setItems(events);
    }

    private List<MonthGridAdapter.Cell> buildMonthCells(long monthStartUtc) {
        long todayStartUtcMillis = TimeUtil.startOfDayUtc(TimeUtil.nowUtcMillis(), null);
        Calendar monthCal = Calendar.getInstance(TimeZone.getDefault(), Locale.US);
        monthCal.setTimeInMillis(monthStartUtc);
        monthCal.set(Calendar.DAY_OF_MONTH, 1);
        monthCal.set(Calendar.HOUR_OF_DAY, 0);
        monthCal.set(Calendar.MINUTE, 0);
        monthCal.set(Calendar.SECOND, 0);
        monthCal.set(Calendar.MILLISECOND, 0);

        int currentMonth = monthCal.get(Calendar.MONTH);
        int offset = monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY;
        if (offset < 0) {
            offset += 7;
        }
        monthCal.add(Calendar.DAY_OF_MONTH, -offset);

        Calendar endCal = (Calendar) monthCal.clone();
        endCal.add(Calendar.DAY_OF_MONTH, 41);
        long gridStart = monthCal.getTimeInMillis();
        long gridEnd = RangeUtil.dayRange(endCal.getTimeInMillis(), null).endUtcMillis;

        List<EventInstance> inGrid = getEventsForRangeUseCase.execute(gridStart, gridEnd);
        Map<Long, LinkedHashSet<Integer>> dayMarkers = new HashMap<Long, LinkedHashSet<Integer>>();
        for (EventInstance instance : inGrid) {
            long dayKey = TimeUtil.startOfDayUtc(instance.occurrenceStartUtcMillis, instance.timezoneId);
            LinkedHashSet<Integer> markerColors = dayMarkers.get(dayKey);
            if (markerColors == null) {
                markerColors = new LinkedHashSet<Integer>();
                dayMarkers.put(dayKey, markerColors);
            }

            int markerColor = resolveMarkerColor(instance);
            if (instance.type == EventType.BIRTHDAY) {
                markerColors.remove(BIRTHDAY_RED);
                LinkedHashSet<Integer> reordered = new LinkedHashSet<Integer>();
                reordered.add(BIRTHDAY_RED);
                reordered.addAll(markerColors);
                dayMarkers.put(dayKey, reordered);
            } else {
                markerColors.add(markerColor);
            }
        }

        List<MonthGridAdapter.Cell> cells = new ArrayList<MonthGridAdapter.Cell>();
        Calendar cursor = (Calendar) monthCal.clone();
        for (int i = 0; i < 42; i++) {
            MonthGridAdapter.Cell cell = new MonthGridAdapter.Cell();
            cell.dayStartUtcMillis = cursor.getTimeInMillis();
            cell.dayNumber = cursor.get(Calendar.DAY_OF_MONTH);
            cell.inCurrentMonth = cursor.get(Calendar.MONTH) == currentMonth;
            cell.today = cell.dayStartUtcMillis == todayStartUtcMillis;
            LinkedHashSet<Integer> markerColors = dayMarkers.get(cell.dayStartUtcMillis);
            if (markerColors != null) {
                for (Integer markerColor : markerColors) {
                    if (cell.markerColors.size() >= 4) {
                        break;
                    }
                    cell.markerColors.add(markerColor);
                }
            }
            cell.selected = false;
            cells.add(cell);
            cursor.add(Calendar.DAY_OF_MONTH, 1);
        }
        return cells;
    }

    private int resolveMarkerColor(EventInstance instance) {
        if (instance.type == EventType.BIRTHDAY) {
            return BIRTHDAY_RED;
        }
        if (instance.categoryColorHex == null) {
            return DEFAULT_CATEGORY_BLUE;
        }
        try {
            return Color.parseColor(instance.categoryColorHex);
        } catch (IllegalArgumentException ignored) {
            return DEFAULT_CATEGORY_BLUE;
        }
    }

    private long monthForPage(int position) {
        int offset = position - CENTER_PAGE;
        Calendar cal = Calendar.getInstance(TimeZone.getDefault(), Locale.US);
        cal.setTimeInMillis(baseMonthStartUtcMillis);
        cal.add(Calendar.MONTH, offset);
        return monthStartUtc(cal.getTimeInMillis());
    }

    private long monthStartUtc(long utcMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getDefault(), Locale.US);
        cal.setTimeInMillis(utcMillis);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
}

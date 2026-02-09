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

package com.kitten.offlinecalendar.ui.week;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kitten.offlinecalendar.OfflineCalendarApp;
import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.domain.model.DateRange;
import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.domain.usecase.GetEventsForRangeUseCase;
import com.kitten.offlinecalendar.util.datetime.RangeUtil;
import com.kitten.offlinecalendar.util.datetime.TimeUtil;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class WeekFragment extends Fragment implements WeekAdapter.Listener {
    public interface Listener {
        void onOpenDayRequested(long dayStartUtcMillis);
    }

    private static final String ARG_ANCHOR = "arg_anchor";

    private long anchorUtcMillis;
    private GetEventsForRangeUseCase getEventsForRangeUseCase;
    private WeekAdapter adapter;
    private TextView txtWeekLabel;
    private Listener listener;

    public static WeekFragment newInstance(long anchorUtcMillis) {
        Bundle args = new Bundle();
        args.putLong(ARG_ANCHOR, anchorUtcMillis);
        WeekFragment fragment = new WeekFragment();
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
        View root = inflater.inflate(R.layout.fragment_week, container, false);
        TypefaceUtil.applyToViewTree(requireContext(), root);

        OfflineCalendarApp app = (OfflineCalendarApp) requireContext().getApplicationContext();
        getEventsForRangeUseCase = app.getGetEventsForRangeUseCase();

        if (getArguments() != null) {
            anchorUtcMillis = getArguments().getLong(ARG_ANCHOR, TimeUtil.nowUtcMillis());
        } else {
            anchorUtcMillis = TimeUtil.nowUtcMillis();
        }

        txtWeekLabel = root.findViewById(R.id.txtWeekLabel);
        RecyclerView recyclerView = root.findViewById(R.id.weekRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new WeekAdapter(this);
        recyclerView.setAdapter(adapter);

        refresh();
        return root;
    }

    public void refresh() {
        if (txtWeekLabel == null) {
            return;
        }
        DateRange weekRange = RangeUtil.weekRange(anchorUtcMillis, null);
        txtWeekLabel.setText(TimeUtil.formatWeekLabel(weekRange.startUtcMillis, weekRange.endUtcMillis, null));
        List<EventInstance> events = getEventsForRangeUseCase.execute(weekRange);
        adapter.setBuckets(buildBuckets(weekRange.startUtcMillis, events));
    }

    private List<WeekAdapter.DayBucket> buildBuckets(long weekStartUtc, List<EventInstance> events) {
        List<WeekAdapter.DayBucket> buckets = new ArrayList<WeekAdapter.DayBucket>();
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(weekStartUtc);

        for (int i = 0; i < 7; i++) {
            WeekAdapter.DayBucket bucket = new WeekAdapter.DayBucket();
            bucket.dayStartUtcMillis = day.getTimeInMillis();
            buckets.add(bucket);
            day.add(Calendar.DAY_OF_MONTH, 1);
        }

        for (EventInstance event : events) {
            long eventDay = TimeUtil.startOfDayUtc(event.occurrenceStartUtcMillis, event.timezoneId);
            for (WeekAdapter.DayBucket bucket : buckets) {
                if (bucket.dayStartUtcMillis == eventDay) {
                    bucket.events.add(event);
                    break;
                }
            }
        }
        return buckets;
    }

    @Override
    public void onDayClicked(long dayStartUtcMillis) {
        if (listener != null) {
            listener.onOpenDayRequested(dayStartUtcMillis);
        }
    }
}

package com.kitten.offlinecalendar.ui.month;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.AdapterView;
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
import com.kitten.offlinecalendar.ui.day.DayAdapter;
import com.kitten.offlinecalendar.util.datetime.RangeUtil;
import com.kitten.offlinecalendar.util.datetime.TimeUtil;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

public class MonthFragment extends Fragment implements DayAdapter.Listener {
    public interface Listener {
        void onEditEventRequested(long eventId);
    }

    private static final String ARG_ANCHOR = "arg_anchor";

    private long anchorUtcMillis;
    private long selectedDayStartUtcMillis;
    private GetEventsForRangeUseCase getEventsForRangeUseCase;
    private MonthGridAdapter monthGridAdapter;
    private DayAdapter dayAdapter;
    private TextView txtMonthLabel;
    private TextView txtSelectedDay;
    private Listener listener;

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

        if (getArguments() != null) {
            anchorUtcMillis = getArguments().getLong(ARG_ANCHOR, TimeUtil.nowUtcMillis());
        } else {
            anchorUtcMillis = TimeUtil.nowUtcMillis();
        }
        selectedDayStartUtcMillis = TimeUtil.startOfDayUtc(anchorUtcMillis, null);

        txtMonthLabel = root.findViewById(R.id.txtMonthLabel);
        txtSelectedDay = root.findViewById(R.id.txtSelectedDay);

        GridView monthGrid = root.findViewById(R.id.monthGrid);
        monthGridAdapter = new MonthGridAdapter(requireContext());
        monthGrid.setAdapter(monthGridAdapter);
        monthGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                MonthGridAdapter.Cell cell = monthGridAdapter.getItem(position);
                selectedDayStartUtcMillis = cell.dayStartUtcMillis;
                refresh();
            }
        });

        RecyclerView dayEvents = root.findViewById(R.id.dayEventsRecycler);
        dayEvents.setLayoutManager(new LinearLayoutManager(requireContext()));
        dayAdapter = new DayAdapter(this);
        dayEvents.setAdapter(dayAdapter);

        refresh();
        return root;
    }

    public void refresh() {
        if (txtMonthLabel == null) {
            return;
        }

        txtMonthLabel.setText(TimeUtil.formatMonthLabel(anchorUtcMillis, null));

        MonthBuildResult result = buildMonthCells(anchorUtcMillis, selectedDayStartUtcMillis);
        monthGridAdapter.setCells(result.cells);

        txtSelectedDay.setText(TimeUtil.formatDayLabel(selectedDayStartUtcMillis, null));
        dayAdapter.setItems(getEventsForRangeUseCase.execute(RangeUtil.dayRange(selectedDayStartUtcMillis, null)));
    }

    @Override
    public void onEventClicked(EventInstance instance) {
        if (listener != null) {
            listener.onEditEventRequested(instance.eventId);
        }
    }

    private MonthBuildResult buildMonthCells(long monthAnchorUtc, long selectedUtc) {
        Calendar monthCal = Calendar.getInstance(TimeZone.getDefault(), Locale.US);
        monthCal.setTimeInMillis(monthAnchorUtc);
        monthCal.set(Calendar.DAY_OF_MONTH, 1);
        monthCal.set(Calendar.HOUR_OF_DAY, 0);
        monthCal.set(Calendar.MINUTE, 0);
        monthCal.set(Calendar.SECOND, 0);
        monthCal.set(Calendar.MILLISECOND, 0);

        int currentMonth = monthCal.get(Calendar.MONTH);
        int offset = monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
        if (offset < 0) {
            offset += 7;
        }
        monthCal.add(Calendar.DAY_OF_MONTH, -offset);

        Calendar endCal = (Calendar) monthCal.clone();
        endCal.add(Calendar.DAY_OF_MONTH, 41);
        long gridStart = monthCal.getTimeInMillis();
        long gridEnd = RangeUtil.dayRange(endCal.getTimeInMillis(), null).endUtcMillis;

        List<EventInstance> inGrid = getEventsForRangeUseCase.execute(gridStart, gridEnd);
        Set<Long> daysWithEvents = new HashSet<Long>();
        for (EventInstance instance : inGrid) {
            daysWithEvents.add(TimeUtil.startOfDayUtc(instance.occurrenceStartUtcMillis, instance.timezoneId));
        }

        List<MonthGridAdapter.Cell> cells = new ArrayList<MonthGridAdapter.Cell>();
        Calendar cursor = (Calendar) monthCal.clone();
        for (int i = 0; i < 42; i++) {
            MonthGridAdapter.Cell cell = new MonthGridAdapter.Cell();
            cell.dayStartUtcMillis = cursor.getTimeInMillis();
            cell.dayNumber = cursor.get(Calendar.DAY_OF_MONTH);
            cell.inCurrentMonth = cursor.get(Calendar.MONTH) == currentMonth;
            cell.hasEvents = daysWithEvents.contains(cell.dayStartUtcMillis);
            cell.selected = cell.dayStartUtcMillis == selectedUtc;
            cells.add(cell);
            cursor.add(Calendar.DAY_OF_MONTH, 1);
        }

        MonthBuildResult result = new MonthBuildResult();
        result.cells = cells;
        return result;
    }

    private static class MonthBuildResult {
        List<MonthGridAdapter.Cell> cells;
    }
}

package com.kitten.offlinecalendar.ui.day;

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

import java.util.List;

public class DayFragment extends Fragment implements DayAdapter.Listener {
    public interface Listener {
        void onEditEventRequested(long eventId);
    }

    private static final String ARG_ANCHOR = "arg_anchor";

    private long anchorUtcMillis;
    private Listener listener;
    private GetEventsForRangeUseCase getEventsForRangeUseCase;
    private DayAdapter adapter;
    private TextView txtDayLabel;

    public static DayFragment newInstance(long anchorUtcMillis) {
        Bundle args = new Bundle();
        args.putLong(ARG_ANCHOR, anchorUtcMillis);
        DayFragment fragment = new DayFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Listener) {
            listener = (Listener) context;
        }
        OfflineCalendarApp app = (OfflineCalendarApp) context.getApplicationContext();
        getEventsForRangeUseCase = app.getGetEventsForRangeUseCase();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_day, container, false);
        TypefaceUtil.applyToViewTree(requireContext(), root);

        if (getArguments() != null) {
            anchorUtcMillis = getArguments().getLong(ARG_ANCHOR, TimeUtil.nowUtcMillis());
        } else {
            anchorUtcMillis = TimeUtil.nowUtcMillis();
        }

        txtDayLabel = root.findViewById(R.id.txtDayLabel);
        RecyclerView recyclerView = root.findViewById(R.id.dayRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DayAdapter(this);
        recyclerView.setAdapter(adapter);

        refresh();
        return root;
    }

    public void refresh() {
        if (getContext() == null || txtDayLabel == null) {
            return;
        }
        DateRange range = RangeUtil.dayRange(anchorUtcMillis, null);
        txtDayLabel.setText(TimeUtil.formatDayLabel(anchorUtcMillis, null));
        List<EventInstance> items = getEventsForRangeUseCase.execute(range);
        adapter.setItems(items);
    }

    @Override
    public void onEventClicked(EventInstance instance) {
        if (listener != null) {
            listener.onEditEventRequested(instance.eventId);
        }
    }
}

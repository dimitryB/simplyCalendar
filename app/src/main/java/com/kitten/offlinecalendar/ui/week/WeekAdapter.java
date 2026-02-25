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

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.domain.model.EventInstance;
import com.kitten.offlinecalendar.util.datetime.TimeUtil;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.util.ArrayList;
import java.util.List;

public class WeekAdapter extends RecyclerView.Adapter<WeekAdapter.Holder> {
    public interface Listener {
        void onDayClicked(long dayStartUtcMillis);
    }

    public static class DayBucket {
        public long dayStartUtcMillis;
        public List<EventInstance> events = new ArrayList<EventInstance>();
    }

    private final List<DayBucket> buckets = new ArrayList<DayBucket>();
    private final Listener listener;
    private final long todayStartUtcMillis = TimeUtil.startOfDayUtc(TimeUtil.nowUtcMillis(), null);

    public WeekAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setBuckets(List<DayBucket> newBuckets) {
        buckets.clear();
        if (newBuckets != null) {
            buckets.addAll(newBuckets);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_week_day, parent, false);
        TypefaceUtil.applyToViewTree(parent.getContext(), view);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        final DayBucket bucket = buckets.get(position);
        holder.dayHeader.setText(TimeUtil.formatDayLabel(bucket.dayStartUtcMillis, null));
        holder.itemView.setBackgroundResource(
                bucket.dayStartUtcMillis == todayStartUtcMillis ? R.drawable.bg_today : R.drawable.bg_surface
        );
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onDayClicked(bucket.dayStartUtcMillis);
                }
            }
        });

        if (bucket.events.isEmpty()) {
            holder.dayEvents.setText("No events");
            return;
        }

        StringBuilder lines = new StringBuilder();
        for (int i = 0; i < bucket.events.size(); i++) {
            EventInstance event = bucket.events.get(i);
            String time = event.allDay
                    ? "All-day"
                    : TimeUtil.formatTimeOrAllDay(event.occurrenceStartUtcMillis, false, event.timezoneId);
            lines.append(time).append(" • ").append(event.title);
            if (i < bucket.events.size() - 1) {
                lines.append("\n");
            }
        }
        holder.dayEvents.setText(lines.toString());
    }

    @Override
    public int getItemCount() {
        return buckets.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView dayHeader;
        final TextView dayEvents;

        Holder(@NonNull View itemView) {
            super(itemView);
            dayHeader = itemView.findViewById(R.id.txtDayHeader);
            dayEvents = itemView.findViewById(R.id.txtDayEvents);
        }
    }
}

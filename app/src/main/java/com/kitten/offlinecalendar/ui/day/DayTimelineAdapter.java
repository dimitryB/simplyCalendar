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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class DayTimelineAdapter extends RecyclerView.Adapter<DayTimelineAdapter.Holder> {
    public static class HourSlot {
        public long startUtcMillis;
        public long endUtcMillis;
        public long dayStartUtcMillis;
        public int hourOfDay;
    }

    private final List<HourSlot> slots = new ArrayList<HourSlot>();
    private final List<EventInstance> events = new ArrayList<EventInstance>();

    private final SimpleDateFormat hourFormat = new SimpleDateFormat("HH:00", Locale.US);
    private final SimpleDateFormat dayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.US);

    public void setData(List<HourSlot> newSlots, List<EventInstance> newEvents) {
        slots.clear();
        events.clear();
        if (newSlots != null) {
            slots.addAll(newSlots);
        }
        if (newEvents != null) {
            events.addAll(newEvents);
        }
        notifyDataSetChanged();
    }

    public HourSlot getSlot(int position) {
        return slots.get(position);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hour_timeline, parent, false);
        TypefaceUtil.applyToViewTree(parent.getContext(), view);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        HourSlot slot = slots.get(position);

        TimeZone zone = TimeZone.getDefault();
        hourFormat.setTimeZone(zone);
        dayFormat.setTimeZone(zone);

        holder.hourLabel.setText(hourFormat.format(new Date(slot.startUtcMillis)));

        if (slot.hourOfDay == 0) {
            holder.dayHeader.setVisibility(View.VISIBLE);
            holder.dayHeader.setText(dayFormat.format(new Date(slot.dayStartUtcMillis)));
        } else {
            holder.dayHeader.setVisibility(View.GONE);
        }

        holder.hourEvents.setText(buildSlotEventText(slot));
    }

    @Override
    public int getItemCount() {
        return slots.size();
    }

    private String buildSlotEventText(HourSlot slot) {
        StringBuilder lines = new StringBuilder();
        for (EventInstance event : events) {
            if (!overlapsSlot(event, slot)) {
                continue;
            }

            if (event.allDay) {
                if (slot.hourOfDay == 0) {
                    appendLine(lines, "All-day • " + event.title);
                }
                continue;
            }

            String prefix = TimeUtil.formatTimeOrAllDay(event.occurrenceStartUtcMillis, false, event.timezoneId);
            appendLine(lines, prefix + " • " + event.title);
        }

        if (lines.length() == 0) {
            return "No events";
        }
        return lines.toString();
    }

    private void appendLine(StringBuilder lines, String line) {
        if (lines.length() > 0) {
            lines.append("\n");
        }
        lines.append(line);
    }

    private boolean overlapsSlot(EventInstance event, HourSlot slot) {
        long eventStart = event.occurrenceStartUtcMillis;
        long eventEnd;
        if (event.occurrenceEndUtcMillis != null) {
            eventEnd = event.occurrenceEndUtcMillis;
        } else if (event.allDay) {
            eventEnd = eventStart + (24L * 60L * 60L * 1000L) - 1L;
        } else {
            eventEnd = eventStart + (60L * 60L * 1000L);
        }
        return eventStart < slot.endUtcMillis && eventEnd >= slot.startUtcMillis;
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView dayHeader;
        final TextView hourLabel;
        final TextView hourEvents;

        Holder(@NonNull View itemView) {
            super(itemView);
            dayHeader = itemView.findViewById(R.id.txtHourDayHeader);
            hourLabel = itemView.findViewById(R.id.txtHourLabel);
            hourEvents = itemView.findViewById(R.id.txtHourEvents);
        }
    }
}

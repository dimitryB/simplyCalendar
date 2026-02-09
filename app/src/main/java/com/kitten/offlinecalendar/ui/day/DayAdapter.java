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

import java.util.ArrayList;
import java.util.List;

public class DayAdapter extends RecyclerView.Adapter<DayAdapter.Holder> {
    public interface Listener {
        void onEventClicked(EventInstance instance);
    }

    private final List<EventInstance> items = new ArrayList<EventInstance>();
    private final Listener listener;

    public DayAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<EventInstance> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event_simple, parent, false);
        TypefaceUtil.applyToViewTree(parent.getContext(), view);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        final EventInstance item = items.get(position);
        holder.title.setText(item.title);

        String start = TimeUtil.formatTimeOrAllDay(item.occurrenceStartUtcMillis, item.allDay, item.timezoneId);
        String end = item.occurrenceEndUtcMillis == null
                ? ""
                : TimeUtil.formatTimeOrAllDay(item.occurrenceEndUtcMillis, item.allDay, item.timezoneId);

        StringBuilder meta = new StringBuilder();
        if (item.allDay) {
            meta.append("All-day");
        } else {
            meta.append(start);
            if (end.length() > 0) {
                meta.append(" - ").append(end);
            }
        }
        meta.append("  •  ").append(item.type.name());
        if (item.notes != null && item.notes.trim().length() > 0) {
            meta.append("\n").append(item.notes.trim());
        }
        holder.meta.setText(meta.toString());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onEventClicked(item);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView meta;

        Holder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            meta = itemView.findViewById(R.id.txtMeta);
        }
    }
}

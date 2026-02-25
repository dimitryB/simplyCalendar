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
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.util.ArrayList;
import java.util.List;

public class MonthGridAdapter extends BaseAdapter {
    public static class Cell {
        public long dayStartUtcMillis;
        public int dayNumber;
        public boolean inCurrentMonth;
        public boolean selected;
        public boolean today;
        public List<Integer> markerColors = new ArrayList<Integer>();
    }

    private final List<Cell> cells = new ArrayList<Cell>();
    private final LayoutInflater inflater;

    public MonthGridAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
    }

    public void setCells(List<Cell> newCells) {
        cells.clear();
        if (newCells != null) {
            cells.addAll(newCells);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return cells.size();
    }

    @Override
    public Cell getItem(int i) {
        return cells.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_month_day, parent, false);
            TypefaceUtil.applyToViewTree(parent.getContext(), view);
        }

        Cell cell = getItem(position);
        TextView dayNumber = view.findViewById(R.id.txtDayNumber);
        View dot1 = view.findViewById(R.id.dot1);
        View dot2 = view.findViewById(R.id.dot2);
        View dot3 = view.findViewById(R.id.dot3);
        View dot4 = view.findViewById(R.id.dot4);

        dayNumber.setText(String.valueOf(cell.dayNumber));
        dayNumber.setAlpha(cell.inCurrentMonth ? 1f : 0.4f);
        if (cell.selected) {
            view.setBackgroundResource(R.drawable.bg_selected);
        } else if (cell.today) {
            view.setBackgroundResource(R.drawable.bg_today);
        } else {
            view.setBackgroundResource(R.drawable.bg_surface);
        }

        View[] dots = new View[]{dot1, dot2, dot3, dot4};
        for (int i = 0; i < dots.length; i++) {
            dots[i].setVisibility(View.GONE);
        }

        int size = Math.min(dots.length, cell.markerColors.size());
        for (int i = 0; i < size; i++) {
            dots[i].setVisibility(View.VISIBLE);
            dots[i].setBackground(makeDotDrawable(cell.markerColors.get(i)));
        }
        return view;
    }

    private GradientDrawable makeDotDrawable(int color) {
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(color);
        return dot;
    }
}

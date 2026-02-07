package com.kitten.offlinecalendar.ui.month;

import android.content.Context;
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
        public boolean hasEvents;
        public boolean selected;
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
        View marker = view.findViewById(R.id.viewMarker);

        dayNumber.setText(String.valueOf(cell.dayNumber));
        dayNumber.setAlpha(cell.inCurrentMonth ? 1f : 0.4f);
        marker.setVisibility(cell.hasEvents ? View.VISIBLE : View.GONE);
        view.setBackgroundResource(cell.selected ? R.drawable.bg_selected : R.drawable.bg_surface);
        return view;
    }
}

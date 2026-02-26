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

package com.kitten.offlinecalendar.ui.category;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.domain.model.Category;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.util.ArrayList;
import java.util.List;

public class CategoryManagementAdapter extends RecyclerView.Adapter<CategoryManagementAdapter.Holder> {
    public interface Listener {
        void onRenameRequested(Category category);

        void onDeleteRequested(Category category);
    }

    private final List<Category> items = new ArrayList<Category>();
    private final Listener listener;

    public CategoryManagementAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Category> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_management, parent, false);
        TypefaceUtil.applyToViewTree(parent.getContext(), view);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        final Category category = items.get(position);
        holder.categoryName.setText(category.name + (category.isDefault ? " (Default)" : ""));
        holder.colorView.setBackground(makeColorBadge(category.colorHex));
        holder.renameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onRenameRequested(category);
                }
            }
        });
        holder.deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onDeleteRequested(category);
                }
            }
        });
    }

    private GradientDrawable makeColorBadge(String colorHex) {
        GradientDrawable badge = new GradientDrawable();
        badge.setShape(GradientDrawable.OVAL);
        int parsedColor;
        try {
            parsedColor = Color.parseColor(colorHex);
        } catch (IllegalArgumentException ignored) {
            parsedColor = Color.GRAY;
        }
        badge.setColor(parsedColor);
        badge.setStroke(1, Color.parseColor("#7A8A99"));
        return badge;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final View colorView;
        final TextView categoryName;
        final Button renameButton;
        final Button deleteButton;

        Holder(@NonNull View itemView) {
            super(itemView);
            colorView = itemView.findViewById(R.id.viewCategoryColor);
            categoryName = itemView.findViewById(R.id.txtCategoryName);
            renameButton = itemView.findViewById(R.id.btnRenameCategory);
            deleteButton = itemView.findViewById(R.id.btnDeleteCategory);
        }
    }
}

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

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kitten.offlinecalendar.OfflineCalendarApp;
import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.domain.model.Category;
import com.kitten.offlinecalendar.ui.BaseActivity;

import java.util.ArrayList;
import java.util.List;

public class CategoryManagementActivity extends BaseActivity implements CategoryManagementAdapter.Listener {
    private static final String RESERVED_BIRTHDAY_RED = "#EF5350";

    private OfflineCalendarApp app;
    private CategoryManagementAdapter adapter;

    private EditText editCategoryName;
    private Spinner spinnerCategoryColor;
    private List<ColorOption> colorOptions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_management);

        app = (OfflineCalendarApp) getApplicationContext();

        editCategoryName = findViewById(R.id.editCategoryName);
        spinnerCategoryColor = findViewById(R.id.spinnerCategoryColor);
        Button btnAddCategory = findViewById(R.id.btnAddCategory);

        setupColorSpinner();

        RecyclerView recyclerView = findViewById(R.id.categoryRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryManagementAdapter(this);
        recyclerView.setAdapter(adapter);

        btnAddCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addCategory();
            }
        });

        refreshCategories();
    }

    private void setupColorSpinner() {
        colorOptions = new ArrayList<ColorOption>();
        colorOptions.add(new ColorOption("Blue", "#42A5F5"));
        colorOptions.add(new ColorOption("Green", "#66BB6A"));
        colorOptions.add(new ColorOption("Orange", "#FF9800"));
        colorOptions.add(new ColorOption("Cyan", "#26C6DA"));
        colorOptions.add(new ColorOption("Yellow", "#FDD835"));
        colorOptions.add(new ColorOption("Pink", "#EC407A"));

        ArrayAdapter<ColorOption> colorAdapter = new ArrayAdapter<ColorOption>(
                this,
                android.R.layout.simple_spinner_item,
                colorOptions
        );
        colorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoryColor.setAdapter(colorAdapter);
        spinnerCategoryColor.setSelection(0);
    }

    private void addCategory() {
        String name = editCategoryName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, getString(R.string.title) + " is required", Toast.LENGTH_SHORT).show();
            return;
        }
        ColorOption selectedColor = (ColorOption) spinnerCategoryColor.getSelectedItem();
        if (selectedColor == null) {
            return;
        }
        if (RESERVED_BIRTHDAY_RED.equalsIgnoreCase(selectedColor.hex)) {
            Toast.makeText(this, R.string.reserved_red_error, Toast.LENGTH_SHORT).show();
            return;
        }

        long id = app.getAddCategoryUseCase().execute(name, selectedColor.hex);
        if (id <= 0) {
            Toast.makeText(this, R.string.add_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        editCategoryName.setText("");
        refreshCategories();
    }

    private void refreshCategories() {
        List<Category> categories = app.getGetCategoriesUseCase().execute();
        adapter.setItems(categories);
    }

    @Override
    public void onRenameRequested(final Category category) {
        final EditText input = new EditText(this);
        input.setText(category.name);
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
                .setTitle(R.string.rename)
                .setView(input)
                .setPositiveButton(R.string.save_name, (dialog, which) -> {
                    String updated = input.getText().toString().trim();
                    if (updated.length() == 0) {
                        return;
                    }
                    app.getRenameCategoryUseCase().execute(category.id, updated);
                    refreshCategories();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onDeleteRequested(final Category category) {
        if (category.isDefault) {
            Toast.makeText(this, R.string.default_category_protected, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirm_delete_category)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    app.getDeleteCategoryUseCase().execute(category.id);
                    refreshCategories();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static class ColorOption {
        final String label;
        final String hex;

        ColorOption(String label, String hex) {
            this.label = label;
            this.hex = hex;
        }

        @Override
        public String toString() {
            return label + " (" + hex + ")";
        }
    }
}

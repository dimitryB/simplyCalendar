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

package com.kitten.offlinecalendar.ui.edit;

import android.app.DatePickerDialog;
import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.domain.model.RecurrenceRule;
import com.kitten.offlinecalendar.util.datetime.TimeUtil;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.util.Calendar;
import java.util.Locale;

public class RecurrenceEditorView extends LinearLayout {
    private Spinner spinnerFrequency;
    private EditText editInterval;
    private CheckBox checkSun;
    private CheckBox checkMon;
    private CheckBox checkTue;
    private CheckBox checkWed;
    private CheckBox checkThu;
    private CheckBox checkFri;
    private CheckBox checkSat;
    private EditText editMonthDay;
    private Spinner spinnerEndCondition;
    private Button btnPickUntil;
    private EditText editCount;
    private View weekdaysContainer;

    private Long selectedUntilUtc;

    public RecurrenceEditorView(Context context) {
        super(context);
        init(context);
    }

    public RecurrenceEditorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public RecurrenceEditorView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_recurrence_editor, this, true);
        TypefaceUtil.applyToViewTree(context, this);

        spinnerFrequency = findViewById(R.id.spinnerFrequency);
        editInterval = findViewById(R.id.editInterval);
        checkSun = findViewById(R.id.checkSun);
        checkMon = findViewById(R.id.checkMon);
        checkTue = findViewById(R.id.checkTue);
        checkWed = findViewById(R.id.checkWed);
        checkThu = findViewById(R.id.checkThu);
        checkFri = findViewById(R.id.checkFri);
        checkSat = findViewById(R.id.checkSat);
        editMonthDay = findViewById(R.id.editMonthDay);
        spinnerEndCondition = findViewById(R.id.spinnerEndCondition);
        btnPickUntil = findViewById(R.id.btnPickUntil);
        editCount = findViewById(R.id.editCount);
        weekdaysContainer = findViewById(R.id.weekdaysContainer);

        ArrayAdapter<String> freqAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item,
                new String[]{"DAILY", "WEEKLY", "MONTHLY", "YEARLY"});
        freqAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrequency.setAdapter(freqAdapter);

        ArrayAdapter<String> endAdapter = new ArrayAdapter<String>(context, android.R.layout.simple_spinner_item,
                new String[]{"NONE", "UNTIL", "COUNT"});
        endAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEndCondition.setAdapter(endAdapter);

        spinnerFrequency.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateVisibility();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        spinnerEndCondition.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateVisibility();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        btnPickUntil.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                pickUntilDate();
            }
        });

        selectedUntilUtc = null;
        updateVisibility();
    }

    public void setBirthdayMode(boolean birthdayMode) {
        spinnerFrequency.setEnabled(!birthdayMode);
        if (birthdayMode) {
            spinnerFrequency.setSelection(3); // YEARLY
        }
    }

    public void setRule(RecurrenceRule rule) {
        if (rule == null) {
            return;
        }
        spinnerFrequency.setSelection(Math.max(0, rule.frequency.ordinal()));
        editInterval.setText(String.valueOf(Math.max(1, rule.interval)));

        checkSun.setChecked(rule.byWeekDays.contains(Calendar.SUNDAY));
        checkMon.setChecked(rule.byWeekDays.contains(Calendar.MONDAY));
        checkTue.setChecked(rule.byWeekDays.contains(Calendar.TUESDAY));
        checkWed.setChecked(rule.byWeekDays.contains(Calendar.WEDNESDAY));
        checkThu.setChecked(rule.byWeekDays.contains(Calendar.THURSDAY));
        checkFri.setChecked(rule.byWeekDays.contains(Calendar.FRIDAY));
        checkSat.setChecked(rule.byWeekDays.contains(Calendar.SATURDAY));

        editMonthDay.setText(rule.byMonthDay == null ? "" : String.valueOf(rule.byMonthDay));

        if (rule.endCondition != null) {
            spinnerEndCondition.setSelection(rule.endCondition.ordinal());
        }
        selectedUntilUtc = rule.untilUtcMillis;
        if (rule.count != null) {
            editCount.setText(String.valueOf(rule.count));
        }
        updateUntilButtonLabel();
        updateVisibility();
    }

    public RecurrenceRule getRule() {
        RecurrenceRule rule = new RecurrenceRule();
        rule.frequency = RecurrenceRule.Frequency.valueOf((String) spinnerFrequency.getSelectedItem());

        int interval = 1;
        try {
            interval = Integer.parseInt(editInterval.getText().toString().trim());
        } catch (Exception ignored) {
        }
        rule.interval = Math.max(1, interval);

        if (checkSun.isChecked()) rule.byWeekDays.add(Calendar.SUNDAY);
        if (checkMon.isChecked()) rule.byWeekDays.add(Calendar.MONDAY);
        if (checkTue.isChecked()) rule.byWeekDays.add(Calendar.TUESDAY);
        if (checkWed.isChecked()) rule.byWeekDays.add(Calendar.WEDNESDAY);
        if (checkThu.isChecked()) rule.byWeekDays.add(Calendar.THURSDAY);
        if (checkFri.isChecked()) rule.byWeekDays.add(Calendar.FRIDAY);
        if (checkSat.isChecked()) rule.byWeekDays.add(Calendar.SATURDAY);

        if (!TextUtils.isEmpty(editMonthDay.getText())) {
            try {
                int monthDay = Integer.parseInt(editMonthDay.getText().toString().trim());
                if (monthDay >= 1 && monthDay <= 31) {
                    rule.byMonthDay = monthDay;
                }
            } catch (Exception ignored) {
            }
        }

        rule.endCondition = RecurrenceRule.EndCondition.valueOf((String) spinnerEndCondition.getSelectedItem());
        if (rule.endCondition == RecurrenceRule.EndCondition.UNTIL) {
            rule.untilUtcMillis = selectedUntilUtc;
        }
        if (rule.endCondition == RecurrenceRule.EndCondition.COUNT) {
            try {
                int count = Integer.parseInt(editCount.getText().toString().trim());
                if (count > 0) {
                    rule.count = count;
                }
            } catch (Exception ignored) {
            }
        }

        return rule;
    }

    private void updateVisibility() {
        String freq = (String) spinnerFrequency.getSelectedItem();
        boolean weekly = "WEEKLY".equals(freq);
        boolean monthlyOrYearly = "MONTHLY".equals(freq) || "YEARLY".equals(freq);

        weekdaysContainer.setVisibility(weekly ? View.VISIBLE : View.GONE);
        editMonthDay.setVisibility(monthlyOrYearly ? View.VISIBLE : View.GONE);

        String end = (String) spinnerEndCondition.getSelectedItem();
        btnPickUntil.setVisibility("UNTIL".equals(end) ? View.VISIBLE : View.GONE);
        editCount.setVisibility("COUNT".equals(end) ? View.VISIBLE : View.GONE);
    }

    private void pickUntilDate() {
        final Calendar cal = Calendar.getInstance();
        if (selectedUntilUtc != null) {
            cal.setTimeInMillis(selectedUntilUtc);
        }
        DatePickerDialog dialog = new DatePickerDialog(getContext(), new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                Calendar until = Calendar.getInstance();
                until.set(year, month, dayOfMonth, 23, 59, 59);
                until.set(Calendar.MILLISECOND, 999);
                selectedUntilUtc = until.getTimeInMillis();
                updateUntilButtonLabel();
            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void updateUntilButtonLabel() {
        if (selectedUntilUtc == null) {
            btnPickUntil.setText(getResources().getString(R.string.until_date));
            return;
        }
        btnPickUntil.setText(String.format(Locale.US, "%s: %s",
                getResources().getString(R.string.until_date),
                TimeUtil.formatDayLabel(selectedUntilUtc, null)));
    }
}

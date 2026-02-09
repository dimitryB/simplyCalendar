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
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.kitten.offlinecalendar.OfflineCalendarApp;
import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.domain.model.Event;
import com.kitten.offlinecalendar.domain.model.EventMarkerCategory;
import com.kitten.offlinecalendar.domain.model.EventType;
import com.kitten.offlinecalendar.domain.model.RecurrenceRule;
import com.kitten.offlinecalendar.ui.BaseActivity;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class EventEditActivity extends BaseActivity {
    public static final String EXTRA_EVENT_ID = "extra_event_id";

    private EditText editTitle;
    private EditText editNotes;
    private Spinner spinnerType;
    private CheckBox checkAllDay;
    private CheckBox checkGreenCategory;
    private TextView txtTimezoneLabel;
    private Spinner spinnerTimezone;
    private TextView txtStartSection;
    private Button btnStartDate;
    private Button btnStartTime;
    private TextView txtEndSection;
    private Button btnEndDate;
    private Button btnEndTime;
    private RecurrenceEditorView recurrenceEditor;
    private Button btnSave;
    private Button btnCancel;
    private Button btnDelete;

    private OfflineCalendarApp app;
    private Event loadedEvent;
    private Calendar startCal;
    private Calendar endCal;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.US);
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_edit);
        app = (OfflineCalendarApp) getApplicationContext();

        dateFormat.setTimeZone(TimeZone.getDefault());
        timeFormat.setTimeZone(TimeZone.getDefault());

        bindViews();
        setupTypeSpinner();
        setupTimezoneSpinner();

        startCal = Calendar.getInstance();
        endCal = Calendar.getInstance();
        endCal.add(Calendar.HOUR_OF_DAY, 1);

        wireListeners();

        long eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, -1L);
        if (eventId > 0) {
            loadedEvent = app.getEventRepository().getEvent(eventId);
            bindLoadedEvent();
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            btnDelete.setVisibility(View.GONE);
            spinnerType.setSelection(0);
            checkAllDay.setChecked(false);
            checkGreenCategory.setChecked(false);
            setTimezoneSelection(TimeZone.getDefault().getID());
            updateTypeUi();
            updateDateButtons();
            focusTitleInput();
        }

        TypefaceUtil.applyToViewTree(this, getWindow().getDecorView());
    }

    private void bindViews() {
        editTitle = findViewById(R.id.editTitle);
        editNotes = findViewById(R.id.editNotes);
        spinnerType = findViewById(R.id.spinnerType);
        checkAllDay = findViewById(R.id.checkAllDay);
        checkGreenCategory = findViewById(R.id.checkGreenCategory);
        txtTimezoneLabel = findViewById(R.id.txtTimezoneLabel);
        spinnerTimezone = findViewById(R.id.spinnerTimezone);
        txtStartSection = findViewById(R.id.txtStartSection);
        btnStartDate = findViewById(R.id.btnStartDate);
        btnStartTime = findViewById(R.id.btnStartTime);
        txtEndSection = findViewById(R.id.txtEndSection);
        btnEndDate = findViewById(R.id.btnEndDate);
        btnEndTime = findViewById(R.id.btnEndTime);
        recurrenceEditor = findViewById(R.id.recurrenceEditor);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void setupTypeSpinner() {
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                new String[]{EventType.SINGLE.name(), EventType.RECURRING.name(), EventType.BIRTHDAY.name()});
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);
    }

    private void setupTimezoneSpinner() {
        String[] timezones = TimeZone.getAvailableIDs();
        Arrays.sort(timezones);
        ArrayAdapter<String> timezoneAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item,
                timezones);
        timezoneAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTimezone.setAdapter(timezoneAdapter);
    }

    private void wireListeners() {
        spinnerType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateTypeUi();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        checkAllDay.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                updateDateSectionVisibility();
                updateDateButtons();
            }
        });

        btnStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDate(startCal, new Runnable() {
                    @Override
                    public void run() {
                        updateDateButtons();
                    }
                });
            }
        });

        btnStartTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickTime(startCal, new Runnable() {
                    @Override
                    public void run() {
                        updateDateButtons();
                    }
                });
            }
        });

        btnEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDate(endCal, new Runnable() {
                    @Override
                    public void run() {
                        updateDateButtons();
                    }
                });
            }
        });

        btnEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickTime(endCal, new Runnable() {
                    @Override
                    public void run() {
                        updateDateButtons();
                    }
                });
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                delete();
            }
        });
    }

    private void bindLoadedEvent() {
        if (loadedEvent == null) {
            return;
        }

        editTitle.setText(loadedEvent.title);
        editNotes.setText(loadedEvent.notes);
        spinnerType.setSelection(loadedEvent.type.ordinal());
        checkAllDay.setChecked(loadedEvent.allDay);
        checkGreenCategory.setChecked(loadedEvent.markerCategory == EventMarkerCategory.GREEN);

        startCal.setTimeInMillis(loadedEvent.startUtcMillis);
        if (loadedEvent.endUtcMillis != null) {
            endCal.setTimeInMillis(loadedEvent.endUtcMillis);
        } else {
            endCal.setTimeInMillis(loadedEvent.startUtcMillis + (60L * 60L * 1000L));
        }

        if (loadedEvent.timezoneId != null) {
            setTimezoneSelection(loadedEvent.timezoneId);
        } else {
            setTimezoneSelection(TimeZone.getDefault().getID());
        }

        if (loadedEvent.recurrenceRule != null) {
            recurrenceEditor.setRule(loadedEvent.recurrenceRule);
        }

        updateTypeUi();
        updateDateButtons();
        focusTitleInput();
    }

    private void setTimezoneSelection(String timezoneId) {
        ArrayAdapter<?> adapter = (ArrayAdapter<?>) spinnerTimezone.getAdapter();
        if (adapter == null) {
            return;
        }
        for (int i = 0; i < adapter.getCount(); i++) {
            Object item = adapter.getItem(i);
            if (item != null && timezoneId.equals(item.toString())) {
                spinnerTimezone.setSelection(i);
                return;
            }
        }
    }

    private void updateTypeUi() {
        EventType selectedType = EventType.valueOf((String) spinnerType.getSelectedItem());
        boolean birthday = selectedType == EventType.BIRTHDAY;
        boolean recurring = selectedType == EventType.RECURRING;

        recurrenceEditor.setVisibility(recurring ? View.VISIBLE : View.GONE);
        recurrenceEditor.setBirthdayMode(birthday);

        checkAllDay.setVisibility(birthday ? View.GONE : View.VISIBLE);
        checkGreenCategory.setVisibility(birthday ? View.GONE : View.VISIBLE);

        txtTimezoneLabel.setVisibility(birthday ? View.GONE : View.VISIBLE);
        spinnerTimezone.setVisibility(birthday ? View.GONE : View.VISIBLE);

        if (birthday) {
            checkAllDay.setChecked(true);
        }

        updateDateSectionVisibility();
        updateDateButtons();
    }

    private void updateDateSectionVisibility() {
        EventType selectedType = EventType.valueOf((String) spinnerType.getSelectedItem());
        boolean birthday = selectedType == EventType.BIRTHDAY;

        if (birthday) {
            txtStartSection.setVisibility(View.VISIBLE);
            btnStartDate.setVisibility(View.VISIBLE);
            btnStartTime.setVisibility(View.GONE);
            txtEndSection.setVisibility(View.GONE);
            btnEndDate.setVisibility(View.GONE);
            btnEndTime.setVisibility(View.GONE);
            return;
        }

        boolean allDay = checkAllDay.isChecked();
        txtStartSection.setVisibility(View.VISIBLE);
        btnStartDate.setVisibility(View.VISIBLE);
        btnStartTime.setVisibility(allDay ? View.GONE : View.VISIBLE);

        txtEndSection.setVisibility(allDay ? View.GONE : View.VISIBLE);
        btnEndDate.setVisibility(allDay ? View.GONE : View.VISIBLE);
        btnEndTime.setVisibility(allDay ? View.GONE : View.VISIBLE);
    }

    private void pickDate(final Calendar target, final Runnable afterPick) {
        DatePickerDialog datePicker = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                target.set(Calendar.YEAR, year);
                target.set(Calendar.MONTH, month);
                target.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                if (afterPick != null) {
                    afterPick.run();
                }
            }
        }, target.get(Calendar.YEAR), target.get(Calendar.MONTH), target.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void pickTime(final Calendar target, final Runnable afterPick) {
        TimePickerDialog timePicker = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(android.widget.TimePicker view, int hourOfDay, int minute) {
                        target.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        target.set(Calendar.MINUTE, minute);
                        target.set(Calendar.SECOND, 0);
                        target.set(Calendar.MILLISECOND, 0);
                        if (afterPick != null) {
                            afterPick.run();
                        }
                    }
                }, target.get(Calendar.HOUR_OF_DAY), target.get(Calendar.MINUTE), true);
        timePicker.show();
    }

    private void updateDateButtons() {
        btnStartDate.setText(getString(R.string.start_date) + ": " + dateFormat.format(new Date(startCal.getTimeInMillis())));
        btnStartTime.setText(getString(R.string.start_time) + ": " + timeFormat.format(new Date(startCal.getTimeInMillis())));
        btnEndDate.setText(getString(R.string.end_date) + ": " + dateFormat.format(new Date(endCal.getTimeInMillis())));
        btnEndTime.setText(getString(R.string.end_time) + ": " + timeFormat.format(new Date(endCal.getTimeInMillis())));
    }

    private void save() {
        String title = editTitle.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show();
            return;
        }

        EventType selectedType = EventType.valueOf((String) spinnerType.getSelectedItem());
        boolean birthday = selectedType == EventType.BIRTHDAY;
        boolean allDay = birthday || checkAllDay.isChecked();

        Event event = loadedEvent == null ? new Event() : loadedEvent.copy();
        event.title = title;
        event.notes = editNotes.getText().toString();
        event.type = selectedType;
        event.allDay = allDay;
        event.timezoneId = birthday
                ? TimeZone.getDefault().getID()
                : (String) spinnerTimezone.getSelectedItem();

        if (event.timezoneId == null) {
            event.timezoneId = TimeZone.getDefault().getID();
        }

        if (birthday) {
            normalizeBirthdayStart();
            event.startUtcMillis = startCal.getTimeInMillis();
            event.endUtcMillis = null;
            event.markerCategory = EventMarkerCategory.DEFAULT;

            RecurrenceRule rule = new RecurrenceRule();
            rule.frequency = RecurrenceRule.Frequency.YEARLY;
            rule.interval = 1;
            rule.byMonth = startCal.get(Calendar.MONTH);
            rule.byMonthDay = startCal.get(Calendar.DAY_OF_MONTH);
            rule.endCondition = RecurrenceRule.EndCondition.NONE;
            event.recurrenceRule = rule;
            event.recurrenceUntilUtcMillis = null;
            event.recurrenceCount = null;
        } else {
            event.markerCategory = checkGreenCategory.isChecked()
                    ? EventMarkerCategory.GREEN
                    : EventMarkerCategory.DEFAULT;

            if (allDay) {
                startCal.set(Calendar.HOUR_OF_DAY, 0);
                startCal.set(Calendar.MINUTE, 0);
                startCal.set(Calendar.SECOND, 0);
                startCal.set(Calendar.MILLISECOND, 0);
                event.startUtcMillis = startCal.getTimeInMillis();
                event.endUtcMillis = null;
            } else {
                event.startUtcMillis = startCal.getTimeInMillis();
                event.endUtcMillis = endCal.getTimeInMillis();
                if (event.endUtcMillis < event.startUtcMillis) {
                    event.endUtcMillis = event.startUtcMillis + (60L * 60L * 1000L);
                }
            }

            if (selectedType == EventType.SINGLE) {
                event.recurrenceRule = null;
                event.recurrenceCount = null;
                event.recurrenceUntilUtcMillis = null;
            } else {
                RecurrenceRule rule = recurrenceEditor.getRule();
                event.recurrenceRule = rule;
                event.recurrenceUntilUtcMillis = rule.untilUtcMillis;
                event.recurrenceCount = rule.count;
            }
        }

        long now = System.currentTimeMillis();
        if (event.id <= 0) {
            event.createdUtcMillis = now;
        }
        event.updatedUtcMillis = now;

        if (event.id <= 0) {
            long id = app.getAddEventUseCase().execute(event);
            event.id = id;
        } else {
            app.getUpdateEventUseCase().execute(event);
        }

        setResult(RESULT_OK);
        finish();
    }

    private void normalizeBirthdayStart() {
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);
    }

    private void delete() {
        if (loadedEvent == null || loadedEvent.id <= 0) {
            finish();
            return;
        }
        app.getDeleteEventUseCase().execute(loadedEvent.id);
        setResult(RESULT_OK);
        finish();
    }

    private void focusTitleInput() {
        editTitle.requestFocus();
        editTitle.setSelection(editTitle.getText().length());
    }
}

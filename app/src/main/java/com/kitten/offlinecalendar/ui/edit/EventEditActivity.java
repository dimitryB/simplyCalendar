package com.kitten.offlinecalendar.ui.edit;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.kitten.offlinecalendar.OfflineCalendarApp;
import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.domain.model.Event;
import com.kitten.offlinecalendar.domain.model.EventType;
import com.kitten.offlinecalendar.domain.model.RecurrenceRule;
import com.kitten.offlinecalendar.ui.BaseActivity;
import com.kitten.offlinecalendar.util.datetime.TimeUtil;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.util.Calendar;
import java.util.TimeZone;

public class EventEditActivity extends BaseActivity {
    public static final String EXTRA_EVENT_ID = "extra_event_id";

    private EditText editTitle;
    private EditText editNotes;
    private Spinner spinnerType;
    private CheckBox checkAllDay;
    private Button btnPickStart;
    private Button btnPickEnd;
    private RecurrenceEditorView recurrenceEditor;
    private Button btnSave;
    private Button btnDelete;

    private OfflineCalendarApp app;
    private Event loadedEvent;
    private Calendar startCal;
    private Calendar endCal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_edit);
        app = (OfflineCalendarApp) getApplicationContext();

        editTitle = findViewById(R.id.editTitle);
        editNotes = findViewById(R.id.editNotes);
        spinnerType = findViewById(R.id.spinnerType);
        checkAllDay = findViewById(R.id.checkAllDay);
        btnPickStart = findViewById(R.id.btnPickStart);
        btnPickEnd = findViewById(R.id.btnPickEnd);
        recurrenceEditor = findViewById(R.id.recurrenceEditor);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                new String[]{EventType.SINGLE.name(), EventType.RECURRING.name(), EventType.BIRTHDAY.name()});
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        startCal = Calendar.getInstance();
        endCal = Calendar.getInstance();
        endCal.add(Calendar.HOUR_OF_DAY, 1);

        spinnerType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateTypeUi();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        btnPickStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDateTime(startCal, true);
            }
        });

        btnPickEnd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDateTime(endCal, false);
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                delete();
            }
        });

        long eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, -1L);
        if (eventId > 0) {
            loadedEvent = app.getEventRepository().getEvent(eventId);
            bindLoadedEvent();
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            btnDelete.setVisibility(View.GONE);
            spinnerType.setSelection(0);
            updateTypeUi();
            updateDateButtons();
        }

        TypefaceUtil.applyToViewTree(this, getWindow().getDecorView());
    }

    private void bindLoadedEvent() {
        if (loadedEvent == null) {
            return;
        }
        editTitle.setText(loadedEvent.title);
        editNotes.setText(loadedEvent.notes);
        spinnerType.setSelection(loadedEvent.type.ordinal());
        checkAllDay.setChecked(loadedEvent.allDay);
        startCal.setTimeInMillis(loadedEvent.startUtcMillis);

        if (loadedEvent.endUtcMillis != null) {
            endCal.setTimeInMillis(loadedEvent.endUtcMillis);
        } else {
            endCal.setTimeInMillis(loadedEvent.startUtcMillis + (60L * 60L * 1000L));
        }

        if (loadedEvent.recurrenceRule != null) {
            recurrenceEditor.setRule(loadedEvent.recurrenceRule);
        }
        updateTypeUi();
        updateDateButtons();
    }

    private void updateTypeUi() {
        EventType selectedType = EventType.valueOf((String) spinnerType.getSelectedItem());
        boolean recurring = selectedType == EventType.RECURRING || selectedType == EventType.BIRTHDAY;
        recurrenceEditor.setVisibility(recurring ? View.VISIBLE : View.GONE);

        boolean birthday = selectedType == EventType.BIRTHDAY;
        recurrenceEditor.setBirthdayMode(birthday);
        checkAllDay.setEnabled(!birthday);
        if (birthday) {
            checkAllDay.setChecked(true);
        }
        updateDateButtons();
    }

    private void pickDateTime(final Calendar target, final boolean start) {
        DatePickerDialog datePicker = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                target.set(Calendar.YEAR, year);
                target.set(Calendar.MONTH, month);
                target.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                if (checkAllDay.isChecked()) {
                    if (start) {
                        target.set(Calendar.HOUR_OF_DAY, 0);
                        target.set(Calendar.MINUTE, 0);
                    } else {
                        target.set(Calendar.HOUR_OF_DAY, 23);
                        target.set(Calendar.MINUTE, 59);
                    }
                    target.set(Calendar.SECOND, 0);
                    target.set(Calendar.MILLISECOND, 0);
                    updateDateButtons();
                } else {
                    TimePickerDialog timePicker = new TimePickerDialog(EventEditActivity.this,
                            new TimePickerDialog.OnTimeSetListener() {
                                @Override
                                public void onTimeSet(android.widget.TimePicker timeView, int hourOfDay, int minute) {
                                    target.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                    target.set(Calendar.MINUTE, minute);
                                    target.set(Calendar.SECOND, 0);
                                    target.set(Calendar.MILLISECOND, 0);
                                    updateDateButtons();
                                }
                            }, target.get(Calendar.HOUR_OF_DAY), target.get(Calendar.MINUTE), true);
                    timePicker.show();
                }
            }
        }, target.get(Calendar.YEAR), target.get(Calendar.MONTH), target.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void updateDateButtons() {
        btnPickStart.setText("Start: " + TimeUtil.formatCsvDateTime(startCal.getTimeInMillis(), null, checkAllDay.isChecked()));
        btnPickEnd.setVisibility(checkAllDay.isChecked() ? View.GONE : View.VISIBLE);
        btnPickEnd.setText("End: " + TimeUtil.formatCsvDateTime(endCal.getTimeInMillis(), null, false));
    }

    private void save() {
        String title = editTitle.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show();
            return;
        }

        EventType selectedType = EventType.valueOf((String) spinnerType.getSelectedItem());
        boolean allDay = checkAllDay.isChecked();

        Event event = loadedEvent == null ? new Event() : loadedEvent.copy();
        event.title = title;
        event.notes = editNotes.getText().toString();
        event.type = selectedType;
        event.allDay = allDay;
        event.startUtcMillis = startCal.getTimeInMillis();
        event.endUtcMillis = allDay ? null : endCal.getTimeInMillis();
        event.timezoneId = TimeZone.getDefault().getID();

        if (!allDay && event.endUtcMillis != null && event.endUtcMillis < event.startUtcMillis) {
            event.endUtcMillis = event.startUtcMillis + (60L * 60L * 1000L);
        }

        if (selectedType == EventType.SINGLE) {
            event.recurrenceRule = null;
            event.recurrenceCount = null;
            event.recurrenceUntilUtcMillis = null;
        } else if (selectedType == EventType.BIRTHDAY) {
            RecurrenceRule rule = new RecurrenceRule();
            rule.frequency = RecurrenceRule.Frequency.YEARLY;
            rule.interval = 1;
            rule.byMonth = startCal.get(Calendar.MONTH);
            rule.byMonthDay = startCal.get(Calendar.DAY_OF_MONTH);
            rule.endCondition = RecurrenceRule.EndCondition.NONE;
            event.recurrenceRule = rule;
            event.recurrenceCount = null;
            event.recurrenceUntilUtcMillis = null;
            event.allDay = true;
            event.endUtcMillis = null;
        } else {
            RecurrenceRule rule = recurrenceEditor.getRule();
            event.recurrenceRule = rule;
            event.recurrenceUntilUtcMillis = rule.untilUtcMillis;
            event.recurrenceCount = rule.count;
        }

        long now = TimeUtil.nowUtcMillis();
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

    private void delete() {
        if (loadedEvent == null || loadedEvent.id <= 0) {
            finish();
            return;
        }
        app.getDeleteEventUseCase().execute(loadedEvent.id);
        setResult(RESULT_OK);
        finish();
    }
}

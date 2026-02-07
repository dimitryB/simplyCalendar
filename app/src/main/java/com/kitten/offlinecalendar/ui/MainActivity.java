package com.kitten.offlinecalendar.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.kitten.offlinecalendar.OfflineCalendarApp;
import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.ui.day.DayFragment;
import com.kitten.offlinecalendar.ui.edit.EventEditActivity;
import com.kitten.offlinecalendar.ui.export.ExportDialogFragment;
import com.kitten.offlinecalendar.ui.month.MonthFragment;
import com.kitten.offlinecalendar.ui.week.WeekFragment;
import com.kitten.offlinecalendar.util.font.CustomTypefaceSpan;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.io.File;
import java.util.Calendar;

public class MainActivity extends BaseActivity implements MonthFragment.Listener,
        DayFragment.Listener, ExportDialogFragment.Listener {

    private enum Mode {
        MONTH,
        WEEK,
        DAY
    }

    private static final int REQUEST_EDIT_EVENT = 1001;

    private Mode mode = Mode.MONTH;
    private long anchorUtcMillis;
    private OfflineCalendarApp app;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        app = (OfflineCalendarApp) getApplicationContext();

        anchorUtcMillis = System.currentTimeMillis();

        setupToolbar();
        setupControls();

        switchMode(Mode.MONTH);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        SpannableString title = new SpannableString(getString(R.string.app_name));
        title.setSpan(new CustomTypefaceSpan(TypefaceUtil.getTypeface(this)),
                0, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }

    private void setupControls() {
        RadioGroup selector = findViewById(R.id.viewSelector);
        selector.check(R.id.rbMonth);
        selector.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rbMonth) {
                    switchMode(Mode.MONTH);
                } else if (checkedId == R.id.rbWeek) {
                    switchMode(Mode.WEEK);
                } else {
                    switchMode(Mode.DAY);
                }
            }
        });

        Button btnToday = findViewById(R.id.btnToday);
        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnNext = findViewById(R.id.btnNext);
        Button btnAdd = findViewById(R.id.btnAddEvent);
        Button btnExport = findViewById(R.id.btnExport);

        btnToday.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                anchorUtcMillis = System.currentTimeMillis();
                replaceCurrentFragment();
            }
        });

        btnPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shiftAnchor(-1);
                replaceCurrentFragment();
            }
        });

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shiftAnchor(1);
                replaceCurrentFragment();
            }
        });

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, EventEditActivity.class);
                startActivityForResult(intent, REQUEST_EDIT_EVENT);
            }
        });

        btnExport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new ExportDialogFragment().show(getSupportFragmentManager(), "export");
            }
        });
    }

    private void switchMode(Mode newMode) {
        mode = newMode;
        replaceCurrentFragment();
    }

    private void replaceCurrentFragment() {
        Fragment fragment;
        if (mode == Mode.MONTH) {
            fragment = MonthFragment.newInstance(anchorUtcMillis);
        } else if (mode == Mode.WEEK) {
            fragment = WeekFragment.newInstance(anchorUtcMillis);
        } else {
            fragment = DayFragment.newInstance(anchorUtcMillis);
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment, mode.name())
                .commitAllowingStateLoss();
    }

    private void shiftAnchor(int direction) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(anchorUtcMillis);
        if (mode == Mode.MONTH) {
            cal.add(Calendar.MONTH, direction);
        } else if (mode == Mode.WEEK) {
            cal.add(Calendar.WEEK_OF_YEAR, direction);
        } else {
            cal.add(Calendar.DAY_OF_MONTH, direction);
        }
        anchorUtcMillis = cal.getTimeInMillis();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCurrentFragment();
    }

    private void refreshCurrentFragment() {
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(mode.name());
        if (fragment instanceof MonthFragment) {
            ((MonthFragment) fragment).refresh();
        } else if (fragment instanceof WeekFragment) {
            ((WeekFragment) fragment).refresh();
        } else if (fragment instanceof DayFragment) {
            ((DayFragment) fragment).refresh();
        }
    }

    @Override
    public void onEditEventRequested(long eventId) {
        Intent intent = new Intent(this, EventEditActivity.class);
        intent.putExtra(EventEditActivity.EXTRA_EVENT_ID, eventId);
        startActivityForResult(intent, REQUEST_EDIT_EVENT);
    }

    @Override
    public void onExportHorizonSelected(int days) {
        try {
            File csv = app.getExportFutureEventsCsvUseCase().execute(this, days);
            Uri uri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", csv);

            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/csv");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.putExtra(Intent.EXTRA_SUBJECT, "Calendar Export");
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, getString(R.string.export_csv)));
        } catch (Exception e) {
            Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT_EVENT) {
            refreshCurrentFragment();
        }
    }
}

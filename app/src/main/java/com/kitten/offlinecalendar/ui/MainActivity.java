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

package com.kitten.offlinecalendar.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.kitten.offlinecalendar.OfflineCalendarApp;
import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.ui.category.CategoryManagementActivity;
import com.kitten.offlinecalendar.ui.day.DayTimelineActivity;
import com.kitten.offlinecalendar.ui.edit.EventEditActivity;
import com.kitten.offlinecalendar.ui.export.ExportDialogFragment;
import com.kitten.offlinecalendar.ui.month.MonthFragment;
import com.kitten.offlinecalendar.ui.week.WeekFragment;
import com.kitten.offlinecalendar.util.font.CustomTypefaceSpan;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

import java.io.File;
import java.util.Calendar;

public class MainActivity extends BaseActivity implements MonthFragment.Listener,
        WeekFragment.Listener, ExportDialogFragment.Listener {

    private enum Mode {
        MONTH,
        WEEK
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
                } else {
                    switchMode(Mode.WEEK);
                }
            }
        });

        Button btnToday = findViewById(R.id.btnToday);
        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnNext = findViewById(R.id.btnNext);
        Button btnAdd = findViewById(R.id.btnAddEvent);

        btnToday.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDayTimeline(System.currentTimeMillis());
            }
        });

        btnPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mode == Mode.MONTH) {
                    Fragment fragment = getSupportFragmentManager().findFragmentByTag(mode.name());
                    if (fragment instanceof MonthFragment) {
                        ((MonthFragment) fragment).moveByMonths(-1);
                    }
                } else {
                    shiftAnchor(-1);
                    replaceCurrentFragment();
                }
            }
        });

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mode == Mode.MONTH) {
                    Fragment fragment = getSupportFragmentManager().findFragmentByTag(mode.name());
                    if (fragment instanceof MonthFragment) {
                        ((MonthFragment) fragment).moveByMonths(1);
                    }
                } else {
                    shiftAnchor(1);
                    replaceCurrentFragment();
                }
            }
        });

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, EventEditActivity.class);
                startActivityForResult(intent, REQUEST_EDIT_EVENT);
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
        } else {
            fragment = WeekFragment.newInstance(anchorUtcMillis);
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment, mode.name())
                .commitAllowingStateLoss();
    }

    private void shiftAnchor(int direction) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(anchorUtcMillis);
        cal.add(Calendar.WEEK_OF_YEAR, direction);
        anchorUtcMillis = cal.getTimeInMillis();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCurrentFragment();
    }

    private void refreshCurrentFragment() {
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(mode.name());
        if (fragment instanceof WeekFragment) {
            ((WeekFragment) fragment).refresh();
        }
    }

    @Override
    public void onOpenDayRequested(long dayStartUtcMillis) {
        openDayTimeline(dayStartUtcMillis);
    }

    private void openDayTimeline(long dayStartUtcMillis) {
        Intent intent = new Intent(this, DayTimelineActivity.class);
        intent.putExtra(DayTimelineActivity.EXTRA_SELECTED_DAY_UTC, dayStartUtcMillis);
        startActivity(intent);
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
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_export) {
            new ExportDialogFragment().show(getSupportFragmentManager(), "export");
            return true;
        }
        if (itemId == R.id.action_cleanup) {
            confirmCleanup();
            return true;
        }
        if (itemId == R.id.action_categories) {
            startActivity(new Intent(this, CategoryManagementActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmCleanup() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirm_cleanup)
                .setPositiveButton(R.string.menu_cleanup, (dialog, which) -> {
                    int deleted = app.getCleanupPastEventsUseCase().execute();
                    Toast.makeText(
                            MainActivity.this,
                            getString(R.string.cleanup_done, deleted),
                            Toast.LENGTH_SHORT
                    ).show();
                    replaceCurrentFragment();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT_EVENT) {
            replaceCurrentFragment();
        }
    }
}

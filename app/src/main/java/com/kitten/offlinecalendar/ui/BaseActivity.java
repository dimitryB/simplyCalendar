package com.kitten.offlinecalendar.ui;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.LayoutRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.kitten.offlinecalendar.util.font.TypefaceUtil;

public abstract class BaseActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(@LayoutRes int layoutResID) {
        super.setContentView(layoutResID);
        applyGlobalFont();
    }

    @Override
    public void setContentView(View view) {
        super.setContentView(view);
        applyGlobalFont();
    }

    protected void applyGlobalFont() {
        View root = getWindow().getDecorView();
        TypefaceUtil.applyToViewTree(this, root);
    }
}

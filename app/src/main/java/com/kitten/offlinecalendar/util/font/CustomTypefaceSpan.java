package com.kitten.offlinecalendar.util.font;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.style.MetricAffectingSpan;

public class CustomTypefaceSpan extends MetricAffectingSpan {
    private final Typeface typeface;

    public CustomTypefaceSpan(Typeface typeface) {
        this.typeface = typeface;
    }

    @Override
    public void updateDrawState(TextPaint tp) {
        apply(tp);
    }

    @Override
    public void updateMeasureState(TextPaint p) {
        apply(p);
    }

    private void apply(Paint paint) {
        paint.setTypeface(typeface);
        paint.setFlags(paint.getFlags() | Paint.SUBPIXEL_TEXT_FLAG);
    }
}

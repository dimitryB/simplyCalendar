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

package com.kitten.offlinecalendar.util.font;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public final class TypefaceUtil {
    public static final String FONT_ASSET_PATH = "fonts/OpenDyslexic-Regular.ttf";
    private static Typeface cached;

    private TypefaceUtil() {
    }

    public static Typeface getTypeface(Context context) {
        if (cached != null) {
            return cached;
        }
        try {
            cached = Typeface.createFromAsset(context.getAssets(), FONT_ASSET_PATH);
        } catch (Throwable ignored) {
            cached = Typeface.SANS_SERIF;
        }
        return cached;
    }

    public static void applyToViewTree(Context context, View root) {
        if (root == null) {
            return;
        }
        Typeface typeface = getTypeface(context);
        if (root instanceof TextView) {
            ((TextView) root).setTypeface(typeface);
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyToViewTree(context, group.getChildAt(i));
            }
        }
    }
}

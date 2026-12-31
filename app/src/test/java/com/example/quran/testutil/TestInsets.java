package com.example.quran.testutil;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Imitates the navigation bar or keyboard covering the bottom of the screen. */
public final class TestInsets {

    private TestInsets() {
    }

    public static void dispatchBottom(View view, int bottom) {
        ViewCompat.dispatchApplyWindowInsets(view, new WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(0, 0, 0, bottom))
                .build());
    }
}

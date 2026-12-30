package com.example.quran.utils;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Keeps controls at the bottom of the screen reachable. From Android 15 the app draws behind the
 * navigation bar and the keyboard, so views have to leave room for them.
 */
public final class WindowInsetsHelper {

    private WindowInsetsHelper() {
    }

    /** Adds the height of the navigation bar or keyboard, whichever is taller, to the padding. */
    public static void padBottomForSystemBarsAndKeyboard(View view) {
        int initialBottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(),
                    initialBottom + insets.bottom);
            return windowInsets;
        });
    }
}

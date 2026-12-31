package com.example.quran.ui.imageeditor;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import com.example.quran.R;
import com.example.quran.testutil.TestInsets;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class ImageEditorActivityTest {

    @Test
    public void bottomBar_staysAboveNavigationBar() {
        // Robolectric cannot decode the image, so the activity finishes itself; its views are
        // already set up by then, which is all this test needs.
        Context context = RuntimeEnvironment.getApplication();
        Intent intent = new Intent(context, ImageEditorActivity.class)
                .putExtra(ImageEditorActivity.EXTRA_IMAGE_URI, "file:///background.png")
                .putExtra(ImageEditorActivity.EXTRA_ARABIC_TEXT, "text")
                .putExtra(ImageEditorActivity.EXTRA_SURAH_NAME, "Al-Fatihah")
                .putExtra(ImageEditorActivity.EXTRA_AYAH_NUMBER, 1);
        ImageEditorActivity activity =
                Robolectric.buildActivity(ImageEditorActivity.class, intent).create().get();
        View bar = activity.findViewById(R.id.bottomBar);
        int initial = bar.getPaddingBottom();

        TestInsets.dispatchBottom(bar, 135);
        assertEquals(initial + 135, bar.getPaddingBottom());

        // A second pass replaces the inset instead of adding to it
        TestInsets.dispatchBottom(bar, 40);
        assertEquals(initial + 40, bar.getPaddingBottom());
    }
}

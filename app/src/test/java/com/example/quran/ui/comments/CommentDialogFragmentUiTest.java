package com.example.quran.ui.comments;

import static org.junit.Assert.assertEquals;

import android.view.View;
import android.view.WindowManager;

import com.example.quran.testutil.TestInsets;
import com.example.quran.testutil.UiTestBase;

import org.junit.Test;

public class CommentDialogFragmentUiTest extends UiTestBase {

    @Test
    public void saveButton_staysAboveKeyboard() {
        launch();
        CommentDialogFragment dialog =
                CommentDialogFragment.newInstance(1, 1, "Al-Fatihah", null, null, null);
        dialog.show(activity().getSupportFragmentManager(), "comment");
        idle();

        View root = dialog.requireView();
        TestInsets.dispatchBottom(root, 900);
        assertEquals(900, root.getPaddingBottom());

        TestInsets.dispatchBottom(root, 0);
        assertEquals(0, root.getPaddingBottom());

        int adjust = dialog.requireDialog().getWindow().getAttributes().softInputMode
                & WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST;
        assertEquals(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE, adjust);
    }
}

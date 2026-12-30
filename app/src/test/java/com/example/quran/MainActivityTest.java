package com.example.quran;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.View;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.quran.testutil.UiTestBase;
import com.example.quran.ui.home.HomeFragment;
import com.example.quran.ui.settings.SettingsDialogFragment;
import com.example.quran.utils.SettingsManager;

import org.junit.Test;

public class MainActivityTest extends UiTestBase {

    @Test
    public void launch_showsHomeScreen() {
        launch();

        assertEquals(R.id.homeFragment, nav().getCurrentDestination().getId());
        assertTrue(currentFragment() instanceof HomeFragment);
        assertNull(settingsDialog());
    }

    @Test
    public void launch_appliesLightThemeByDefault() {
        launch();

        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, AppCompatDelegate.getDefaultNightMode());
    }

    @Test
    public void launch_appliesSavedDarkTheme() {
        settings.setTheme(SettingsManager.THEME_DARK);

        launch();

        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, AppCompatDelegate.getDefaultNightMode());
    }

    @Test
    public void settingsButton_opensDialogAndHidesItself() {
        launch();

        click(settingsButton());

        assertTrue(settingsDialog().getDialog().isShowing());
        assertEquals(View.GONE, settingsButton().getVisibility());
    }

    @Test
    public void settingsButton_doesNotOpenSecondDialog() {
        launch();

        click(settingsButton());
        click(settingsButton());

        assertEquals(1, settingsDialogCount());
    }

    @Test
    public void closingSettings_showsButtonAgain() {
        launch();
        click(settingsButton());

        settingsDialog().dismiss();
        idle();

        assertNull(settingsDialog());
        assertEquals(View.VISIBLE, settingsButton().getVisibility());
    }

    @Test
    public void changingSetting_recreatesActivityAndReopensSettings() {
        launch();
        MainActivity original = activity();
        click(settingsButton());

        click(settingsDialog().requireView().findViewById(R.id.btnLanguageEnglish));

        assertFalse(settings.isArabicLanguage());
        assertNotSame(original, activity());
        assertNotNull(settingsDialog());
        assertTrue(settingsDialog().getDialog().isShowing());
        assertEquals(1, settingsDialogCount());
        assertEquals(View.GONE, settingsButton().getVisibility());
        assertFalse(activity().getIntent().hasExtra("REOPEN_SETTINGS"));
    }

    @Test
    public void reopenedSettings_stillRespondToChangesAndRestoreButton() {
        launch();
        click(settingsButton());
        click(settingsDialog().requireView().findViewById(R.id.btnLanguageEnglish));
        MainActivity afterFirstChange = activity();

        click(settingsDialog().requireView().findViewById(R.id.btnFontLarge));

        assertEquals(SettingsManager.FONT_SIZE_LARGE, settings.getFontSize());
        assertNotSame(afterFirstChange, activity());

        settingsDialog().dismiss();
        idle();
        assertEquals(View.VISIBLE, settingsButton().getVisibility());
    }

    private int settingsDialogCount() {
        int dialogs = 0;
        for (Fragment fragment : activity().getSupportFragmentManager().getFragments()) {
            if (fragment instanceof SettingsDialogFragment) dialogs++;
        }
        return dialogs;
    }

    private View settingsButton() {
        return activity().findViewById(R.id.btnSettings);
    }

    private SettingsDialogFragment settingsDialog() {
        return (SettingsDialogFragment) activity().getSupportFragmentManager()
                .findFragmentByTag("SettingsDialog");
    }
}

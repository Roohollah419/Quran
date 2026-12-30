package com.example.quran.ui.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.fragment.app.FragmentActivity;

import com.example.quran.R;
import com.example.quran.utils.SettingsManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

/** Clicks the real dialog, hosted by an empty activity. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SettingsDialogFragmentUiTest {

    private static final int[] FONT_BUTTONS = {
            R.id.btnFontSmall, R.id.btnFontMedium, R.id.btnFontLarge, R.id.btnFontXLarge};

    private SettingsManager settings;
    private ActivityController<FragmentActivity> controller;
    private SettingsDialogFragment dialog;
    private int changes;
    private int dismissals;

    @Before
    public void setup() {
        Context context = RuntimeEnvironment.getApplication();
        settings = new SettingsManager(context);
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    @Test
    public void opensWithDefaultsSelected() {
        open();

        assertSelected(R.id.btnThemeLight, R.id.btnThemeDark);
        assertSelected(R.id.btnLanguageArabic, R.id.btnLanguageEnglish);
        assertFontSelected(SettingsManager.FONT_SIZE_MEDIUM);
        assertSelected(R.id.btnTajweedOff, R.id.btnTajweedOn);
        assertEquals("opening must not count as a change", 0, changes);
    }

    @Test
    public void opensWithSavedSettingsSelected() {
        settings.setTheme(SettingsManager.THEME_DARK);
        settings.setLanguage(SettingsManager.LANGUAGE_ENGLISH);
        settings.setFontSize(SettingsManager.FONT_SIZE_EXTRA_LARGE);

        open();

        assertSelected(R.id.btnThemeDark, R.id.btnThemeLight);
        assertSelected(R.id.btnLanguageEnglish, R.id.btnLanguageArabic);
        assertFontSelected(SettingsManager.FONT_SIZE_EXTRA_LARGE);
    }

    @Test
    public void themeButtons_saveSelectAndNotify() {
        open();

        click(R.id.btnThemeDark);
        assertTrue(settings.isDarkTheme());
        assertSelected(R.id.btnThemeDark, R.id.btnThemeLight);
        assertEquals(1, changes);

        click(R.id.btnThemeLight);
        assertFalse(settings.isDarkTheme());
        assertSelected(R.id.btnThemeLight, R.id.btnThemeDark);
        assertEquals(2, changes);
    }

    @Test
    public void languageButtons_saveSelectAndNotify() {
        open();

        click(R.id.btnLanguageEnglish);
        assertFalse(settings.isArabicLanguage());
        assertSelected(R.id.btnLanguageEnglish, R.id.btnLanguageArabic);
        assertEquals(1, changes);

        click(R.id.btnLanguageArabic);
        assertTrue(settings.isArabicLanguage());
        assertSelected(R.id.btnLanguageArabic, R.id.btnLanguageEnglish);
        assertEquals(2, changes);
    }

    @Test
    public void fontButtons_saveSelectAndNotify() {
        open();

        for (int size = 0; size < FONT_BUTTONS.length; size++) {
            click(FONT_BUTTONS[size]);
            assertEquals(size, settings.getFontSize());
            assertFontSelected(size);
            assertEquals(size + 1, changes);
        }
    }

    @Test
    public void tajweedButtons_saveSelectAndNotify() {
        open();

        click(R.id.btnTajweedOn);
        assertTrue(settings.isTajweedEnabled());
        assertSelected(R.id.btnTajweedOn, R.id.btnTajweedOff);
        assertEquals(1, changes);

        click(R.id.btnTajweedOff);
        assertFalse(settings.isTajweedEnabled());
        assertSelected(R.id.btnTajweedOff, R.id.btnTajweedOn);
        assertEquals(2, changes);
    }

    @Test
    public void showsInstalledVersion() throws Exception {
        open();

        Context context = RuntimeEnvironment.getApplication();
        String version = context.getPackageManager()
                .getPackageInfo(context.getPackageName(), 0).versionName;
        assertEquals("Version " + version,
                ((TextView) view(R.id.tvVersion)).getText().toString());
    }

    @Test
    public void githubLink_opensRepositoryInBrowser() {
        open();

        click(R.id.layoutGithub);

        Intent intent = shadowOf(controller.get()).getNextStartedActivity();
        assertEquals(Intent.ACTION_VIEW, intent.getAction());
        assertEquals("https://github.com/Roohollah419/Quran", intent.getDataString());
    }

    @Test
    public void dismiss_notifiesOnce() {
        open();

        dialog.dismiss();
        idle();

        assertEquals(1, dismissals);
        assertEquals(0, changes);
    }

    /** Android recreates the fragment without its listeners after process death. */
    @Test
    public void withoutListeners_settingsStillSaveAndDialogCloses() {
        show(new SettingsDialogFragment());

        click(R.id.btnThemeDark);
        click(R.id.btnLanguageEnglish);
        click(R.id.btnFontLarge);
        dialog.dismiss();
        idle();

        assertTrue(settings.isDarkTheme());
        assertFalse(settings.isArabicLanguage());
        assertEquals(SettingsManager.FONT_SIZE_LARGE, settings.getFontSize());
    }

    private void open() {
        show(SettingsDialogFragment.newInstance(() -> changes++, () -> dismissals++));
    }

    private void show(SettingsDialogFragment fragment) {
        dialog = fragment;
        controller = Robolectric.buildActivity(FragmentActivity.class).setup();
        dialog.show(controller.get().getSupportFragmentManager(), "settings");
        idle();
    }

    private void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    private View view(int id) {
        return dialog.requireView().findViewById(id);
    }

    private void click(int id) {
        view(id).performClick();
        idle();
    }

    private void assertSelected(int selected, int notSelected) {
        assertTrue(view(selected).isSelected());
        assertFalse(view(notSelected).isSelected());
    }

    private void assertFontSelected(int size) {
        for (int i = 0; i < FONT_BUTTONS.length; i++) {
            assertEquals("font button " + i, i == size, view(FONT_BUTTONS[i]).isSelected());
        }
    }
}

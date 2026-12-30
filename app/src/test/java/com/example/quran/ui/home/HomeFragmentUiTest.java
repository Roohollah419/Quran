package com.example.quran.ui.home;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.widget.TextView;

import com.example.quran.R;
import com.example.quran.testutil.TestDatabase;
import com.example.quran.testutil.UiTestBase;
import com.example.quran.utils.Constants;
import com.example.quran.utils.SettingsManager;
import com.example.quran.utils.SurahFontHelper;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class HomeFragmentUiTest extends UiTestBase {

    @Test
    public void englishSetting_showsRandomAyahWithMatchingSurahAndNumber() {
        settings.setLanguage(SettingsManager.LANGUAGE_ENGLISH);
        Map<String, String> infoByAyah = new HashMap<>();
        infoByAyah.put(TestDatabase.FATIHAH_1, "Al-Fatihah ﴾1﴿");
        infoByAyah.put(TestDatabase.FATIHAH_2, "Al-Fatihah ﴾2﴿");
        infoByAyah.put(TestDatabase.BAQARAH_1, "Al-Baqarah ﴾1﴿");
        infoByAyah.put(TestDatabase.TAWBAH_1, "At-Tawbah ﴾1﴿");

        launch();

        assertInfoMatchesAyah(infoByAyah);
    }

    @Test
    public void arabicSetting_showsRandomAyahWithMatchingSurahAndNumber() {
        settings.setLanguage(SettingsManager.LANGUAGE_ARABIC);
        Map<String, String> infoByAyah = new HashMap<>();
        infoByAyah.put(TestDatabase.FATIHAH_1, arabicInfo(1, "١"));
        infoByAyah.put(TestDatabase.FATIHAH_2, arabicInfo(1, "٢"));
        infoByAyah.put(TestDatabase.BAQARAH_1, arabicInfo(2, "١"));
        infoByAyah.put(TestDatabase.TAWBAH_1, arabicInfo(9, "١"));

        launch();

        assertInfoMatchesAyah(infoByAyah);
    }

    @Test
    public void appliesFontSizeSetting() {
        settings.setFontSize(SettingsManager.FONT_SIZE_EXTRA_LARGE);

        launch();

        TextView ayah = view(R.id.tvRandomAyahArabic);
        assertEquals(sp(24 * 1.4f), ayah.getTextSize(), 0.01f);
    }

    @Test
    public void skip_opensSurahList() {
        launch();

        click(view(R.id.btnSkip));

        assertEquals(R.id.surahListFragment, nav().getCurrentDestination().getId());
    }

    @Test
    public void feelingLucky_opensExistingSurah() {
        launch();

        click(view(R.id.btnFeelingLucky));
        TestDatabase.awaitBackgroundWork();
        idle();

        assertEquals(R.id.surahDetailFragment, nav().getCurrentDestination().getId());
        int number = currentFragment().requireArguments().getInt(Constants.KEY_SURAH_NUMBER);
        assertTrue("got " + number, Arrays.asList(1, 2, 9).contains(number));
    }

    /** Calligraphy glyph and number, wrapped in right-to-left embedding marks. */
    private String arabicInfo(int surah, String number) {
        return "\u202B" + SurahFontHelper.getCharacter(surah) + " ﴿" + number + "﴾\u202C";
    }

    private void assertInfoMatchesAyah(Map<String, String> infoByAyah) {
        String ayah = text(R.id.tvRandomAyahArabic);
        assertTrue(ayah, infoByAyah.containsKey(ayah));
        assertEquals(infoByAyah.get(ayah), text(R.id.tvAyahInfo));
    }
}

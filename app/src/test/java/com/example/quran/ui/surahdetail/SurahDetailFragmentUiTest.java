package com.example.quran.ui.surahdetail;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.quran.R;
import com.example.quran.testutil.TestDatabase;
import com.example.quran.testutil.UiTestBase;
import com.example.quran.utils.Constants;
import com.example.quran.utils.SettingsManager;
import com.example.quran.utils.SurahFontHelper;

import org.junit.Test;

public class SurahDetailFragmentUiTest extends UiTestBase {

    @Test
    public void englishSetting_showsEnglishHeader() {
        settings.setLanguage(SettingsManager.LANGUAGE_ENGLISH);

        openSurah(2);

        assertEquals("Al-Baqarah", text(R.id.tvSurahName));
        assertEquals("2", text(R.id.tvSurahNumber));
        assertEquals("286", text(R.id.tvSurahInfo));
        assertEquals(View.LAYOUT_DIRECTION_LTR,
                view(R.id.layoutSurahHeader).getLayoutDirection());
    }

    @Test
    public void arabicSetting_showsArabicHeader() {
        settings.setLanguage(SettingsManager.LANGUAGE_ARABIC);

        openSurah(2);

        assertEquals(SurahFontHelper.getCharacter(2), text(R.id.tvSurahName));
        assertEquals("٢", text(R.id.tvSurahNumber));
        assertEquals("٢٨٦", text(R.id.tvSurahInfo));
        assertEquals(View.LAYOUT_DIRECTION_RTL,
                view(R.id.layoutSurahHeader).getLayoutDirection());
    }

    @Test
    public void header_hasSameColumnsAsSurahList() {
        openSurah(2);

        ViewGroup header = view(R.id.layoutSurahHeader);
        ViewGroup row = LayoutInflater.from(activity())
                .inflate(R.layout.item_surah, new FrameLayout(activity()), false)
                .findViewById(R.id.layoutSurahItem);

        int[] headerIds = {R.id.tvSurahNumber, R.id.tvSurahName, R.id.tvSurahInfo,
                R.id.ivRevelationType};
        int[] rowIds = {R.id.tvSurahNumber, R.id.tvSurahName, R.id.tvAyahCount,
                R.id.ivRevelationType};
        assertEquals(row.getChildCount(), header.getChildCount());
        for (int i = 0; i < headerIds.length; i++) {
            View column = header.findViewById(headerIds[i]);
            View rowColumn = row.findViewById(rowIds[i]);
            assertEquals("position of column " + i,
                    row.indexOfChild(rowColumn), header.indexOfChild(column));
            assertEquals("width of column " + i, weight(rowColumn), weight(column), 0f);
        }
    }

    @Test
    public void showsRevelationIconForBothTypes() {
        openSurah(1);
        assertNotNull(((ImageView) view(R.id.ivRevelationType)).getDrawable());

        navigate(R.id.surahDetailFragment, surahArgs(2));
        assertNotNull(((ImageView) view(R.id.ivRevelationType)).getDrawable());
    }

    @Test
    public void listsAyahsOfRequestedSurahInOrder() {
        openSurah(1);

        RecyclerView list = view(R.id.recyclerViewAyahs);
        layout(list);

        assertEquals(2, list.getChildCount());
        assertEquals(TestDatabase.FATIHAH_1 + " ﴿١﴾", ayahText(list, 0));
        assertEquals(TestDatabase.FATIHAH_2 + " ﴿٢﴾", ayahText(list, 1));
    }

    @Test
    public void appliesFontSizeSettingToHeader() {
        settings.setLanguage(SettingsManager.LANGUAGE_ENGLISH);
        settings.setFontSize(SettingsManager.FONT_SIZE_SMALL);

        openSurah(1);

        assertEquals(sp(18 * 0.8f), ((TextView) view(R.id.tvSurahName)).getTextSize(), 0.01f);
        assertEquals(sp(16 * 0.8f), ((TextView) view(R.id.tvSurahNumber)).getTextSize(), 0.01f);
        assertEquals(sp(16 * 0.8f), ((TextView) view(R.id.tvSurahInfo)).getTextSize(), 0.01f);
    }

    @Test
    public void arabicSetting_enlargesCalligraphyName() {
        settings.setLanguage(SettingsManager.LANGUAGE_ARABIC);
        settings.setFontSize(SettingsManager.FONT_SIZE_SMALL);

        openSurah(1);

        assertEquals(sp(18 * 0.8f * 1.5f),
                ((TextView) view(R.id.tvSurahName)).getTextSize(), 0.01f);
    }

    @Test
    public void missingSurahNumber_fallsBackToFirstSurah() {
        settings.setLanguage(SettingsManager.LANGUAGE_ENGLISH);
        launch();

        navigate(R.id.surahDetailFragment, new Bundle());

        assertEquals("Al-Fatihah", text(R.id.tvSurahName));
    }

    private void openSurah(int number) {
        launch();
        navigate(R.id.surahDetailFragment, surahArgs(number));
    }

    private float weight(View column) {
        return ((LinearLayout.LayoutParams) column.getLayoutParams()).weight;
    }

    private Bundle surahArgs(int number) {
        Bundle args = new Bundle();
        args.putInt(Constants.KEY_SURAH_NUMBER, number);
        return args;
    }

    private String ayahText(RecyclerView list, int row) {
        TextView ayah = list.getChildAt(row).findViewById(R.id.tvAyahArabic);
        return ayah.getText().toString();
    }
}

package com.example.quran.ui.surahlist;

import static org.junit.Assert.assertEquals;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.quran.R;
import com.example.quran.testutil.UiTestBase;
import com.example.quran.utils.Constants;
import com.example.quran.utils.SettingsManager;
import com.example.quran.utils.SurahFontHelper;

import org.junit.Test;

public class SurahListFragmentUiTest extends UiTestBase {

    @Test
    public void listsSurahsByNumber() {
        openList(SettingsManager.LANGUAGE_ENGLISH);

        assertRows("Al-Fatihah", "Al-Baqarah", "At-Tawbah");
        assertHeaders("Surah", "No. ▲", "Verses", "Type");
    }

    @Test
    public void arabicSetting_usesArabicHeaders() {
        openList(SettingsManager.LANGUAGE_ARABIC);

        assertRows(SurahFontHelper.getCharacter(1), SurahFontHelper.getCharacter(2),
                SurahFontHelper.getCharacter(9));
        assertHeaders(context.getString(R.string.header_surah_name_ar),
                context.getString(R.string.header_surah_number_ar) + " ▲",
                context.getString(R.string.header_ayah_count_ar),
                context.getString(R.string.header_revelation_type_ar));
    }

    @Test
    public void arabicSetting_laysHeaderOutRightToLeft() {
        openList(SettingsManager.LANGUAGE_ARABIC);

        assertEquals(View.LAYOUT_DIRECTION_RTL, view(R.id.headerSurahList).getLayoutDirection());
    }

    @Test
    public void englishSetting_laysHeaderOutLeftToRight() {
        openList(SettingsManager.LANGUAGE_ENGLISH);

        assertEquals(View.LAYOUT_DIRECTION_LTR, view(R.id.headerSurahList).getLayoutDirection());
    }

    @Test
    public void arabicSetting_alignsHeaderDividersWithRows() {
        openList(SettingsManager.LANGUAGE_ARABIC);

        assertHeaderAlignedWithRows();
    }

    @Test
    public void englishSetting_alignsHeaderDividersWithRows() {
        openList(SettingsManager.LANGUAGE_ENGLISH);

        assertHeaderAlignedWithRows();
    }

    @Test
    public void clickingNumberHeader_reversesOrder() {
        openList(SettingsManager.LANGUAGE_ENGLISH);

        click(view(R.id.tvHeaderSurahNumber));

        assertRows("At-Tawbah", "Al-Baqarah", "Al-Fatihah");
        assertHeaders("Surah", "No. ▼", "Verses", "Type");
    }

    @Test
    public void clickingVerseCountHeader_sortsByCount() {
        openList(SettingsManager.LANGUAGE_ENGLISH);

        click(view(R.id.tvHeaderAyahCount));

        assertRows("Al-Fatihah", "At-Tawbah", "Al-Baqarah");
        assertHeaders("Surah", "No.", "Verses ▲", "Type");
    }

    @Test
    public void clickingNameAndTypeHeaders_movesArrow() {
        openList(SettingsManager.LANGUAGE_ENGLISH);

        click(view(R.id.tvHeaderSurahName));
        assertHeaders("Surah ▲", "No.", "Verses", "Type");

        click(view(R.id.tvHeaderRevelationType));
        assertHeaders("Surah", "No.", "Verses", "Type ▲");
    }

    @Test
    public void clickingSurah_opensItsDetails() {
        openList(SettingsManager.LANGUAGE_ENGLISH);

        click(list().getChildAt(1));

        assertEquals(R.id.surahDetailFragment, nav().getCurrentDestination().getId());
        assertEquals(2, currentFragment().requireArguments().getInt(Constants.KEY_SURAH_NUMBER));
        assertEquals("البقرة",
                currentFragment().requireArguments().getString(Constants.KEY_SURAH_NAME));
    }

    private void openList(String language) {
        settings.setLanguage(language);
        launch();
        navigate(R.id.surahListFragment, null);
    }

    private RecyclerView list() {
        RecyclerView list = view(R.id.recyclerViewSurahs);
        layout(list);
        return list;
    }

    /** Compares every column and divider, with the header laid out at the same width as the list. */
    private void assertHeaderAlignedWithRows() {
        RecyclerView list = list();
        View row = list.getChildAt(0);
        ViewGroup columns = row.findViewById(R.id.layoutSurahItem);
        int columnsLeft = row.getLeft() + columns.getLeft();

        ViewGroup header = view(R.id.headerSurahList);
        header.measure(View.MeasureSpec.makeMeasureSpec(list.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        header.layout(0, 0, header.getMeasuredWidth(), header.getMeasuredHeight());

        assertEquals(columns.getChildCount(), header.getChildCount());
        for (int i = 0; i < header.getChildCount(); i++) {
            assertEquals("left edge of column " + i,
                    columnsLeft + columns.getChildAt(i).getLeft(), header.getChildAt(i).getLeft());
            assertEquals("right edge of column " + i,
                    columnsLeft + columns.getChildAt(i).getRight(), header.getChildAt(i).getRight());
        }
    }

    private void assertRows(String... names) {
        RecyclerView list = list();
        assertEquals(names.length, list.getChildCount());
        for (int i = 0; i < names.length; i++) {
            TextView name = list.getChildAt(i).findViewById(R.id.tvSurahName);
            assertEquals(names[i], name.getText().toString());
        }
    }

    private void assertHeaders(String name, String number, String count, String type) {
        assertEquals(name, text(R.id.tvHeaderSurahName));
        assertEquals(number, text(R.id.tvHeaderSurahNumber));
        assertEquals(count, text(R.id.tvHeaderAyahCount));
        assertEquals(type, text(R.id.tvHeaderRevelationType));
    }
}

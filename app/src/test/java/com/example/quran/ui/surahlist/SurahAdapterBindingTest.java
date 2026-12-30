package com.example.quran.ui.surahlist;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quran.R;
import com.example.quran.data.model.Surah;
import com.example.quran.utils.SettingsManager;
import com.example.quran.utils.SurahFontHelper;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;

/** Checks what a row shows and does, rather than how many rows there are. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SurahAdapterBindingTest {

    private static final Surah FATIHAH =
            new Surah(1, "الفاتحة", "Al-Fatihah", "", 7, "Meccan");
    private static final Surah BAQARAH =
            new Surah(2, "البقرة", "Al-Baqarah", "", 286, "Medinan");

    private Context context;
    private SettingsManager settings;

    @Before
    public void setup() {
        context = new ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme);
        settings = new SettingsManager(context);
    }

    @Test
    public void englishSetting_showsEnglishLeftToRight() {
        settings.setLanguage(SettingsManager.LANGUAGE_ENGLISH);

        View row = bind(BAQARAH, 1f);

        assertEquals("Al-Baqarah", text(row, R.id.tvSurahName).getText().toString());
        assertEquals("2", text(row, R.id.tvSurahNumber).getText().toString());
        assertEquals("286", text(row, R.id.tvAyahCount).getText().toString());
        assertEquals(View.LAYOUT_DIRECTION_LTR,
                row.findViewById(R.id.layoutSurahItem).getLayoutDirection());
    }

    @Test
    public void arabicSetting_showsArabic() {
        settings.setLanguage(SettingsManager.LANGUAGE_ARABIC);

        View row = bind(BAQARAH, 1f);

        assertEquals(SurahFontHelper.getCharacter(2),
                text(row, R.id.tvSurahName).getText().toString());
        assertEquals("٢", text(row, R.id.tvSurahNumber).getText().toString());
        assertEquals("٢٨٦", text(row, R.id.tvAyahCount).getText().toString());
    }

    @Test
    public void arabicSetting_laysRowOutRightToLeft() {
        settings.setLanguage(SettingsManager.LANGUAGE_ARABIC);

        // Direction is only resolved once the row is part of a laid-out list.
        View row = list(null).getChildAt(0);

        assertEquals(View.LAYOUT_DIRECTION_RTL,
                row.findViewById(R.id.layoutSurahItem).getLayoutDirection());
    }

    @Test
    public void showsRevelationIconForBothTypes() {
        assertNotNull(((ImageView) bind(FATIHAH, 1f)
                .findViewById(R.id.ivRevelationType)).getDrawable());
        assertNotNull(((ImageView) bind(BAQARAH, 1f)
                .findViewById(R.id.ivRevelationType)).getDrawable());
    }

    @Test
    public void scalesTextWithFontSize() {
        settings.setLanguage(SettingsManager.LANGUAGE_ENGLISH);

        View row = bind(FATIHAH, 0.8f);
        float density = context.getResources().getDisplayMetrics().scaledDensity;

        assertEquals(18 * 0.8f * density, text(row, R.id.tvSurahName).getTextSize(), 0.01f);
        assertEquals(16 * 0.8f * density, text(row, R.id.tvAyahCount).getTextSize(), 0.01f);
        assertEquals(16 * 0.8f * density, text(row, R.id.tvSurahNumber).getTextSize(), 0.01f);
    }

    @Test
    public void arabicSetting_enlargesCalligraphyName() {
        settings.setLanguage(SettingsManager.LANGUAGE_ARABIC);

        View row = bind(FATIHAH, 0.8f);
        float density = context.getResources().getDisplayMetrics().scaledDensity;

        assertEquals(18 * 0.8f * 1.5f * density,
                text(row, R.id.tvSurahName).getTextSize(), 0.01f);
    }

    @Test
    public void click_reportsClickedSurah() {
        SurahAdapter.OnSurahClickListener listener = mock(SurahAdapter.OnSurahClickListener.class);

        list(listener).getChildAt(1).performClick();

        verify(listener).onSurahClick(BAQARAH);
    }

    @Test
    public void click_withoutListenerIsIgnored() {
        list(null).getChildAt(0).performClick();
    }

    private RecyclerView list(SurahAdapter.OnSurahClickListener listener) {
        SurahAdapter adapter = new SurahAdapter(listener, 1f, context);
        adapter.setSurahs(Arrays.asList(FATIHAH, BAQARAH));
        RecyclerView list = new RecyclerView(context);
        list.setLayoutManager(new LinearLayoutManager(context));
        list.setAdapter(adapter);
        list.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.EXACTLY));
        list.layout(0, 0, 1080, 2000);
        return list;
    }

    private View bind(Surah surah, float multiplier) {
        SurahAdapter adapter = new SurahAdapter(null, multiplier, context);
        adapter.setSurahs(Collections.singletonList(surah));
        SurahAdapter.SurahViewHolder holder =
                adapter.onCreateViewHolder(new FrameLayout(context), 0);
        adapter.onBindViewHolder(holder, 0);
        return holder.itemView;
    }

    private TextView text(View row, int id) {
        return row.findViewById(id);
    }
}

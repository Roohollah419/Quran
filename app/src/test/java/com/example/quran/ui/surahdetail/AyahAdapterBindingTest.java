package com.example.quran.ui.surahdetail;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.example.quran.R;
import com.example.quran.data.model.Ayah;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;

/** Checks what a row shows, rather than how many rows there are. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class AyahAdapterBindingTest {

    private Context context;

    @Before
    public void setup() {
        context = new ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme);
    }

    @Test
    public void showsTextWithArabicNumeralAndTranslation() {
        View row = bind(2, 1234567890, 1f);

        assertEquals("text ﴿١٢٣٤٥٦٧٨٩٠﴾", text(row, R.id.tvAyahArabic).getText().toString());
        assertEquals("translation", text(row, R.id.tvAyahTranslation).getText().toString());
    }

    @Test
    public void showsBismillahOnlyBeforeFirstAyah() {
        assertEquals(View.VISIBLE, bismillahVisibility(2, 1));
        assertEquals(View.VISIBLE, bismillahVisibility(114, 1));
        assertEquals(View.GONE, bismillahVisibility(2, 2));
    }

    @Test
    public void hidesBismillahForFatihahAndTawbah() {
        assertEquals(View.GONE, bismillahVisibility(1, 1));
        assertEquals(View.GONE, bismillahVisibility(9, 1));
    }

    @Test
    public void recycledRow_updatesBismillah() {
        AyahAdapter adapter = new AyahAdapter(1f, context);
        adapter.setAyahs(Arrays.asList(ayah(2, 1), ayah(2, 2)));
        AyahAdapter.AyahViewHolder holder =
                adapter.onCreateViewHolder(new FrameLayout(context), 0);

        adapter.onBindViewHolder(holder, 0);
        adapter.onBindViewHolder(holder, 1);
        assertEquals(View.GONE, text(holder.itemView, R.id.tvBismillah).getVisibility());

        adapter.onBindViewHolder(holder, 0);
        assertEquals(View.VISIBLE, text(holder.itemView, R.id.tvBismillah).getVisibility());
    }

    @Test
    public void scalesTextWithFontSize() {
        View row = bind(2, 1, 1.4f);
        float density = context.getResources().getDisplayMetrics().scaledDensity;

        assertEquals(24 * 1.4f * density, text(row, R.id.tvAyahArabic).getTextSize(), 0.01f);
        assertEquals(24 * 1.4f * density, text(row, R.id.tvBismillah).getTextSize(), 0.01f);
        assertEquals(16 * 1.4f * density, text(row, R.id.tvAyahTranslation).getTextSize(), 0.01f);
    }

    private int bismillahVisibility(int surah, int number) {
        return text(bind(surah, number, 1f), R.id.tvBismillah).getVisibility();
    }

    private View bind(int surah, int number, float multiplier) {
        AyahAdapter adapter = new AyahAdapter(multiplier, context);
        adapter.setAyahs(Collections.singletonList(ayah(surah, number)));
        AyahAdapter.AyahViewHolder holder =
                adapter.onCreateViewHolder(new FrameLayout(context), 0);
        adapter.onBindViewHolder(holder, 0);
        return holder.itemView;
    }

    private Ayah ayah(int surah, int number) {
        return new Ayah(1, surah, number, "text", "translation");
    }

    private TextView text(View row, int id) {
        return row.findViewById(id);
    }
}

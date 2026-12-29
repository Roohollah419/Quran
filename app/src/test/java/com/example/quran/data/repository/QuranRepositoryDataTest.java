package com.example.quran.data.repository;

import static com.example.quran.data.local.dao.LiveDataTestUtil.getValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.quran.data.local.QuranDatabase;
import com.example.quran.data.local.entity.AyahEntity;
import com.example.quran.data.local.entity.SurahEntity;
import com.example.quran.data.model.Ayah;
import com.example.quran.data.model.Surah;
import com.example.quran.testutil.TestDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** Checks the values the repository returns and how it fills an empty database. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class QuranRepositoryDataTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private Context context;
    private QuranDatabase database;

    @Before
    public void setup() {
        context = RuntimeEnvironment.getApplication();
        database = TestDatabase.install(context);
    }

    @After
    public void tearDown() {
        TestDatabase.uninstall(database);
    }

    @Test
    public void emptyDatabase_isSeededFromJson() throws InterruptedException {
        QuranRepository repository = new QuranRepository(context);
        TestDatabase.awaitBackgroundWork();

        assertEquals(114, database.surahDao().getSurahCount());
        assertEquals(6236, database.ayahDao().getAyahCount());
        assertEquals("An-Nas", getValue(repository.getSurahByNumber(114)).getNameEnglish());
    }

    @Test
    public void populatedDatabase_isNotSeededAgain() {
        TestDatabase.insertFixture(database);

        new QuranRepository(context);
        TestDatabase.awaitBackgroundWork();

        assertEquals(3, database.surahDao().getSurahCount());
        assertEquals(4, database.ayahDao().getAyahCount());
    }

    @Test
    public void getAllSurahs_returnsModelsInOrder() throws InterruptedException {
        List<Surah> surahs = getValue(fixtureRepository().getAllSurahs());

        assertEquals(3, surahs.size());
        assertEquals(1, surahs.get(0).getNumber());
        assertEquals(2, surahs.get(1).getNumber());
        assertEquals(9, surahs.get(2).getNumber());
    }

    @Test
    public void getSurahByNumber_mapsEveryField() throws InterruptedException {
        database.surahDao().insert(
                new SurahEntity(2, "البقرة", "Al-Baqarah", "The Cow", 286, "Medinan"));

        Surah surah = getValue(new QuranRepository(context).getSurahByNumber(2));

        assertEquals(2, surah.getNumber());
        assertEquals("البقرة", surah.getNameArabic());
        assertEquals("Al-Baqarah", surah.getNameEnglish());
        assertEquals("The Cow", surah.getTranslation());
        assertEquals(286, surah.getTotalAyahs());
        assertEquals("Medinan", surah.getRevelationType());
    }

    @Test
    public void getSurahByNumber_returnsNullForUnknownSurah() throws InterruptedException {
        assertNull(getValue(fixtureRepository().getSurahByNumber(50)));
    }

    @Test
    public void getAyahsBySurah_returnsOnlyThatSurahWithEveryFieldMapped()
            throws InterruptedException {
        QuranRepository repository = fixtureRepository();
        AyahEntity stored = new AyahEntity(2, 2, "arabic", "translation");
        stored.setId(500);
        database.ayahDao().insert(stored);

        List<Ayah> ayahs = getValue(repository.getAyahsBySurah(2));

        assertEquals(2, ayahs.size());
        assertEquals(TestDatabase.BAQARAH_1, ayahs.get(0).getTextArabic());
        Ayah ayah = ayahs.get(1);
        assertEquals(500, ayah.getId());
        assertEquals(2, ayah.getSurahNumber());
        assertEquals(2, ayah.getAyahNumber());
        assertEquals("arabic", ayah.getTextArabic());
        assertEquals("translation", ayah.getTextTranslation());
    }

    @Test
    public void getAyahsBySurah_returnsEmptyListForUnknownSurah() throws InterruptedException {
        assertTrue(getValue(fixtureRepository().getAyahsBySurah(50)).isEmpty());
    }

    @Test
    public void getRandomAyah_returnsStoredAyah() throws InterruptedException {
        Ayah ayah = getValue(fixtureRepository().getRandomAyah());

        assertTrue(Arrays.asList(TestDatabase.FATIHAH_1, TestDatabase.FATIHAH_2,
                TestDatabase.BAQARAH_1, TestDatabase.TAWBAH_1).contains(ayah.getTextArabic()));
    }

    @Test
    public void getRandomSurahNumber_callsBackOffTheCallingThreadWithStoredSurah() {
        QuranRepository repository = fixtureRepository();
        AtomicInteger number = new AtomicInteger(-1);
        AtomicReference<Thread> thread = new AtomicReference<>();

        repository.getRandomSurahNumber(surahNumber -> {
            number.set(surahNumber);
            thread.set(Thread.currentThread());
        });
        TestDatabase.awaitBackgroundWork();

        assertTrue("got " + number.get(), Arrays.asList(1, 2, 9).contains(number.get()));
        assertNotSame(Thread.currentThread(), thread.get());
    }

    private QuranRepository fixtureRepository() {
        TestDatabase.insertFixture(database);
        return new QuranRepository(context);
    }
}

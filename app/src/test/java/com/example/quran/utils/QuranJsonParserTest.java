package com.example.quran.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.AssetManager;

import com.example.quran.data.local.entity.AyahEntity;
import com.example.quran.data.local.entity.SurahEntity;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class QuranJsonParserTest {

    private Context context;
    private AssetManager assets;

    @Before
    public void setup() {
        context = mock(Context.class);
        assets = mock(AssetManager.class);
        when(context.getAssets()).thenReturn(assets);
    }

    @Test
    public void parseQuranJson_readsFieldsAsUtf8() throws IOException {
        givenJson("[{\"id\":1,\"name\":\"الفاتحة\",\"transliteration\":\"Al-Fatihah\","
                + "\"type\":\"meccan\",\"total_verses\":2,\"verses\":["
                + "{\"id\":1,\"text\":\"بِسۡمِ\"},{\"id\":2,\"text\":\"ٱلۡحَمۡدُ\"}]}]");

        List<QuranJsonParser.QuranChapter> chapters = QuranJsonParser.parseQuranJson(context);

        assertEquals(1, chapters.size());
        QuranJsonParser.QuranChapter chapter = chapters.get(0);
        assertEquals(1, chapter.id);
        assertEquals("الفاتحة", chapter.name);
        assertEquals("Al-Fatihah", chapter.transliteration);
        assertEquals("meccan", chapter.type);
        assertEquals(2, chapter.total_verses);
        assertEquals(2, chapter.verses.size());
        assertEquals(2, chapter.verses.get(1).id);
        assertEquals("ٱلۡحَمۡدُ", chapter.verses.get(1).text);
    }

    @Test
    public void parseQuranJson_propagatesReadFailure() throws IOException {
        when(assets.open("quran.json")).thenThrow(new IOException("missing"));

        assertThrows(IOException.class, () -> QuranJsonParser.parseQuranJson(context));
    }

    @Test
    public void toSurahEntity_mapsEveryField() {
        QuranJsonParser.QuranChapter chapter = chapter("medinan");
        chapter.transliteration = "Al-Baqarah";
        chapter.translation = "The Cow";

        SurahEntity surah = QuranJsonParser.toSurahEntity(chapter);

        assertEquals(2, surah.getNumber());
        assertEquals("البقرة", surah.getNameArabic());
        assertEquals("Al-Baqarah", surah.getNameEnglish());
        assertEquals("The Cow", surah.getTranslation());
        assertEquals(286, surah.getTotalAyahs());
        assertEquals(Constants.MEDINAN, surah.getRevelationType());
    }

    @Test
    public void toSurahEntity_replacesMissingNamesWithEmptyText() {
        SurahEntity surah = QuranJsonParser.toSurahEntity(chapter("medinan"));

        assertEquals("", surah.getNameEnglish());
        assertEquals("", surah.getTranslation());
    }

    @Test
    public void toSurahEntity_matchesMeccanIgnoringCase() {
        assertEquals(Constants.MECCAN,
                QuranJsonParser.toSurahEntity(chapter("meccan")).getRevelationType());
        assertEquals(Constants.MECCAN,
                QuranJsonParser.toSurahEntity(chapter("MECCAN")).getRevelationType());
    }

    @Test
    public void toAyahEntity_mapsFieldsWithEmptyTranslation() {
        QuranJsonParser.QuranVerse verse = new QuranJsonParser.QuranVerse();
        verse.id = 255;
        verse.text = "text";

        AyahEntity ayah = QuranJsonParser.toAyahEntity(2, verse);

        assertEquals(2, ayah.getSurahNumber());
        assertEquals(255, ayah.getAyahNumber());
        assertEquals("text", ayah.getTextArabic());
        assertEquals("", ayah.getTextTranslation());
    }

    @Test
    public void parseAndConvert_keepsSurahWithoutVerses() throws IOException {
        givenJson("[{\"id\":1,\"name\":\"a\",\"type\":\"meccan\",\"total_verses\":0}]");

        QuranJsonParser.QuranData data = QuranJsonParser.parseAndConvert(context);

        assertEquals(1, data.surahs.size());
        assertTrue(data.ayahs.isEmpty());
    }

    @Test
    public void parseAndConvert_returnsEmptyDataWhenFileCannotBeRead() throws IOException {
        when(assets.open("quran.json")).thenThrow(new IOException("missing"));

        QuranJsonParser.QuranData data = QuranJsonParser.parseAndConvert(context);

        assertTrue(data.surahs.isEmpty());
        assertTrue(data.ayahs.isEmpty());
    }

    /** Checks the file that ships with the app, not a sample. */
    @Test
    public void shippedQuranJson_isComplete() throws IOException {
        when(assets.open("quran.json"))
                .thenReturn(new FileInputStream("src/main/assets/quran.json"));

        QuranJsonParser.QuranData data = QuranJsonParser.parseAndConvert(context);

        assertEquals(Constants.TOTAL_SURAHS, data.surahs.size());
        assertEquals(6236, data.ayahs.size());

        int next = 0;
        for (int i = 0; i < data.surahs.size(); i++) {
            SurahEntity surah = data.surahs.get(i);
            assertEquals(i + 1, surah.getNumber());
            assertFalse("Arabic name of " + (i + 1), surah.getNameArabic().isEmpty());
            assertFalse("English name of " + (i + 1), surah.getNameEnglish().isEmpty());
            for (int number = 1; number <= surah.getTotalAyahs(); number++) {
                AyahEntity ayah = data.ayahs.get(next++);
                assertEquals(surah.getNumber(), ayah.getSurahNumber());
                assertEquals(number, ayah.getAyahNumber());
                assertNotNull(ayah.getTextArabic());
                assertFalse(ayah.getTextArabic().trim().isEmpty());
            }
        }
        assertEquals("every Ayah belongs to a Surah", data.ayahs.size(), next);
    }

    private void givenJson(String json) throws IOException {
        when(assets.open("quran.json"))
                .thenReturn(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));
    }

    private QuranJsonParser.QuranChapter chapter(String type) {
        QuranJsonParser.QuranChapter chapter = new QuranJsonParser.QuranChapter();
        chapter.id = 2;
        chapter.name = "البقرة";
        chapter.type = type;
        chapter.total_verses = 286;
        return chapter;
    }
}

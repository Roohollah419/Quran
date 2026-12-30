package com.example.quran.data.local.entity;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SurahEntityTest {

    @Test
    public void constructor_setsEveryField() {
        assertFields(new SurahEntity(2, "البقرة", "Al-Baqarah", "The Cow", 286, "Medinan"));
    }

    @Test
    public void setters_setEveryField() {
        SurahEntity surah = new SurahEntity();
        surah.setNumber(2);
        surah.setNameArabic("البقرة");
        surah.setNameEnglish("Al-Baqarah");
        surah.setTranslation("The Cow");
        surah.setTotalAyahs(286);
        surah.setRevelationType("Medinan");

        assertFields(surah);
    }

    private void assertFields(SurahEntity surah) {
        assertEquals(2, surah.getNumber());
        assertEquals("البقرة", surah.getNameArabic());
        assertEquals("Al-Baqarah", surah.getNameEnglish());
        assertEquals("The Cow", surah.getTranslation());
        assertEquals(286, surah.getTotalAyahs());
        assertEquals("Medinan", surah.getRevelationType());
    }
}

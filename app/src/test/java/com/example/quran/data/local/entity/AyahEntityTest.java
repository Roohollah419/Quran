package com.example.quran.data.local.entity;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AyahEntityTest {

    @Test
    public void constructor_setsFieldsAndLeavesIdForRoomToGenerate() {
        AyahEntity ayah = new AyahEntity(2, 255, "arabic", "translation");

        assertEquals(0, ayah.getId());
        assertFields(ayah);
    }

    @Test
    public void setters_setEveryField() {
        AyahEntity ayah = new AyahEntity();
        ayah.setId(262);
        ayah.setSurahNumber(2);
        ayah.setAyahNumber(255);
        ayah.setTextArabic("arabic");
        ayah.setTextTranslation("translation");

        assertEquals(262, ayah.getId());
        assertFields(ayah);
    }

    private void assertFields(AyahEntity ayah) {
        assertEquals(2, ayah.getSurahNumber());
        assertEquals(255, ayah.getAyahNumber());
        assertEquals("arabic", ayah.getTextArabic());
        assertEquals("translation", ayah.getTextTranslation());
    }
}

package com.example.quran.testutil;

import android.content.Context;

import androidx.room.Room;

import com.example.quran.data.local.QuranDatabase;
import com.example.quran.data.local.entity.AyahEntity;
import com.example.quran.data.local.entity.SurahEntity;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Replaces the QuranDatabase singleton with an in-memory database, so that code which
 * builds its own QuranRepository can be tested in isolation.
 */
public final class TestDatabase {

    public static final String FATIHAH_1 = "fatihah-ayah-1";
    public static final String FATIHAH_2 = "fatihah-ayah-2";
    public static final String BAQARAH_1 = "baqarah-ayah-1";
    public static final String TAWBAH_1 = "tawbah-ayah-1";

    private TestDatabase() {
    }

    public static QuranDatabase install(Context context) {
        QuranDatabase database = Room.inMemoryDatabaseBuilder(context, QuranDatabase.class)
                .allowMainThreadQueries()
                .build();
        setInstance(database);
        return database;
    }

    /** Three Surahs; a non-empty database also stops the repository seeding from JSON. */
    public static void insertFixture(QuranDatabase database) {
        database.surahDao().insertAll(Arrays.asList(
                new SurahEntity(1, "الفاتحة", "Al-Fatihah", "", 7, "Meccan"),
                new SurahEntity(2, "البقرة", "Al-Baqarah", "", 286, "Medinan"),
                new SurahEntity(9, "التوبة", "At-Tawbah", "", 129, "Medinan")));
        database.ayahDao().insertAll(Arrays.asList(
                new AyahEntity(1, 1, FATIHAH_1, ""),
                new AyahEntity(1, 2, FATIHAH_2, ""),
                new AyahEntity(2, 1, BAQARAH_1, ""),
                new AyahEntity(9, 1, TAWBAH_1, "")));
    }

    /** Waits for everything submitted to QuranDatabase.databaseWriteExecutor to finish. */
    public static void awaitBackgroundWork() {
        // Occupy every thread at once: that is only possible when all earlier tasks are done.
        // (The executor's own task counts miss a task that is just being started.)
        ThreadPoolExecutor executor = (ThreadPoolExecutor) QuranDatabase.databaseWriteExecutor;
        int threads = executor.getCorePoolSize();
        CountDownLatch allOccupied = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            executor.execute(() -> {
                allOccupied.countDown();
                await(allOccupied);
            });
        }
        await(allOccupied);
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(30, TimeUnit.SECONDS)) {
                throw new AssertionError("Database executor did not become idle");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);
        }
    }

    public static void uninstall(QuranDatabase database) {
        awaitBackgroundWork();
        setInstance(null);
        database.close();
    }

    public static void setInstance(QuranDatabase database) {
        try {
            Field field = QuranDatabase.class.getDeclaredField("INSTANCE");
            field.setAccessible(true);
            field.set(null, database);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}

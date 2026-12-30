package com.example.quran.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import android.content.Context;

import com.example.quran.testutil.TestDatabase;
import com.example.quran.utils.Constants;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class QuranDatabaseTest {

    private QuranDatabase database;

    @Before
    public void setup() {
        TestDatabase.awaitBackgroundWork();
        TestDatabase.setInstance(null);
        Context context = RuntimeEnvironment.getApplication();
        database = QuranDatabase.getInstance(context);
    }

    @After
    public void tearDown() {
        TestDatabase.uninstall(database);
    }

    @Test
    public void getInstance_returnsTheSameInstance() {
        assertSame(database, QuranDatabase.getInstance(RuntimeEnvironment.getApplication()));
    }

    @Test
    public void getInstance_opensNamedDatabaseAtCurrentVersion() {
        assertEquals(Constants.DATABASE_NAME, database.getOpenHelper().getDatabaseName());
        assertEquals(Constants.DATABASE_VERSION,
                database.getOpenHelper().getWritableDatabase().getVersion());
    }

    @Test
    public void daos_areAvailable() {
        assertNotNull(database.surahDao());
        assertNotNull(database.ayahDao());
    }
}

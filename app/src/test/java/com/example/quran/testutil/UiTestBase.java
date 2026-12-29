package com.example.quran.testutil;

import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quran.MainActivity;
import com.example.quran.R;
import com.example.quran.data.local.QuranDatabase;
import com.example.quran.utils.SettingsManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

/** Runs the real MainActivity and navigation graph on top of the in-memory fixture. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public abstract class UiTestBase {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    protected Context context;
    protected SettingsManager settings;
    protected QuranDatabase database;
    protected ActivityController<MainActivity> controller;

    @Before
    public void setUpUi() {
        context = RuntimeEnvironment.getApplication();
        settings = new SettingsManager(context);
        database = TestDatabase.install(context);
        TestDatabase.insertFixture(database);
    }

    @After
    public void tearDownUi() {
        if (controller != null) {
            controller.pause().stop().destroy();
        }
        idle();
        TestDatabase.uninstall(database);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    protected void launch() {
        // An explicit Intent is kept across recreate(), as on a device; without one Robolectric
        // creates a new Intent and loses the extras MainActivity stores in it.
        Intent intent = new Intent(context, MainActivity.class);
        controller = Robolectric.buildActivity(MainActivity.class, intent).setup();
        idle();
    }

    /** The current activity; a different object after a recreate(). */
    protected MainActivity activity() {
        return controller.get();
    }

    protected void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    protected NavController nav() {
        return navHost().getNavController();
    }

    protected void navigate(int destination, Bundle args) {
        nav().navigate(destination, args);
        idle();
    }

    protected Fragment currentFragment() {
        return navHost().getChildFragmentManager().getPrimaryNavigationFragment();
    }

    protected <T extends View> T view(int id) {
        return currentFragment().requireView().findViewById(id);
    }

    protected String text(int id) {
        return ((TextView) view(id)).getText().toString();
    }

    protected void click(View view) {
        view.performClick();
        idle();
    }

    protected float sp(float value) {
        return value * context.getResources().getDisplayMetrics().scaledDensity;
    }

    /** Lays the list out at a fixed size so its rows exist regardless of the window size. */
    protected static void layout(RecyclerView list) {
        list.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(4000, View.MeasureSpec.EXACTLY));
        list.layout(0, 0, 1080, 4000);
    }

    private NavHostFragment navHost() {
        return (NavHostFragment) activity().getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
    }
}

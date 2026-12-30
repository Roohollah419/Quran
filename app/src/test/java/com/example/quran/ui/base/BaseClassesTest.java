package com.example.quran.ui.base;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.FragmentActivity;

import com.example.quran.R;
import com.example.quran.data.repository.QuranRepository;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class BaseClassesTest {

    @Test
    public void baseActivity_setsUpUiBeforeObservingData() {
        TestActivity activity = Robolectric.buildActivity(TestActivity.class).create().get();

        assertEquals(Arrays.asList("setupUI", "observeData"), activity.calls);
    }

    @Test
    public void baseFragment_setsUpUiWithItsViewBeforeObservingData() {
        TestFragment fragment = new TestFragment();
        FragmentActivity activity =
                Robolectric.buildActivity(FragmentActivity.class).setup().get();

        activity.getSupportFragmentManager().beginTransaction()
                .add(android.R.id.content, fragment).commitNow();

        assertEquals(Arrays.asList("setupUI", "observeData"), fragment.calls);
        assertSame(fragment.requireView(), fragment.setupView);
    }

    @Test
    public void baseViewModel_exposesRepositoryToSubclasses() {
        QuranRepository repository = mock(QuranRepository.class);

        BaseViewModel viewModel = new BaseViewModel(repository) { };

        assertSame(repository, viewModel.repository);
    }

    public static class TestActivity extends BaseActivity {
        final List<String> calls = new ArrayList<>();

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            setTheme(R.style.AppTheme);
            super.onCreate(savedInstanceState);
        }

        @Override
        protected void setupUI() {
            calls.add("setupUI");
        }

        @Override
        protected void observeData() {
            calls.add("observeData");
        }
    }

    public static class TestFragment extends BaseFragment {
        final List<String> calls = new ArrayList<>();
        View setupView;

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
            return new View(inflater.getContext());
        }

        @Override
        protected void setupUI(View view) {
            calls.add("setupUI");
            setupView = view;
        }

        @Override
        protected void observeData() {
            calls.add("observeData");
        }
    }
}

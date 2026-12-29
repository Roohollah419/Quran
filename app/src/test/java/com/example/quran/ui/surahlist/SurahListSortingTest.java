package com.example.quran.ui.surahlist;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.example.quran.data.model.Surah;
import com.example.quran.data.repository.QuranRepository;
import com.example.quran.ui.surahlist.SurahListViewModel.SortField;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Checks the resulting order; SurahListViewModelTest covers the sort state. */
public class SurahListSortingTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private static final Surah FATIHAH =
            new Surah(1, "الفاتحة", "Al-Fatihah", "", 7, "Meccan");
    private static final Surah BAQARAH =
            new Surah(2, "البقرة", "Al-Baqarah", "", 286, "Medinan");
    private static final Surah IMRAN =
            new Surah(3, "آل عمران", "Ali 'Imran", "", 200, "Medinan");
    private static final Surah ANAM =
            new Surah(6, "الأنعام", "Al-An'am", "", 165, "Meccan");

    private MutableLiveData<List<Surah>> source;
    private SurahListViewModel viewModel;

    @Before
    public void setup() {
        source = new MutableLiveData<>();
        QuranRepository repository = mock(QuranRepository.class);
        when(repository.getAllSurahs()).thenReturn(source);
        viewModel = new SurahListViewModel(repository);
        viewModel.getSortedSurahs().observeForever(surahs -> { });
    }

    @Test
    public void nothingIsEmittedBeforeDataLoads() {
        viewModel.sortBy(SortField.AYAH_COUNT);

        assertNull(viewModel.getSortedSurahs().getValue());
    }

    @Test
    public void defaultOrder_isByNumber() {
        load();

        assertOrder(1, 2, 3, 6);
    }

    @Test
    public void number_reversesOnSecondClick() {
        load();

        viewModel.sortBy(SortField.NUMBER);

        assertOrder(6, 3, 2, 1);
    }

    @Test
    public void ayahCount_sortsBothWays() {
        load();

        viewModel.sortBy(SortField.AYAH_COUNT);
        assertOrder(1, 6, 3, 2);

        viewModel.sortBy(SortField.AYAH_COUNT);
        assertOrder(2, 3, 6, 1);
    }

    @Test
    public void name_sortsByArabicNameByDefault() {
        load();

        viewModel.sortBy(SortField.NAME);

        assertOrder(3, 6, 2, 1);
    }

    @Test
    public void name_sortsByEnglishNameInEnglish() {
        load();
        viewModel.setLanguage(false);

        viewModel.sortBy(SortField.NAME);

        assertOrder(6, 2, 1, 3);
    }

    @Test
    public void changingLanguage_resortsNames() {
        load();
        viewModel.sortBy(SortField.NAME);

        viewModel.setLanguage(false);

        assertOrder(6, 2, 1, 3);
    }

    @Test
    public void revelationType_groupsMeccanFirst() {
        load();

        viewModel.sortBy(SortField.REVELATION_TYPE);

        List<Surah> sorted = viewModel.getSortedSurahs().getValue();
        assertEquals("Meccan", sorted.get(0).getRevelationType());
        assertEquals("Meccan", sorted.get(1).getRevelationType());
        assertEquals("Medinan", sorted.get(2).getRevelationType());
        assertEquals("Medinan", sorted.get(3).getRevelationType());
    }

    @Test
    public void newField_startsAscendingAgain() {
        load();
        viewModel.sortBy(SortField.NUMBER);

        viewModel.sortBy(SortField.AYAH_COUNT);

        assertOrder(1, 6, 3, 2);
    }

    @Test
    public void reloadedData_keepsChosenSort() {
        load();
        viewModel.sortBy(SortField.AYAH_COUNT);

        source.setValue(Arrays.asList(BAQARAH, FATIHAH));

        assertOrder(1, 2);
    }

    @Test
    public void sorting_doesNotModifySourceList() {
        List<Surah> original = load();
        List<Surah> before = new ArrayList<>(original);

        viewModel.sortBy(SortField.AYAH_COUNT);

        assertEquals(before, original);
    }

    @Test
    public void emptyList_staysEmpty() {
        source.setValue(Collections.emptyList());

        viewModel.sortBy(SortField.NAME);

        assertTrue(viewModel.getSortedSurahs().getValue().isEmpty());
    }

    private List<Surah> load() {
        List<Surah> surahs = Arrays.asList(IMRAN, FATIHAH, ANAM, BAQARAH);
        source.setValue(surahs);
        return surahs;
    }

    private void assertOrder(Integer... numbers) {
        List<Integer> actual = new ArrayList<>();
        for (Surah surah : viewModel.getSortedSurahs().getValue()) {
            actual.add(surah.getNumber());
        }
        assertEquals(Arrays.asList(numbers), actual);
    }
}

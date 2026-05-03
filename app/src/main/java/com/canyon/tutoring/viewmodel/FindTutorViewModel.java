/*
 * FindTutorViewModel.java
 *
 * Purpose: Manages tutor search, filtering, and sorting for the discover screen
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-06, US-07
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.repository.TutorRepository;
import com.canyon.tutoring.util.TutorSearchFilter;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the find/discover tutor screen, supporting search,
 * subject filtering, and sorting by rating or price.
 */
public class FindTutorViewModel extends AndroidViewModel {
    private static final int SORT_NONE = 0;
    private static final int SORT_RATING_DESC = 1;
    private static final int SORT_PRICE_ASC = 2;
    private static final int SORT_PRICE_DESC = 3;

    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;

    /**
     * Stores the allTutorsLiveData instance.
     */
    private final MutableLiveData<List<TutorProfile>> allTutorsLiveData = new MutableLiveData<>();
    /**
     * Stores the filteredTutorsLiveData instance.
     */
    private final MutableLiveData<List<TutorProfile>> filteredTutorsLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    /**
     * Stores the searchQueryLiveData instance.
     */
    private final MutableLiveData<String> searchQueryLiveData = new MutableLiveData<>();
    /**
     * Stores the selectedSubjectFilterLiveData instance.
     */
    private final MutableLiveData<String> selectedSubjectFilterLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> minimumRatingLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> maximumHourlyRateLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> availableOnlyLiveData = new MutableLiveData<>(false);

    /**
     * Holds the cachedTutors value.
     */
    private List<TutorProfile> cachedTutors = new ArrayList<>();
    private int sortMode = SORT_NONE;

    /**
     * Constructs a new FindTutorViewModel.
     *
     * @param app the application context
     */
    public FindTutorViewModel(@NonNull Application app) {
        super(app);
        tutorRepository = new TutorRepository();
    }

    /**
     * Returns all loaded tutors before filtering.
     *
     * @return LiveData containing the full list of TutorProfile objects
     */
    public LiveData<List<TutorProfile>> getAllTutors() {
        return allTutorsLiveData;
    }

    /**
     * Returns the filtered and sorted list of tutors.
     *
     * @return LiveData containing the filtered list of TutorProfile objects
     */
    public LiveData<List<TutorProfile>> getFilteredTutors() {
        return filteredTutorsLiveData;
    }

    /**
     * Returns the loading state.
     *
     * @return LiveData containing true if data is being loaded
     */
    public LiveData<Boolean> isLoading() {
        return isLoadingLiveData;
    }

    /**
     * Returns the latest error message.
     *
     * @return LiveData containing the error message string
     */
    public LiveData<String> getError() {
        return errorLiveData;
    }

    /**
     * Returns the current search query.
     *
     * @return LiveData containing the search query string
     */
    public LiveData<String> getSearchQuery() {
        return searchQueryLiveData;
    }

    /**
     * Returns the currently selected subject filter.
     *
     * @return LiveData containing the subject filter string
     */
    public LiveData<String> getSelectedSubjectFilter() {
        return selectedSubjectFilterLiveData;
    }

    public LiveData<Double> getMinimumRating() {
        return minimumRatingLiveData;
    }

    public LiveData<Double> getMaximumHourlyRate() {
        return maximumHourlyRateLiveData;
    }

    public LiveData<Boolean> getAvailableOnly() {
        return availableOnlyLiveData;
    }

    /**
     * Loads all available tutors from the repository.
     */
    public void loadTutors() {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        tutorRepository.getAllTutors(
                tutors -> {
                    cachedTutors = tutors != null ? tutors : new ArrayList<>();
                    allTutorsLiveData.postValue(new ArrayList<>(cachedTutors));
                    postFilteredTutors();
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load tutors. Please try again.");
                });
    }

    /**
     * Searches tutors by name or subject matching the query string.
     *
     * @param query the search query
     */
    public void searchTutors(String query) {
        searchQueryLiveData.setValue(query);
        applyFilters();
    }

    /**
     * Filters tutors by the specified subject.
     *
     * @param subject the subject to filter by, or null to clear the filter
     */
    public void filterBySubject(String subject) {
        selectedSubjectFilterLiveData.setValue(subject);
        applyFilters();
    }

    public void filterByMinimumRating(Double minimumRating) {
        minimumRatingLiveData.setValue(minimumRating);
        applyFilters();
    }

    public void filterByMaximumHourlyRate(Double maximumHourlyRate) {
        maximumHourlyRateLiveData.setValue(maximumHourlyRate);
        applyFilters();
    }

    public void filterByAvailability(boolean availableOnly) {
        availableOnlyLiveData.setValue(availableOnly);
        applyFilters();
    }

    /**
     * Sorts the filtered tutors by rating in descending order.
     */
    public void sortByRating() {
        sortMode = SORT_RATING_DESC;
        applyFilters();
    }

    /**
     * Sorts the filtered tutors by price from low to high.
     */
    public void sortByPriceLowToHigh() {
        sortMode = SORT_PRICE_ASC;
        applyFilters();
    }

    /**
     * Sorts the filtered tutors by price from high to low.
     */
    public void sortByPriceHighToLow() {
        sortMode = SORT_PRICE_DESC;
        applyFilters();
    }

    public void clearFilters() {
        searchQueryLiveData.setValue("");
        selectedSubjectFilterLiveData.setValue(null);
        minimumRatingLiveData.setValue(null);
        maximumHourlyRateLiveData.setValue(null);
        availableOnlyLiveData.setValue(false);
        sortMode = SORT_NONE;
        applyFilters();
    }

    /**
     * Applies current search query and subject filter to the cached tutor list.
     */
    private void applyFilters() {
        filteredTutorsLiveData.setValue(buildFilteredTutors());
    }

    private void postFilteredTutors() {
        filteredTutorsLiveData.postValue(buildFilteredTutors());
    }

    private List<TutorProfile> buildFilteredTutors() {
        List<TutorProfile> result = TutorSearchFilter.filter(
                cachedTutors,
                searchQueryLiveData.getValue(),
                selectedSubjectFilterLiveData.getValue(),
                minimumRatingLiveData.getValue(),
                maximumHourlyRateLiveData.getValue(),
                Boolean.TRUE.equals(availableOnlyLiveData.getValue()));
        switch (sortMode) {
            case SORT_RATING_DESC:
                return TutorSearchFilter.sortByRatingDescending(result);
            case SORT_PRICE_ASC:
                return TutorSearchFilter.sortByPriceLowToHigh(result);
            case SORT_PRICE_DESC:
                return TutorSearchFilter.sortByPriceHighToLow(result);
            case SORT_NONE:
            default:
                return result;
        }
    }
}

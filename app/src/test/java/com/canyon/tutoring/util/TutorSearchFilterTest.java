package com.canyon.tutoring.util;

import static com.google.common.truth.Truth.assertThat;

import com.canyon.tutoring.model.TutorProfile;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class TutorSearchFilterTest {

    @Test
    public void filter_queryMatchesTutorNameOrPartialSubjectCaseInsensitive() {
        TutorProfile calculus = tutor("tutor-1", "Ava", "Nguyen",
                true, 4.8, 35.0, "Calculus", "Physics");
        TutorProfile writing = tutor("tutor-2", "Ben", "Ortiz",
                true, 4.9, 25.0, "Writing");

        List<TutorProfile> byName = TutorSearchFilter.filter(
                Arrays.asList(calculus, writing), "ava", null, null, null, false);
        List<TutorProfile> bySubject = TutorSearchFilter.filter(
                Arrays.asList(calculus, writing), "calc", null, null, null, false);

        assertThat(byName).containsExactly(calculus);
        assertThat(bySubject).containsExactly(calculus);
    }

    @Test
    public void filter_subjectRatingAvailabilityAndPriceMustAllMatch() {
        TutorProfile bestFit = tutor("tutor-1", "Ava", "Nguyen",
                true, 4.8, 35.0, "Calculus", "Physics");
        TutorProfile unavailable = tutor("tutor-2", "Ben", "Ortiz",
                false, 5.0, 30.0, "Calculus");
        TutorProfile tooExpensive = tutor("tutor-3", "Cora", "Singh",
                true, 4.9, 85.0, "Calculus");
        TutorProfile tooLowRated = tutor("tutor-4", "Drew", "Lee",
                true, 3.7, 20.0, "Calculus");
        TutorProfile wrongSubject = tutor("tutor-5", "Eli", "Park",
                true, 5.0, 20.0, "Chemistry");

        List<TutorProfile> filtered = TutorSearchFilter.filter(
                Arrays.asList(bestFit, unavailable, tooExpensive, tooLowRated, wrongSubject),
                "",
                "calculus",
                4.5,
                40.0,
                true);

        assertThat(filtered).containsExactly(bestFit);
    }

    @Test
    public void sortByRatingAndPrice_useExpectedStudentOrdering() {
        TutorProfile lowCost = tutor("tutor-1", "Ava", "Nguyen",
                true, 4.2, 25.0, "Math");
        TutorProfile highRating = tutor("tutor-2", "Ben", "Ortiz",
                true, 4.9, 45.0, "Math");
        TutorProfile mid = tutor("tutor-3", "Cora", "Singh",
                true, 4.7, 35.0, "Math");

        assertThat(TutorSearchFilter.sortByRatingDescending(Arrays.asList(lowCost, highRating, mid)))
                .containsExactly(highRating, mid, lowCost).inOrder();
        assertThat(TutorSearchFilter.sortByPriceLowToHigh(Arrays.asList(highRating, mid, lowCost)))
                .containsExactly(lowCost, mid, highRating).inOrder();
        assertThat(TutorSearchFilter.sortByPriceHighToLow(Arrays.asList(lowCost, mid, highRating)))
                .containsExactly(highRating, mid, lowCost).inOrder();
    }

    @Test
    public void filter_nullInputReturnsEmptyList() {
        assertThat(TutorSearchFilter.filter(null, "math", null, null, null, false)).isEmpty();
    }

    private TutorProfile tutor(String id,
                               String firstName,
                               String lastName,
                               boolean available,
                               double rating,
                               double rate,
                               String... subjects) {
        TutorProfile tutor = new TutorProfile();
        tutor.setTutorId(id);
        tutor.setFirstName(firstName);
        tutor.setLastName(lastName);
        tutor.setDisplayName(firstName + " " + lastName);
        tutor.setAvailable(available);
        tutor.setAverageRating(rating);
        tutor.setHourlyRate(rate);
        tutor.setSubjects(Arrays.asList(subjects));
        return tutor;
    }
}

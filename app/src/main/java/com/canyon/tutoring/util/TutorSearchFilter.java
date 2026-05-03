package com.canyon.tutoring.util;

import com.canyon.tutoring.model.TutorProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pure tutor discovery rules shared by repository and view-model search flows.
 */
public final class TutorSearchFilter {
    private TutorSearchFilter() {
    }

    public static List<TutorProfile> filter(List<TutorProfile> tutors,
                                            String query,
                                            String subject,
                                            Double minimumRating,
                                            Double maximumHourlyRate,
                                            boolean availableOnly) {
        List<TutorProfile> result = new ArrayList<>();
        if (tutors == null) {
            return result;
        }

        for (TutorProfile tutor : tutors) {
            if (tutor == null) {
                continue;
            }
            if (!matchesQuery(tutor, query)) {
                continue;
            }
            if (!matchesSubject(tutor, subject)) {
                continue;
            }
            if (minimumRating != null && tutor.getAverageRating() < minimumRating) {
                continue;
            }
            if (maximumHourlyRate != null && tutor.getHourlyRate() > maximumHourlyRate) {
                continue;
            }
            if (availableOnly && !tutor.isAvailable()) {
                continue;
            }
            result.add(tutor);
        }
        return result;
    }

    public static List<TutorProfile> search(String query, List<TutorProfile> tutors) {
        return filter(tutors, query, null, null, null, false);
    }

    public static List<TutorProfile> sortByRatingDescending(List<TutorProfile> tutors) {
        List<TutorProfile> sorted = safeCopy(tutors);
        sorted.sort((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating()));
        return sorted;
    }

    public static List<TutorProfile> sortByPriceLowToHigh(List<TutorProfile> tutors) {
        List<TutorProfile> sorted = safeCopy(tutors);
        sorted.sort((a, b) -> Double.compare(a.getHourlyRate(), b.getHourlyRate()));
        return sorted;
    }

    public static List<TutorProfile> sortByPriceHighToLow(List<TutorProfile> tutors) {
        List<TutorProfile> sorted = safeCopy(tutors);
        sorted.sort((a, b) -> Double.compare(b.getHourlyRate(), a.getHourlyRate()));
        return sorted;
    }

    private static boolean matchesQuery(TutorProfile tutor, String query) {
        String normalized = normalize(query);
        if (normalized.isEmpty()) {
            return true;
        }

        StringBuilder name = new StringBuilder();
        append(name, tutor.getDisplayName());
        append(name, tutor.getFirstName());
        append(name, tutor.getLastName());
        if (name.toString().toLowerCase(Locale.US).contains(normalized)) {
            return true;
        }

        return subjectsContain(tutor, normalized, false);
    }

    private static boolean matchesSubject(TutorProfile tutor, String subject) {
        String normalized = normalize(subject);
        return normalized.isEmpty() || subjectsContain(tutor, normalized, true);
    }

    private static boolean subjectsContain(TutorProfile tutor, String normalizedSubject, boolean exact) {
        if (tutor.getSubjects() == null) {
            return false;
        }
        for (String subject : tutor.getSubjects()) {
            String candidate = normalize(subject);
            if (exact ? candidate.equals(normalizedSubject) : candidate.contains(normalizedSubject)) {
                return true;
            }
        }
        return false;
    }

    private static void append(StringBuilder builder, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        if (builder.length() > 0) {
            builder.append(' ');
        }
        builder.append(value.trim());
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.US);
    }

    private static List<TutorProfile> safeCopy(List<TutorProfile> tutors) {
        return tutors == null ? new ArrayList<>() : new ArrayList<>(tutors);
    }
}

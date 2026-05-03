package com.canyon.tutoring.util;

import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.model.TutorProfile;
import com.google.firebase.Timestamp;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class TutorAvailabilityPlanner {
    private static final SimpleDateFormat DATE_KEY_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private static final SimpleDateFormat SLOT_FORMAT =
            new SimpleDateFormat("h:mm a", Locale.US);
    private static final String[] SLOT_PARSE_PATTERNS = {
            "h:mm a", "ha", "h a", "H:mm", "HH:mm"
    };

    private TutorAvailabilityPlanner() {
    }

    public static Map<String, List<String>> normalizeAvailability(Map<String, List<String>> availability) {
        Map<String, List<String>> normalized = new LinkedHashMap<>();
        if (availability == null) {
            return normalized;
        }
        for (Map.Entry<String, List<String>> entry : availability.entrySet()) {
            String day = normalizeDay(entry.getKey());
            if (day.isEmpty()) {
                continue;
            }
            Set<String> uniqueSlots = new LinkedHashSet<>();
            if (entry.getValue() != null) {
                for (String slot : entry.getValue()) {
                    String normalizedSlot = normalizeSlot(slot);
                    if (!normalizedSlot.isEmpty()) {
                        uniqueSlots.add(normalizedSlot);
                    }
                }
            }
            if (!uniqueSlots.isEmpty()) {
                normalized.put(day, new ArrayList<>(uniqueSlots));
            }
        }
        return normalized;
    }

    public static List<String> openSlotsForDay(String day,
                                               Map<String, List<String>> availability,
                                               List<Session> sessions) {
        Map<String, List<String>> normalized = normalizeAvailability(availability);
        List<String> slots = new ArrayList<>(normalized.getOrDefault(normalizeDay(day), new ArrayList<>()));
        if (sessions == null || slots.isEmpty()) {
            return slots;
        }
        Set<String> blocked = new LinkedHashSet<>();
        for (Session session : sessions) {
            if (session == null || session.getScheduledAt() == null || session.isCancelled()) {
                continue;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(session.getScheduledAt().toDate());
            String sessionDay = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.US);
            if (normalizeDay(day).equals(normalizeDay(sessionDay))) {
                blocked.add(session.getFormattedTime());
            }
        }
        slots.removeIf(blocked::contains);
        return slots;
    }

    public static List<String> openSlotsForDate(Calendar date,
                                                TutorProfile tutor,
                                                List<Session> sessions,
                                                int durationMinutes) {
        if (date == null || tutor == null) {
            return new ArrayList<>();
        }
        String day = dayKey(date);
        String dateKey = dateKey(date);
        Map<String, List<String>> availability = normalizeAvailability(tutor.getAvailability());
        Map<String, List<String>> exceptions = normalizeExceptions(tutor.getAvailabilityExceptions());

        List<String> slots = new ArrayList<>(availability.getOrDefault(day, new ArrayList<>()));
        List<String> blockedForDate = exceptions.get(dateKey);
        if (blockedForDate != null && !blockedForDate.isEmpty()) {
            slots.removeIf(blockedForDate::contains);
        }

        List<String> available = new ArrayList<>();
        for (String slot : slots) {
            Calendar start = buildStart(date, slot);
            if (start == null || start.getTime().before(new Date())) {
                continue;
            }
            if (!hasConflict(start, durationMinutes, sessions)) {
                available.add(slot);
            }
        }
        return available;
    }

    public static Map<String, List<String>> normalizeExceptions(
            Map<String, List<String>> exceptions) {
        Map<String, List<String>> normalized = new LinkedHashMap<>();
        if (exceptions == null) {
            return normalized;
        }
        for (Map.Entry<String, List<String>> entry : exceptions.entrySet()) {
            String key = entry.getKey() != null ? entry.getKey().trim() : "";
            if (key.isEmpty()) {
                continue;
            }
            Set<String> uniqueSlots = new LinkedHashSet<>();
            if (entry.getValue() != null) {
                for (String slot : entry.getValue()) {
                    String normalizedSlot = normalizeSlot(slot);
                    if (!normalizedSlot.isEmpty()) {
                        uniqueSlots.add(normalizedSlot);
                    }
                }
            }
            if (!uniqueSlots.isEmpty()) {
                normalized.put(key, new ArrayList<>(uniqueSlots));
            }
        }
        return normalized;
    }

    public static String dateKey(Calendar calendar) {
        if (calendar == null) {
            return "";
        }
        synchronized (DATE_KEY_FORMAT) {
            return DATE_KEY_FORMAT.format(calendar.getTime());
        }
    }

    public static String dayKey(Calendar calendar) {
        if (calendar == null) {
            return "";
        }
        String day = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.US);
        return normalizeDay(day);
    }

    public static Calendar buildStart(Calendar date, String slot) {
        if (date == null) {
            return null;
        }
        String normalizedSlot = normalizeSlot(slot);
        if (normalizedSlot.isEmpty()) {
            return null;
        }
        Date parsed = parseSlot(normalizedSlot);
        if (parsed == null) {
            return null;
        }
        Calendar time = Calendar.getInstance();
        time.setTime(parsed);
        Calendar start = (Calendar) date.clone();
        start.set(Calendar.HOUR_OF_DAY, time.get(Calendar.HOUR_OF_DAY));
        start.set(Calendar.MINUTE, time.get(Calendar.MINUTE));
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        return start;
    }

    public static String normalizeDay(String day) {
        if (day == null) {
            return "";
        }
        String trimmed = day.trim().toLowerCase(Locale.US);
        if (trimmed.isEmpty()) {
            return "";
        }
        if (trimmed.startsWith("mon")) return "Mon";
        if (trimmed.startsWith("tue")) return "Tue";
        if (trimmed.startsWith("wed")) return "Wed";
        if (trimmed.startsWith("thu")) return "Thu";
        if (trimmed.startsWith("fri")) return "Fri";
        if (trimmed.startsWith("sat")) return "Sat";
        if (trimmed.startsWith("sun")) return "Sun";
        return "";
    }

    public static String normalizeSlot(String slot) {
        if (slot == null) {
            return "";
        }
        String trimmed = slot.trim().replaceAll("\\s+", " ").toUpperCase(Locale.US);
        Date parsed = parseSlot(trimmed);
        if (parsed == null) {
            return slot.trim().replaceAll("\\s+", " ");
        }
        synchronized (SLOT_FORMAT) {
            return SLOT_FORMAT.format(parsed);
        }
    }

    private static Date parseSlot(String slot) {
        if (slot == null || slot.trim().isEmpty()) {
            return null;
        }
        for (String pattern : SLOT_PARSE_PATTERNS) {
            try {
                SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
                format.setLenient(false);
                return format.parse(slot.trim());
            } catch (ParseException ignored) {
                // Try next supported display format.
            }
        }
        return null;
    }

    private static boolean hasConflict(Calendar proposedStart,
                                       int durationMinutes,
                                       List<Session> sessions) {
        if (proposedStart == null || sessions == null) {
            return false;
        }
        long startMs = proposedStart.getTimeInMillis();
        long endMs = startMs + Math.max(30, durationMinutes) * 60_000L;
        for (Session session : sessions) {
            if (session == null || session.getScheduledAt() == null || session.isCancelled()) {
                continue;
            }
            if (session.isCompleted()) {
                continue;
            }
            Timestamp scheduledAt = session.getScheduledAt();
            long existingStartMs = scheduledAt.toDate().getTime();
            Calendar proposedDay = Calendar.getInstance();
            proposedDay.setTimeInMillis(startMs);
            Calendar existingDay = Calendar.getInstance();
            existingDay.setTimeInMillis(existingStartMs);
            if (proposedDay.get(Calendar.YEAR) != existingDay.get(Calendar.YEAR)
                    || proposedDay.get(Calendar.DAY_OF_YEAR) != existingDay.get(Calendar.DAY_OF_YEAR)) {
                continue;
            }
            long existingEndMs = existingStartMs
                    + Math.max(30, session.getDurationMinutes()) * 60_000L;
            if (startMs < existingEndMs && endMs > existingStartMs) {
                return true;
            }
        }
        return false;
    }
}

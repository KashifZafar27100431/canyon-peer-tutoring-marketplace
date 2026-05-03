/*
 * Session.java
 *
 * Purpose: Represents a tutoring session between student and tutor
 * Layer:   Model
 * Pattern: POJO for Firestore
 *
 * User Stories: US-05, US-06
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;
import com.canyon.tutoring.util.FormatUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

/**
 * Session model representing a tutoring session document in Firestore.
 */
public class Session {
    /**
     * Holds the sessionId value.
     */
    private String sessionId;
    /**
     * Holds the studentId value.
     */
    private String studentId;
    /**
     * Holds the studentName value.
     */
    private String studentName;
    /**
     * Holds the studentFirstName value.
     */
    private String studentFirstName;
    /**
     * Holds the studentLastName value.
     */
    private String studentLastName;
    /**
     * Holds the studentPhotoUrl value.
     */
    private String studentPhotoUrl;
    /**
     * Holds the tutorId value.
     */
    private String tutorId;
    /**
     * Holds the tutorName value.
     */
    private String tutorName;
    /**
     * Holds the tutorFirstName value.
     */
    private String tutorFirstName;
    /**
     * Holds the tutorLastName value.
     */
    private String tutorLastName;
    /**
     * Holds the tutorPhotoUrl value.
     */
    private String tutorPhotoUrl;
    /**
     * Holds the parentId value.
     */
    private String parentId;
    /**
     * Holds the subject value.
     */
    private String subject;
    /**
     * Holds the notes value.
     */
    private String notes;
    /**
     * Holds the scheduledAt value.
     */
    private Timestamp scheduledAt;
    /**
     * Holds the durationMinutes value.
     */
    private int durationMinutes;
    /**
     * Holds the status value.
     */
    private String status;
    /**
     * Holds the hourlyRate value.
     */
    private double hourlyRate;
    /**
     * Holds the totalAmount value.
     */
    private double totalAmount;
    /**
     * Holds the paymentStatus value.
     */
    private String paymentStatus;
    /**
     * Holds the meetingLink value.
     */
    private String meetingLink;
    /**
     * Holds the tutorNotes value.
     */
    private String tutorNotes;
    /**
     * Holds the studentRating value.
     */
    private Double studentRating;
    /**
     * Holds the studentReview value.
     */
    private String studentReview;
    /**
     * Holds the cancelReason value.
     */
    private String cancelReason;
    /**
     * Holds the cancelledBy value.
     */
    private String cancelledBy;
    /**
     * Holds the isPaid value.
     */
    private boolean isPaid;
    /**
     * Holds the hasStudentReview value.
     */
    private boolean hasStudentReview;
    /**
     * Holds the paidAt value.
     */
    private Timestamp paidAt;
    /**
     * Holds the completedAt value.
     */
    private Timestamp completedAt;
    /**
     * Holds the createdAt value.
     */
    private Timestamp createdAt;
    /**
     * Holds the updatedAt value.
     */
    private Timestamp updatedAt;

    /** No-arg constructor required for Firestore deserialization. */
    public Session() {}

    /**
     * Returns the formatted date string for display.
     * @return formatted date like "Mon, Mar 17"
     */
    @Exclude
    public String getFormattedDate() {
        if (scheduledAt == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault());
        return sdf.format(scheduledAt.toDate());
    }

    /**
     * Returns short formatted date string for compact cards.
     *
     * @return formatted date like "Mon, Mar 17"
     */
    @Exclude
    public String getFormattedShortDate() {
        if (scheduledAt == null) return "";
        return new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(scheduledAt.toDate());
    }

    /**
     * Returns the formatted time string for display.
     * @return formatted time like "2:30 PM"
     */
    @Exclude
    public String getFormattedTime() {
        if (scheduledAt == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        return sdf.format(scheduledAt.toDate());
    }

    /**
     * Returns the calculated end time based on scheduled start and duration.
     *
     * @return formatted end time
     */
    @Exclude
    public String getFormattedEndTime() {
        if (scheduledAt == null) return "";
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduledAt.toDate());
        cal.add(Calendar.MINUTE, durationMinutes);
        return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.getTime());
    }

    /**
     * Returns the formatted date and time string.
     * @return combined date and time string
     */
    @Exclude
    public String getFormattedDateTime() {
        return getFormattedDate() + " at " + getFormattedTime();
    }

    /**
     * Returns a human-readable duration string.
     * @return duration like "30 min", "1 hour", "1.5 hours"
     */
    @Exclude
    public String getDurationString() {
        if (durationMinutes < 60) {
            return durationMinutes + " min";
        } else if (durationMinutes == 60) {
            return "1 hour";
        } else {
            double hours = durationMinutes / 60.0;
            if (hours == (int) hours) {
                return (int) hours + " hours";
            }
            return hours + " hours";
        }
    }

    /**
     * Checks if the session is in the future and has an active status.
     * @return true if the session is upcoming
     */
    @Exclude
    public boolean isUpcoming() {
        return isConfirmedAndPaid() && scheduledAt != null && scheduledAt.toDate().after(new Date());
    }

    /**
     * Returns true when the session is pending tutor response.
     *
     * @return true if status is pending
     */
    @Exclude
    public boolean isPending() {
        return "pending".equals(status);
    }

    /**
     * Returns true when the session is confirmed.
     *
     * @return true if status is confirmed
     */
    @Exclude
    public boolean isConfirmed() {
        return "confirmed".equals(status);
    }

    /**
     * Returns true when the session is completed.
     *
     * @return true if status is completed
     */
    @Exclude
    public boolean isCompleted() {
        return "completed".equals(status);
    }

    /**
     * Returns true when the session is cancelled.
     *
     * @return true if status is cancelled
     */
    @Exclude
    public boolean isCancelled() {
        return "cancelled".equals(status);
    }

    /**
     * Returns true when a session is confirmed and payment is complete.
     *
     * @return true if confirmed and paid
     */
    @Exclude
    public boolean isConfirmedAndPaid() {
        return isConfirmed() && isPaid;
    }

    /**
     * Returns true if the session is scheduled for today.
     *
     * @return true if session date is today
     */
    @Exclude
    public boolean isToday() {
        if (scheduledAt == null) return false;
        Calendar s = Calendar.getInstance();
        s.setTime(scheduledAt.toDate());
        Calendar t = Calendar.getInstance();
        return s.get(Calendar.YEAR) == t.get(Calendar.YEAR)
                && s.get(Calendar.DAY_OF_YEAR) == t.get(Calendar.DAY_OF_YEAR);
    }

    /**
     * Checks if the session can be cancelled.
     * @return true if the session can be cancelled
     */
    @Exclude
    public boolean isCancellable() {
        return "pending".equals(status) || "confirmed".equals(status);
    }

    /**
     * Returns the formatted total amount.
     * @return formatted price string
     */
    @Exclude
    public String getFormattedAmount() {
        return String.format(Locale.getDefault(), "$%.2f", totalAmount);
    }

    /**
     * Returns student initials for avatar rendering with safe fallbacks.
     *
     * @return one or two uppercase initials, or empty string when unavailable
     */
    @Exclude
    public String getStudentInitials() {
        String first = studentFirstName != null && !studentFirstName.trim().isEmpty()
                ? String.valueOf(studentFirstName.trim().charAt(0)).toUpperCase(Locale.getDefault())
                : "";
        String last = studentLastName != null && !studentLastName.trim().isEmpty()
                ? String.valueOf(studentLastName.trim().charAt(0)).toUpperCase(Locale.getDefault())
                : "";

        if (first.isEmpty() && last.isEmpty() && studentName != null && !studentName.trim().isEmpty()) {
            String[] parts = studentName.trim().split("\\s+");
            first = String.valueOf(parts[0].charAt(0)).toUpperCase(Locale.getDefault());
            if (parts.length > 1) {
                last = String.valueOf(parts[parts.length - 1].charAt(0)).toUpperCase(Locale.getDefault());
            }
        }
        String initials = (first + last).trim();
        return initials.isEmpty() ? "S" : initials;
    }

    /**
     * Returns student display name with fallback strategy.
     *
     * @return student full name or a safe default label
     */
    @Exclude
    public String getStudentDisplayName() {
        if (studentName != null && !studentName.trim().isEmpty()) {
            return studentName.trim();
        }
        String first = studentFirstName != null ? studentFirstName.trim() : "";
        String last = studentLastName != null ? studentLastName.trim() : "";
        String combined = (first + " " + last).trim();
        return combined.isEmpty() ? "Student" : combined;
    }

    /**
     * Returns tutor initials for avatar rendering with safe fallbacks.
     *
     * @return one or two uppercase initials, or empty string when unavailable
     */
    @Exclude
    public String getTutorInitials() {
        String first = tutorFirstName != null && !tutorFirstName.trim().isEmpty()
                ? String.valueOf(tutorFirstName.trim().charAt(0)).toUpperCase(Locale.getDefault())
                : "";
        String last = tutorLastName != null && !tutorLastName.trim().isEmpty()
                ? String.valueOf(tutorLastName.trim().charAt(0)).toUpperCase(Locale.getDefault())
                : "";

        if (first.isEmpty() && last.isEmpty() && tutorName != null && !tutorName.trim().isEmpty()) {
            String[] parts = tutorName.trim().split("\\s+");
            first = String.valueOf(parts[0].charAt(0)).toUpperCase(Locale.getDefault());
            if (parts.length > 1) {
                last = String.valueOf(parts[parts.length - 1].charAt(0)).toUpperCase(Locale.getDefault());
            }
        }
        return (first + last).trim();
    }

    /**
     * Returns tutor display name with fallback strategy.
     *
     * @return tutor full name or a safe default label
     */
    @Exclude
    public String getTutorDisplayName() {
        if (tutorName != null && !tutorName.trim().isEmpty()) {
            return tutorName.trim();
        }
        String first = tutorFirstName != null ? tutorFirstName.trim() : "";
        String last = tutorLastName != null ? tutorLastName.trim() : "";
        String combined = (first + " " + last).trim();
        return combined.isEmpty() ? "Tutor" : combined;
    }

    /**
     * Returns the formatted session time range.
     *
     * @return start-end time label
     */
    @Exclude
    public String getSessionTimeRange() {
        return getFormattedTime() + " – " + getFormattedEndTime();
    }

    /**
     * Returns a compact duration label.
     *
     * @return duration text
     */
    @Exclude
    public String getDurationLabel() {
        return FormatUtils.formatDuration(durationMinutes);
    }

    /**
     * Indicates whether this session is scheduled in the future.
     *
     * @return true if future session
     */
    @Exclude
    public boolean isFutureSession() {
        if (scheduledAt == null) {
            return false;
        }
        return scheduledAt.toDate().after(new Date());
    }

    @Override
    /**
     * Equals and returns the result.
     *
     * @param o the o value
     * @return the boolean value
     */
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Session session = (Session) o;
        return Objects.equals(sessionId, session.sessionId);
    }

    @Override
    /**
     * Hash code and returns the result.
     *
     * @return the int value
     */
    public int hashCode() {
        return Objects.hash(sessionId);
    }

    /** Returns the session's unique ID. */
    @PropertyName("sessionId")
    public String getSessionId() { return sessionId; }

    /**
     * Returns a stable identity key for list diffing.
     * Prefers the persisted sessionId and falls back to a deterministic composite key.
     *
     * @return non-null stable identity string
     */
    @Exclude
    public String getStableSessionIdentity() {
        if (sessionId != null && !sessionId.trim().isEmpty()) {
            return sessionId.trim();
        }

        String safeStudentId = studentId != null ? studentId.trim() : "";
        String safeTutorId = tutorId != null ? tutorId.trim() : "";
        String safeSubject = subject != null ? subject.trim() : "";
        long scheduledEpoch = scheduledAt != null ? scheduledAt.toDate().getTime() : 0L;
        long createdEpoch = createdAt != null ? createdAt.toDate().getTime() : 0L;

        return safeStudentId + "|"
                + safeTutorId + "|"
                + safeSubject + "|"
                + scheduledEpoch + "|"
                + durationMinutes + "|"
                + createdEpoch;
    }

    /** Sets the session's unique ID. */
    @PropertyName("sessionId")
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    /** Returns the student's user ID. */
    @PropertyName("studentId")
    public String getStudentId() { return studentId; }

    /** Sets the student's user ID. */
    @PropertyName("studentId")
    public void setStudentId(String studentId) { this.studentId = studentId; }

    /** Returns the student's display name. */
    @PropertyName("studentName")
    public String getStudentName() { return studentName; }

    /** Sets the student's display name. */
    @PropertyName("studentName")
    public void setStudentName(String studentName) { this.studentName = studentName; }

    /** Returns the student's first name. */
    @PropertyName("studentFirstName")
    public String getStudentFirstName() { return studentFirstName; }

    /** Sets the student's first name. */
    @PropertyName("studentFirstName")
    public void setStudentFirstName(String studentFirstName) { this.studentFirstName = studentFirstName; }

    /** Returns the student's last name. */
    @PropertyName("studentLastName")
    public String getStudentLastName() { return studentLastName; }

    /** Sets the student's last name. */
    @PropertyName("studentLastName")
    public void setStudentLastName(String studentLastName) { this.studentLastName = studentLastName; }

    /** Returns the student's photo URL. */
    @PropertyName("studentPhotoUrl")
    public String getStudentPhotoUrl() { return studentPhotoUrl; }

    /** Sets the student's photo URL. */
    @PropertyName("studentPhotoUrl")
    public void setStudentPhotoUrl(String studentPhotoUrl) { this.studentPhotoUrl = studentPhotoUrl; }

    /** Returns the tutor's user ID. */
    @PropertyName("tutorId")
    public String getTutorId() { return tutorId; }

    /** Sets the tutor's user ID. */
    @PropertyName("tutorId")
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }

    /** Returns the tutor's display name. */
    @PropertyName("tutorName")
    public String getTutorName() { return tutorName; }

    /** Sets the tutor's display name. */
    @PropertyName("tutorName")
    public void setTutorName(String tutorName) { this.tutorName = tutorName; }

    /** Returns the tutor's first name. */
    @PropertyName("tutorFirstName")
    public String getTutorFirstName() { return tutorFirstName; }

    /** Sets the tutor's first name. */
    @PropertyName("tutorFirstName")
    public void setTutorFirstName(String tutorFirstName) { this.tutorFirstName = tutorFirstName; }

    /** Returns the tutor's last name. */
    @PropertyName("tutorLastName")
    public String getTutorLastName() { return tutorLastName; }

    /** Sets the tutor's last name. */
    @PropertyName("tutorLastName")
    public void setTutorLastName(String tutorLastName) { this.tutorLastName = tutorLastName; }

    /** Returns the tutor's photo URL. */
    @PropertyName("tutorPhotoUrl")
    public String getTutorPhotoUrl() { return tutorPhotoUrl; }

    /** Sets the tutor's photo URL. */
    @PropertyName("tutorPhotoUrl")
    public void setTutorPhotoUrl(String tutorPhotoUrl) { this.tutorPhotoUrl = tutorPhotoUrl; }

    /** Returns the parent's user ID, if applicable. */
    @PropertyName("parentId")
    public String getParentId() { return parentId; }

    /** Sets the parent's user ID. */
    @PropertyName("parentId")
    public void setParentId(String parentId) { this.parentId = parentId; }

    /** Returns the session subject. */
    @PropertyName("subject")
    public String getSubject() { return subject; }

    /** Sets the session subject. */
    @PropertyName("subject")
    public void setSubject(String subject) { this.subject = subject; }

    /** Returns the session notes. */
    @PropertyName("notes")
    public String getNotes() { return notes; }

    /** Sets the session notes. */
    @PropertyName("notes")
    public void setNotes(String notes) { this.notes = notes; }

    /** Returns the scheduled date and time. */
    @PropertyName("scheduledAt")
    public Timestamp getScheduledAt() { return scheduledAt; }

    /** Sets the scheduled date and time. */
    @PropertyName("scheduledAt")
    public void setScheduledAt(Timestamp scheduledAt) { this.scheduledAt = scheduledAt; }

    /** Returns the session duration in minutes. */
    @PropertyName("durationMinutes")
    public int getDurationMinutes() { return durationMinutes; }

    /** Sets the session duration in minutes. */
    @PropertyName("durationMinutes")
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    /** Returns the session status. */
    @PropertyName("status")
    public String getStatus() { return status; }

    /** Sets the session status. */
    @PropertyName("status")
    public void setStatus(String status) { this.status = status; }

    /** Returns the hourly rate for this session. */
    @PropertyName("hourlyRate")
    public double getHourlyRate() { return hourlyRate; }

    /** Sets the hourly rate for this session. */
    @PropertyName("hourlyRate")
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    /** Returns the total amount charged. */
    @PropertyName("totalCost")
    public double getTotalAmount() { return totalAmount; }

    /** Sets the total amount charged. */
    @PropertyName("totalCost")
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    /** Returns canonical total amount field mapping. */
    @PropertyName("totalAmount")
    public double getCanonicalTotalAmount() { return totalAmount; }

    /** Sets canonical total amount field mapping. */
    @PropertyName("totalAmount")
    public void setCanonicalTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    /** Returns the legacy-mapped total cost field used by seeded data. */
    @Exclude
    public double getTotalCost() { return totalAmount; }

    /** Sets the legacy-mapped total cost field used by seeded data. */
    @Exclude
    public void setTotalCost(double totalCost) { this.totalAmount = totalCost; }

    /** Returns the payment status. */
    @PropertyName("paymentStatus")
    public String getPaymentStatus() { return paymentStatus; }

    /** Sets the payment status. */
    @PropertyName("paymentStatus")
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    /** Returns the meeting link. */
    @PropertyName("meetingLink")
    public String getMeetingLink() { return meetingLink; }

    /** Sets the meeting link. */
    @PropertyName("meetingLink")
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }

    /** Returns the tutor's notes for the session. */
    @PropertyName("tutorNotes")
    public String getTutorNotes() { return tutorNotes; }

    /** Sets the tutor's notes for the session. */
    @PropertyName("tutorNotes")
    public void setTutorNotes(String tutorNotes) { this.tutorNotes = tutorNotes; }

    /** Returns the student's rating for the session. */
    @PropertyName("studentRating")
    public Double getStudentRating() { return studentRating; }

    /** Sets the student's rating for the session. */
    @PropertyName("studentRating")
    public void setStudentRating(Double studentRating) { this.studentRating = studentRating; }

    /** Returns the student's review text. */
    @PropertyName("studentReview")
    public String getStudentReview() { return studentReview; }

    /** Sets the student's review text. */
    @PropertyName("studentReview")
    public void setStudentReview(String studentReview) { this.studentReview = studentReview; }

    /** Returns the cancellation reason. */
    @PropertyName("cancelReason")
    public String getCancelReason() { return cancelReason; }

    /** Sets the cancellation reason. */
    @PropertyName("cancelReason")
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }

    /** Returns the cancellation reason mapped from legacy field name. */
    @PropertyName("cancellationReason")
    public String getCancellationReason() { return cancelReason; }

    /** Sets the cancellation reason mapped from legacy field name. */
    @PropertyName("cancellationReason")
    public void setCancellationReason(String cancellationReason) { this.cancelReason = cancellationReason; }

    /** Returns the ID of the user who cancelled. */
    @PropertyName("cancelledBy")
    public String getCancelledBy() { return cancelledBy; }

    /** Sets the ID of the user who cancelled. */
    @PropertyName("cancelledBy")
    public void setCancelledBy(String cancelledBy) { this.cancelledBy = cancelledBy; }

    /** Returns whether this session has been paid for. */
    @PropertyName("isPaid")
    public boolean isPaid() { return isPaid; }

    /** Sets whether this session has been paid for. */
    @PropertyName("isPaid")
    public void setPaid(boolean paid) { isPaid = paid; }

    /** Returns whether student review has been submitted for this session. */
    @PropertyName("hasStudentReview")
    public boolean isHasStudentReview() { return hasStudentReview; }

    /** Returns whether student review has been submitted for this session. */
    @Exclude
    public boolean hasStudentReview() { return hasStudentReview; }

    /** Sets whether student review has been submitted for this session. */
    @PropertyName("hasStudentReview")
    public void setHasStudentReview(boolean hasStudentReview) { this.hasStudentReview = hasStudentReview; }

    /** Returns the timestamp when payment was made. */
    @PropertyName("paidAt")
    public Timestamp getPaidAt() { return paidAt; }

    /** Sets the timestamp when payment was made. */
    @PropertyName("paidAt")
    public void setPaidAt(Timestamp paidAt) { this.paidAt = paidAt; }

    /** Returns the timestamp when the session was completed. */
    @PropertyName("completedAt")
    public Timestamp getCompletedAt() { return completedAt; }

    /** Sets the timestamp when the session was completed. */
    @PropertyName("completedAt")
    public void setCompletedAt(Timestamp completedAt) { this.completedAt = completedAt; }

    /** Returns the session creation timestamp. */
    @PropertyName("createdAt")
    public Timestamp getCreatedAt() { return createdAt; }

    /** Sets the session creation timestamp. */
    @PropertyName("createdAt")
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    /** Returns the last update timestamp. */
    @PropertyName("updatedAt")
    public Timestamp getUpdatedAt() { return updatedAt; }

    /** Sets the last update timestamp. */
    @PropertyName("updatedAt")
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}

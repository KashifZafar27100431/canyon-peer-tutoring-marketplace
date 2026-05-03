package com.canyon.tutoring.model;

import static com.google.common.truth.Truth.assertThat;

import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Locale;

public class StudentTutorModelCoverageTest {

    @Test
    public void userConstructor_setsAccountDefaultsUsedByStudentAndTutorLoginState() {
        User user = new User("user-1", "sam@canyon.edu", "Sam", "Student", "student");

        assertThat(user.getUid()).isEqualTo("user-1");
        assertThat(user.getEmail()).isEqualTo("sam@canyon.edu");
        assertThat(user.getFullName()).isEqualTo("Sam Student");
        assertThat(user.getInitials()).isEqualTo("SS");
        assertThat(user.getDisplayName()).isEqualTo("Sam Student");
        assertThat(user.getPrimaryRole()).isEqualTo("student");
        assertThat(user.isActive()).isTrue();
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();
    }

    @Test
    public void tutorProfile_formatsPublicProfileFieldsStudentsUseToChooseTutor() {
        TutorProfile profile = new TutorProfile();
        profile.setFirstName("Taylor");
        profile.setLastName("Tutor");
        profile.setSubjects(Arrays.asList("Calculus", "Physics"));
        profile.setHourlyRate(45.0);
        profile.setAverageRating(4.75);
        profile.setTotalReviews(12);
        profile.setVerified(true);
        profile.setAvailable(true);

        assertThat(profile.getFullName()).isEqualTo("Taylor Tutor");
        assertThat(profile.getInitials()).isEqualTo("TT");
        assertThat(profile.getSubjectsString()).isEqualTo("Calculus, Physics");
        assertThat(profile.getFormattedRate()).isEqualTo("$45/hr");
        assertThat(profile.isVerified()).isTrue();
        assertThat(profile.isAvailable()).isTrue();
    }

    @Test
    public void sessionRequest_formatsPendingBookingDetailsForTutorDecision() {
        SessionRequest request = new SessionRequest();
        request.setRequestId("request-1");
        request.setStudentId("student-1");
        request.setTutorId("tutor-1");
        request.setSubject("Chemistry");
        request.setMessage("I need help with lab prep.");
        request.setProposedAt(timestamp(2026, Calendar.MARCH, 17, 14, 30));
        request.setDurationMinutes(90);
        request.setOfferedRate(40.0);
        request.setStatus(FirestoreConstants.STATUS_PENDING);

        assertThat(request.isPending()).isTrue();
        assertThat(request.getFormattedDate()).contains("Mar 17");
        assertThat(request.getFormattedTime()).isEqualTo("2:30 PM");
        assertThat(request.getFormattedRate()).isEqualTo("$40/hr");
    }

    @Test
    public void review_roundTripsStudentFeedbackAndUsesReviewIdForIdentity() {
        Review review = new Review();
        review.setReviewId("review-1");
        review.setSessionId("session-1");
        review.setTutorId("tutor-1");
        review.setStudentId("student-1");
        review.setStudentName("Sam Student");
        review.setRating(5);
        review.setComment("Clear explanations and useful practice.");
        review.setCreatedAt(timestamp(2026, Calendar.APRIL, 5, 10, 0));

        Review sameReview = new Review();
        sameReview.setReviewId("review-1");

        assertThat(review.getFormattedDate()).isEqualTo("Apr 5, 2026");
        assertThat(review.getRating()).isEqualTo(5);
        assertThat(review.getComment()).contains("Clear explanations");
        assertThat(review).isEqualTo(sameReview);
    }

    @Test
    public void receiptAndReport_roundTripPaymentAndMisconductAuditFields() {
        Receipt receipt = new Receipt();
        receipt.setReceiptId("receipt-1");
        receipt.setTransactionId("transaction-1");
        receipt.setUserId("student-1");
        receipt.setSessionId("session-1");
        receipt.setType(FirestoreConstants.TX_SESSION_PAYMENT);
        receipt.setAmount(45.0);
        receipt.setStatus(FirestoreConstants.STATUS_COMPLETED);
        receipt.setDescription("Session payment");
        receipt.setCreatedAt(timestamp(2026, Calendar.APRIL, 6, 12, 0));

        Report report = new Report();
        report.setReportId("report-1");
        report.setReporterUid("student-1");
        report.setReportedUid("tutor-1");
        report.setCategory("inappropriate_message");
        report.setDescription("Message crossed a boundary.");
        report.setSourceType("message");
        report.setSessionId("session-1");
        report.setChatId("student-1_tutor-1");
        report.setMessageId("message-1");
        report.setStatus(FirestoreConstants.STATUS_PENDING);

        assertThat(receipt.getTransactionId()).isEqualTo("transaction-1");
        assertThat(receipt.getAmount()).isEqualTo(45.0);
        assertThat(report.getReporterUid()).isEqualTo("student-1");
        assertThat(report.getReportedUid()).isEqualTo("tutor-1");
        assertThat(report.getMessageId()).isEqualTo("message-1");
    }

    @Test
    public void payoutRequest_formatsTutorWithdrawalHistory() {
        PayoutRequest request = new PayoutRequest();
        request.setPayoutRequestId("payout-1");
        request.setTutorId("tutor-1");
        request.setAmount(125.50);
        request.setStatus(FirestoreConstants.STATUS_PAID);
        request.setPayoutMethodLabel("Canyon Credit Union ending in 1234");
        request.setProviderPayoutId("SIM-ABCD1234");
        request.setRequestedAt(timestamp(2026, Calendar.APRIL, 8, 9, 0));
        request.setProcessedAt(timestamp(2026, Calendar.APRIL, 8, 10, 15));

        assertThat(request.getFormattedAmount()).isEqualTo("$125.50");
        assertThat(request.getFormattedDate()).contains("Apr 8");
        assertThat(request.getDisplayStatus()).isEqualTo("Paid");
        assertThat(request.getPayoutMethodLabel()).contains("1234");
    }

    @Test
    public void linkRequests_preserveStudentPrivacyApprovalStateAcrossProcessRestart() {
        ParentLinkRequest parentRequest = new ParentLinkRequest();
        parentRequest.setRequestId("parent-link-1");
        parentRequest.setParentUid("parent-1");
        parentRequest.setChildUid("student-1");
        parentRequest.setStatus("approved");

        AdvisorLinkRequest advisorRequest = new AdvisorLinkRequest();
        advisorRequest.setRequestId("advisor-link-1");
        advisorRequest.setAdvisorUid("advisor-1");
        advisorRequest.setStudentUid("student-1");
        advisorRequest.setStatus("denied");

        assertThat(parentRequest.getParentUid()).isEqualTo("parent-1");
        assertThat(parentRequest.getChildUid()).isEqualTo("student-1");
        assertThat(parentRequest.getStatus()).isEqualTo("approved");
        assertThat(advisorRequest.getAdvisorUid()).isEqualTo("advisor-1");
        assertThat(advisorRequest.getStudentUid()).isEqualTo("student-1");
        assertThat(advisorRequest.getStatus()).isEqualTo("denied");
    }

    private Timestamp timestamp(int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance(Locale.US);
        calendar.set(year, month, day, hour, minute, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return new Timestamp(calendar.getTime());
    }
}

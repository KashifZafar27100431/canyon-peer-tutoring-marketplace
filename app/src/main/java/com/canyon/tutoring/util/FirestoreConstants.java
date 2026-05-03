/*
 * FirestoreConstants.java
 *
 * Purpose: Central repository for all Firestore collection names and field constants
 * Layer:   Util
 * Pattern: Constants
 *
 * User Stories: US-01 through US-20
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

/**
 * Defines all Firestore collection names, field keys, status values,
 * role identifiers, and transaction types used throughout the app.
 */
public final class FirestoreConstants {

    /**
     * Creates a new FirestoreConstants instance.
     */
    private FirestoreConstants() {
        // Prevent instantiation
    }

    // ── Collections ──────────────────────────────────────────────────────
    /** Users collection. */
    /**
     * Holds the USERS value.
     */
    public static final String USERS = "users";
    /** Tutor profiles collection. */
    /**
     * Holds the TUTOR_PROFILES value.
     */
    public static final String TUTOR_PROFILES = "tutorProfiles";
    /** Sessions collection. */
    /**
     * Holds the SESSIONS value.
     */
    public static final String SESSIONS = "sessions";
    /** Chats collection. */
    /**
     * Holds the CHATS value.
     */
    public static final String CHATS = "chats";
    /** Messages sub-collection. */
    /**
     * Holds the MESSAGES value.
     */
    public static final String MESSAGES = "messages";
    /** Reviews collection. */
    /**
     * Holds the REVIEWS value.
     */
    public static final String REVIEWS = "reviews";
    /** Transactions collection. */
    /**
     * Holds the TRANSACTIONS value.
     */
    public static final String TRANSACTIONS = "transactions";
    /** Session requests collection. */
    /**
     * Holds the SESSION_REQUESTS value.
     */
    public static final String SESSION_REQUESTS = "sessionRequests";
    /** Conversations collection. */
    /**
     * Holds the CONVERSATIONS value.
     */
    public static final String CONVERSATIONS = "conversations";
    /** Notifications collection. */
    /**
     * Holds the NOTIFICATIONS value.
     */
    public static final String NOTIFICATIONS = "notifications";
    /** Children collection. */
    /**
     * Holds the CHILDREN value.
     */
    public static final String CHILDREN = "children";
    /** Parents sub-collection. */
    public static final String PARENTS = "parents";
    /** Parent-child link requests collection. */
    public static final String PARENT_LINK_REQUESTS = "parentLinkRequests";
    /** Advisor-student link requests collection. */
    public static final String ADVISOR_LINK_REQUESTS = "advisorLinkRequests";
    /** Accepted advisor-student links collection. */
    public static final String ADVISOR_STUDENT_LINKS = "advisorStudentLinks";
    /** Receipts collection. */
    public static final String RECEIPTS = "receipts";
    /** Reports collection. */
    public static final String REPORTS = "reports";
    /** Slot locks collection for tutor booking conflict prevention. */
    public static final String SLOT_LOCKS = "slotLocks";
    /** Payout request collection for simulated tutor withdrawals. */
    public static final String PAYOUT_REQUESTS = "payoutRequests";

    // ── Field Constants ──────────────────────────────────────────────────
    /** User ID field. */
    /**
     * Holds the FIELD_UID value.
     */
    public static final String FIELD_UID = "uid";
    /** Email field. */
    /**
     * Holds the FIELD_EMAIL value.
     */
    public static final String FIELD_EMAIL = "email";
    /** Primary role field. */
    /**
     * Holds the FIELD_PRIMARY_ROLE value.
     */
    public static final String FIELD_PRIMARY_ROLE = "primaryRole";
    /** First name field. */
    /**
     * Holds the FIELD_FIRST_NAME value.
     */
    public static final String FIELD_FIRST_NAME = "firstName";
    /** Last name field. */
    /**
     * Holds the FIELD_LAST_NAME value.
     */
    public static final String FIELD_LAST_NAME = "lastName";
    /** Display name field. */
    /**
     * Holds the FIELD_DISPLAY_NAME value.
     */
    public static final String FIELD_DISPLAY_NAME = "displayName";
    /** Photo URL field. */
    /**
     * Holds the FIELD_PHOTO_URL value.
     */
    public static final String FIELD_PHOTO_URL = "photoUrl";
    /** Active status field. */
    /**
     * Holds the FIELD_IS_ACTIVE value.
     */
    public static final String FIELD_IS_ACTIVE = "isActive";
    /** Tutor ID field. */
    /**
     * Holds the FIELD_TUTOR_ID value.
     */
    public static final String FIELD_TUTOR_ID = "tutorId";
    /** User ID reference field. */
    /**
     * Holds the FIELD_USER_ID value.
     */
    public static final String FIELD_USER_ID = "userId";
    /** Verified status field. */
    /**
     * Holds the FIELD_IS_VERIFIED value.
     */
    public static final String FIELD_IS_VERIFIED = "isVerified";
    /** Available status field. */
    /**
     * Holds the FIELD_IS_AVAILABLE value.
     */
    public static final String FIELD_IS_AVAILABLE = "isAvailable";
    /** Subjects field. */
    /**
     * Holds the FIELD_SUBJECTS value.
     */
    public static final String FIELD_SUBJECTS = "subjects";
    /** Hourly rate field. */
    /**
     * Holds the FIELD_HOURLY_RATE value.
     */
    public static final String FIELD_HOURLY_RATE = "hourlyRate";
    /** Average rating field. */
    /**
     * Holds the FIELD_AVERAGE_RATING value.
     */
    public static final String FIELD_AVERAGE_RATING = "averageRating";
    /** Total reviews field. */
    /**
     * Holds the FIELD_TOTAL_REVIEWS value.
     */
    public static final String FIELD_TOTAL_REVIEWS = "totalReviews";
    /** Total sessions field. */
    /**
     * Holds the FIELD_TOTAL_SESSIONS value.
     */
    public static final String FIELD_TOTAL_SESSIONS = "totalSessions";
    /** Student ID field. */
    /**
     * Holds the FIELD_STUDENT_ID value.
     */
    public static final String FIELD_STUDENT_ID = "studentId";
    /** Status field. */
    /**
     * Holds the FIELD_STATUS value.
     */
    public static final String FIELD_STATUS = "status";
    /** Scheduled at field. */
    /**
     * Holds the FIELD_SCHEDULED_AT value.
     */
    public static final String FIELD_SCHEDULED_AT = "scheduledAt";
    /** Created at field. */
    /**
     * Holds the FIELD_CREATED_AT value.
     */
    public static final String FIELD_CREATED_AT = "createdAt";
    /** Updated at field. */
    /**
     * Holds the FIELD_UPDATED_AT value.
     */
    public static final String FIELD_UPDATED_AT = "updatedAt";
    /** Participants field. */
    /**
     * Holds the FIELD_PARTICIPANTS value.
     */
    public static final String FIELD_PARTICIPANTS = "participants";
    /** Last message at field. */
    /**
     * Holds the FIELD_LAST_MESSAGE_AT value.
     */
    public static final String FIELD_LAST_MESSAGE_AT = "lastMessageAt";
    /** Last message field. */
    /**
     * Holds the FIELD_LAST_MESSAGE value.
     */
    public static final String FIELD_LAST_MESSAGE = "lastMessage";
    /** Last message by field. */
    /**
     * Holds the FIELD_LAST_MESSAGE_BY value.
     */
    public static final String FIELD_LAST_MESSAGE_BY = "lastMessageBy";
    /** Unread count field. */
    /**
     * Holds the FIELD_UNREAD_COUNT value.
     */
    public static final String FIELD_UNREAD_COUNT = "unreadCount";
    /** Sender ID field. */
    /**
     * Holds the FIELD_SENDER_ID value.
     */
    public static final String FIELD_SENDER_ID = "senderId";
    /** Sent at field. */
    /**
     * Holds the FIELD_SENT_AT value.
     */
    public static final String FIELD_SENT_AT = "sentAt";
    /** Is read field. */
    /**
     * Holds the FIELD_IS_READ value.
     */
    public static final String FIELD_IS_READ = "isRead";
    /** Rating field. */
    /**
     * Holds the FIELD_RATING value.
     */
    public static final String FIELD_RATING = "rating";
    /** Total earnings field. */
    /**
     * Holds the FIELD_TOTAL_EARNINGS value.
     */
    public static final String FIELD_TOTAL_EARNINGS = "totalEarnings";
    /** Amount field. */
    /**
     * Holds the FIELD_AMOUNT value.
     */
    public static final String FIELD_AMOUNT = "amount";
    /** Type field. */
    /**
     * Holds the FIELD_TYPE value.
     */
    public static final String FIELD_TYPE = "type";
    /** Session ID field. */
    /**
     * Holds the FIELD_SESSION_ID value.
     */
    public static final String FIELD_SESSION_ID = "sessionId";
    /** Transaction ID field. */
    public static final String FIELD_TRANSACTION_ID = "transactionId";
    /** Parent UID field. */
    public static final String FIELD_PARENT_UID = "parentUid";
    /** Parent name field. */
    public static final String FIELD_PARENT_NAME = "parentName";
    /** Parent email field. */
    public static final String FIELD_PARENT_EMAIL = "parentEmail";
    /** Advisor UID field. */
    public static final String FIELD_ADVISOR_UID = "advisorUid";
    /** Advisor name field. */
    public static final String FIELD_ADVISOR_NAME = "advisorName";
    /** Advisor email field. */
    public static final String FIELD_ADVISOR_EMAIL = "advisorEmail";
    /** Child UID field. */
    public static final String FIELD_CHILD_UID = "childUid";
    /** Child name field. */
    public static final String FIELD_CHILD_NAME = "childName";
    /** Child email field. */
    public static final String FIELD_CHILD_EMAIL = "childEmail";
    /** Reporter user ID field. */
    public static final String FIELD_REPORTER_UID = "reporterUid";
    /** Reported user ID field. */
    public static final String FIELD_REPORTED_UID = "reportedUid";
    /** Report category field. */
    public static final String FIELD_CATEGORY = "category";
    /** Report description field. */
    public static final String FIELD_DESCRIPTION = "description";
    /** Availability field. */
    public static final String FIELD_AVAILABILITY = "availability";
    /** Availability exceptions field. */
    public static final String FIELD_AVAILABILITY_EXCEPTIONS = "availabilityExceptions";
    /** Payment status field. */
    public static final String FIELD_PAYMENT_STATUS = "paymentStatus";
    /** Is paid field. */
    public static final String FIELD_IS_PAID = "isPaid";
    /** Paid at timestamp field. */
    public static final String FIELD_PAID_AT = "paidAt";
    /** Completed at timestamp field. */
    public static final String FIELD_COMPLETED_AT = "completedAt";
    /** Payout request ID field. */
    public static final String FIELD_PAYOUT_REQUEST_ID = "payoutRequestId";
    /** Payout method label field. */
    public static final String FIELD_PAYOUT_METHOD_LABEL = "payoutMethodLabel";
    /** Requested at timestamp field. */
    public static final String FIELD_REQUESTED_AT = "requestedAt";
    /** Processed at timestamp field. */
    public static final String FIELD_PROCESSED_AT = "processedAt";
    /** Failure reason field. */
    public static final String FIELD_FAILURE_REASON = "failureReason";
    /** Provider payout ID field for simulated payouts. */
    public static final String FIELD_PROVIDER_PAYOUT_ID = "providerPayoutId";

    // ── Status Values ────────────────────────────────────────────────────
    /** Pending status. */
    /**
     * Holds the STATUS_PENDING value.
     */
    public static final String STATUS_PENDING = "pending";
    /** Confirmed status. */
    /**
     * Holds the STATUS_CONFIRMED value.
     */
    public static final String STATUS_CONFIRMED = "confirmed";
    /** Active status. */
    /**
     * Holds the STATUS_ACTIVE value.
     */
    public static final String STATUS_ACTIVE = "active";
    /** Completed status. */
    /**
     * Holds the STATUS_COMPLETED value.
     */
    public static final String STATUS_COMPLETED = "completed";
    /** Cancelled status. */
    /**
     * Holds the STATUS_CANCELLED value.
     */
    public static final String STATUS_CANCELLED = "cancelled";
    /** Processing status. */
    public static final String STATUS_PROCESSING = "processing";
    /** Paid status for simulated payouts. */
    public static final String STATUS_PAID = "paid";
    /** Failed status. */
    public static final String STATUS_FAILED = "failed";

    // ── Payment Status Values ───────────────────────────────────────────
    /** Payment has not been made. */
    public static final String PAYMENT_UNPAID = "unpaid";
    /** Student funds are held until session completion. */
    public static final String PAYMENT_HELD = "held";
    /** Held funds were released to the tutor. */
    public static final String PAYMENT_RELEASED = "released";
    /** Funds were refunded to the student. */
    public static final String PAYMENT_REFUNDED = "refunded";

    // ── Roles ────────────────────────────────────────────────────────────
    /** Student role. */
    /**
     * Holds the ROLE_STUDENT value.
     */
    public static final String ROLE_STUDENT = "student";
    /** Tutor role. */
    /**
     * Holds the ROLE_TUTOR value.
     */
    public static final String ROLE_TUTOR = "tutor";
    /** Parent role. */
    /**
     * Holds the ROLE_PARENT value.
     */
    public static final String ROLE_PARENT = "parent";
    /** Admin role. */
    /**
     * Holds the ROLE_ADMIN value.
     */
    public static final String ROLE_ADMIN = "admin";
    /** Academic advisor role. */
    public static final String ROLE_ADVISOR = "advisor";

    // ── Transaction Types ────────────────────────────────────────────────
    /** Payment transaction type. */
    /**
     * Holds the TX_PAYMENT value.
     */
    public static final String TX_PAYMENT = "payment";
    /** Refund transaction type. */
    /**
     * Holds the TX_REFUND value.
     */
    public static final String TX_REFUND = "refund";
    /** Deposit transaction type. */
    /**
     * Holds the TX_DEPOSIT value.
     */
    public static final String TX_DEPOSIT = "deposit";
    /** Withdrawal transaction type. */
    /**
     * Holds the TX_WITHDRAWAL value.
     */
    public static final String TX_WITHDRAWAL = "withdrawal";
    /** Earnings transaction type. */
    /**
     * Holds the TX_EARNINGS value.
     */
    public static final String TX_EARNINGS = "earnings";
    /** Student payment for a session. */
    public static final String TX_SESSION_PAYMENT = "session_payment";
    /** Tutor pending earning before session completion. */
    public static final String TX_SESSION_EARNING_PENDING = "session_earning_pending";
    /** Tutor available earning after completion. */
    public static final String TX_SESSION_EARNING_AVAILABLE = "session_earning_available";
    /** Pending withdrawal transaction. */
    public static final String TX_WITHDRAWAL_PENDING = "withdrawal_pending";
    /** Completed withdrawal transaction. */
    public static final String TX_WITHDRAWAL_COMPLETED = "withdrawal_completed";
    /** Failed withdrawal transaction. */
    public static final String TX_WITHDRAWAL_FAILED = "withdrawal_failed";
}

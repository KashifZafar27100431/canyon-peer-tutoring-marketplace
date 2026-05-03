/*
 * DataSeeder.java
 *
 * Purpose: Seeds Firestore with demo tutor profiles and user docs for development and testing
 * Layer:   Util
 * Pattern: Utility
 *
 * User Stories: US-03, US-04, US-05
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Seeds Firestore with demo tutor profile data. Intended to be triggered
 * from the Admin Dashboard during development. Each tutor gets both a
 * tutorProfiles/{uid} document and a users/{uid} document.
 */
public final class DataSeeder {

    /**
     * Callback interface for seed completion.
     */
    public interface OnCompleteListener {
        /**
         * Called when the seeding operation finishes.
         *
         * @param success true if all data was written successfully
         * @param message a human-readable status message
         */
        void onComplete(boolean success, String message);
    }

    /**
     * Creates a new DataSeeder instance.
     */
    private DataSeeder() {
        // Prevent instantiation
    }

    /**
     * Seeds all demo data into Firestore using a WriteBatch for efficiency.
     * Creates 10 tutor profiles with both tutorProfiles and users documents.
     *
     * @param listener callback invoked when the operation completes
     */
    public static void seedAll(OnCompleteListener listener) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        WriteBatch batch = db.batch();
        Timestamp now = Timestamp.now();

        seedSarahJohnson(db, batch, now);
        seedMichaelChen(db, batch, now);
        seedEmilyRodriguez(db, batch, now);
        seedJamesWilson(db, batch, now);
        seedPriyaPatel(db, batch, now);
        seedDavidKim(db, batch, now);
        seedSofiaMartinez(db, batch, now);
        seedAlexThompson(db, batch, now);
        seedHannahLee(db, batch, now);
        seedCarlosRivera(db, batch, now);

        batch.commit()
                .addOnSuccessListener(aVoid -> seedSecondaryData(db, listener))
                .addOnFailureListener(e -> {
                    if (listener != null) {
                        listener.onComplete(false, "Failed to seed tutor data. Please try again.");
                    }
                });
    }

    /**
     * Seeds sessions, transactions, reviews, and conversations in a second batch.
     *
     * @param db       Firestore instance
     * @param listener callback invoked on completion
     */
    private static void seedSecondaryData(FirebaseFirestore db, OnCompleteListener listener) {
        WriteBatch batch = db.batch();
        Timestamp now = Timestamp.now();

        String studentId = "test_student_001";
        String[] tutorIds = {
                "tutor_sarah_johnson_001", "tutor_michael_chen_002",
                "tutor_emily_rodriguez_003", "tutor_james_wilson_004",
                "tutor_priya_patel_005"
        };
        String[] subjects = {"Math", "Computer Science", "English", "Chemistry", "Statistics"};
        String[] statuses = {"completed", "completed", "confirmed", "completed", "cancelled",
                "completed", "completed", "confirmed", "completed", "completed",
                "completed", "confirmed", "completed", "cancelled", "completed",
                "completed", "completed", "completed", "confirmed", "completed"};

        String[] sessionIds = new String[20];
        for (int i = 0; i < 20; i++) {
            sessionIds[i] = "session_demo_" + String.format("%03d", i + 1);
        }

        // Seed 20 sessions
        for (int i = 0; i < 20; i++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, i < 14 ? -(14 - i) : (i - 13));
            Date sessionDate = cal.getTime();

            Map<String, Object> session = new HashMap<>();
            session.put("sessionId", sessionIds[i]);
            session.put("studentId", studentId);
            session.put("tutorId", tutorIds[i % tutorIds.length]);
            session.put("subject", subjects[i % subjects.length]);
            session.put("scheduledAt", new Timestamp(sessionDate));
            session.put("durationMinutes", 60);
            session.put("status", statuses[i]);
            session.put("totalCost", 45.0 + (i % 5) * 10);
            session.put("notes", "Demo session " + (i + 1));
            session.put("createdAt", now);
            session.put("updatedAt", now);

            batch.set(db.collection(FirestoreConstants.SESSIONS).document(sessionIds[i]), session);
        }

        // Seed 15 reviews
        for (int i = 0; i < 15; i++) {
            String reviewId = "review_demo_" + String.format("%03d", i + 1);
            double[] ratings = {5.0, 4.0, 5.0, 4.5, 3.5, 5.0, 4.0, 4.5, 5.0, 4.0, 5.0, 4.5, 4.0, 5.0, 4.5};
            String[] comments = {
                "Excellent tutor! Very patient and knowledgeable.",
                "Good session, explained concepts clearly.",
                "Sarah is amazing! Highly recommend.",
                "Very helpful, will book again.",
                "Average session, could be more engaging.",
                "Michael is a fantastic CS tutor!",
                "Learned a lot about algorithms.",
                "Great experience overall.",
                "Top-notch tutor, very professional.",
                "Solid teaching style.",
                "Priya explains statistics so well!",
                "Really helped me understand the material.",
                "Good tutor, very responsive.",
                "Best tutoring session I've had!",
                "Will definitely book again."
            };

            Map<String, Object> review = new HashMap<>();
            review.put("reviewId", reviewId);
            review.put("sessionId", sessionIds[i]);
            review.put("tutorId", tutorIds[i % tutorIds.length]);
            review.put("studentId", studentId);
            review.put("rating", ratings[i]);
            review.put("comment", comments[i]);
            review.put("createdAt", now);

            batch.set(db.collection(FirestoreConstants.REVIEWS).document(reviewId), review);
        }

        // Seed 30 transactions
        for (int i = 0; i < 30; i++) {
            String txId = "transaction_demo_" + String.format("%03d", i + 1);
            boolean isPayment = i % 3 != 2;
            String type = i % 6 == 5 ? "deposit" : (isPayment ? "payment" : "refund");

            Map<String, Object> tx = new HashMap<>();
            tx.put("transactionId", txId);
            tx.put("userId", studentId);
            tx.put("type", type);
            tx.put("amount", type.equals("deposit") ? 100.0 : 45.0 + (i % 5) * 10);
            tx.put("description", type.equals("deposit") ? "Wallet top-up" :
                    (type.equals("refund") ? "Refund for cancelled session" : "Session payment"));
            tx.put("createdAt", now);

            batch.set(db.collection(FirestoreConstants.TRANSACTIONS).document(txId), tx);
        }

        // Seed 5 conversations
        for (int i = 0; i < 5; i++) {
            String convId = "conversation_demo_" + String.format("%03d", i + 1);
            String tutorId = tutorIds[i % tutorIds.length];

            Map<String, Object> conv = new HashMap<>();
            conv.put("conversationId", convId);
            conv.put("participantIds", Arrays.asList(studentId, tutorId));
            conv.put("lastMessage", "See you at the next session!");
            conv.put("lastMessageAt", now);
            conv.put("createdAt", now);

            batch.set(db.collection(FirestoreConstants.CONVERSATIONS).document(convId), conv);

            // Add 2 messages per conversation
            for (int j = 0; j < 2; j++) {
                String msgId = "msg_" + convId + "_" + j;
                Map<String, Object> msg = new HashMap<>();
                msg.put("messageId", msgId);
                msg.put("senderId", j == 0 ? studentId : tutorId);
                msg.put("content", j == 0 ? "Hi, I need help with " + subjects[i % subjects.length]
                        : "Sure, let's set up a session!");
                msg.put("sentAt", now);
                msg.put("isRead", true);

                batch.set(db.collection(FirestoreConstants.CONVERSATIONS)
                        .document(convId).collection("messages").document(msgId), msg);
            }
        }

        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) {
                        listener.onComplete(true,
                                "Successfully seeded 10 tutors, 20 sessions, 30 transactions, 15 reviews, 5 conversations.");
                    }
                })
                .addOnFailureListener(e -> {
                    if (listener != null) {
                        listener.onComplete(false, "Tutors seeded but secondary data failed. Please retry.");
                    }
                });
    }

    // ── Individual tutor seed helpers ─────────────────────────────────────

    /**
     * Performs seed sarah johnson.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedSarahJohnson(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_sarah_johnson_001";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "Sarah", "Johnson",
                        Arrays.asList("Math", "Physics"), 45.0, 4.8, 127,
                        "Experienced math tutor with a passion for making complex concepts accessible.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "Sarah", "Johnson",
                        "sarah.johnson@canyon.edu", now));
    }

    /**
     * Performs seed michael chen.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedMichaelChen(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_michael_chen_002";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "Michael", "Chen",
                        Arrays.asList("Computer Science", "Java"), 60.0, 4.9, 203,
                        "Software engineer turned educator specializing in programming fundamentals.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "Michael", "Chen",
                        "michael.chen@canyon.edu", now));
    }

    /**
     * Performs seed emily rodriguez.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedEmilyRodriguez(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_emily_rodriguez_003";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "Emily", "Rodriguez",
                        Arrays.asList("English", "Literature"), 35.0, 4.7, 89,
                        "Published author and English literature enthusiast.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "Emily", "Rodriguez",
                        "emily.rodriguez@canyon.edu", now));
    }

    /**
     * Performs seed james wilson.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedJamesWilson(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_james_wilson_004";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "James", "Wilson",
                        Arrays.asList("Chemistry", "Biology"), 50.0, 4.6, 74,
                        "Chemistry researcher with a knack for breaking down difficult topics.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "James", "Wilson",
                        "james.wilson@canyon.edu", now));
    }

    /**
     * Performs seed priya patel.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedPriyaPatel(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_priya_patel_005";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "Priya", "Patel",
                        Arrays.asList("Mathematics", "Statistics"), 55.0, 4.9, 156,
                        "Mathematics lecturer dedicated to student success and analytical thinking.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "Priya", "Patel",
                        "priya.patel@canyon.edu", now));
    }

    /**
     * Performs seed david kim.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedDavidKim(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_david_kim_006";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "David", "Kim",
                        Arrays.asList("Spanish", "French"), 40.0, 4.8, 112,
                        "Multilingual language instructor with immersive teaching methods.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "David", "Kim",
                        "david.kim@canyon.edu", now));
    }

    /**
     * Performs seed sofia martinez.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedSofiaMartinez(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_sofia_martinez_007";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "Sofia", "Martinez",
                        Arrays.asList("History", "Social Studies"), 38.0, 4.5, 63,
                        "History enthusiast with a talent for bringing the past to life.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "Sofia", "Martinez",
                        "sofia.martinez@canyon.edu", now));
    }

    /**
     * Performs seed alex thompson.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedAlexThompson(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_alex_thompson_008";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "Alex", "Thompson",
                        Arrays.asList("Physics", "Engineering"), 65.0, 4.7, 94,
                        "Former aerospace engineer with a passion for applied physics.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "Alex", "Thompson",
                        "alex.thompson@canyon.edu", now));
    }

    /**
     * Performs seed hannah lee.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedHannahLee(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_hannah_lee_009";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "Hannah", "Lee",
                        Arrays.asList("Music Theory", "Piano"), 45.0, 4.9, 187,
                        "Classically trained pianist and music theory expert.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "Hannah", "Lee",
                        "hannah.lee@canyon.edu", now));
    }

    /**
     * Performs seed carlos rivera.
     * @param db the db value
     * @param batch the batch value
     * @param now the now value
     */
    private static void seedCarlosRivera(FirebaseFirestore db, WriteBatch batch, Timestamp now) {
        String uid = "tutor_carlos_rivera_010";
        batch.set(db.collection(FirestoreConstants.TUTOR_PROFILES).document(uid),
                buildTutorProfile(uid, "Carlos", "Rivera",
                        Arrays.asList("SAT Prep", "Math"), 70.0, 4.8, 231,
                        "SAT prep specialist with a 99th percentile score and 5 years of coaching.",
                        now));
        batch.set(db.collection(FirestoreConstants.USERS).document(uid),
                buildUserDoc(uid, "Carlos", "Rivera",
                        "carlos.rivera@canyon.edu", now));
    }

    // ── Document builders ─────────────────────────────────────────────────

    /**
     * Builds a tutorProfiles document map with all required fields.
     *
     * @param uid           the tutor document ID
     * @param firstName     first name
     * @param lastName      last name
     * @param subjects      list of subjects
     * @param hourlyRate    hourly rate in dollars
     * @param averageRating average star rating
     * @param totalSessions total sessions completed
     * @param bio           tutor biography
     * @param now           creation timestamp
     * @return a map representing the tutorProfiles document
     */
    private static Map<String, Object> buildTutorProfile(
            String uid, String firstName, String lastName,
            java.util.List<String> subjects, double hourlyRate,
            double averageRating, int totalSessions, String bio, Timestamp now) {

        // Derive email from uid: e.g. "tutor_sarah_johnson_001" → "sarah.johnson@canyon.edu"
        // We store the canonical email passed via buildUserDoc; reconstruct it here.
        String namePart = firstName.toLowerCase() + "." + lastName.toLowerCase();
        String email = namePart + "@canyon.edu";

        Map<String, Object> doc = new HashMap<>();
        doc.put(FirestoreConstants.FIELD_TUTOR_ID, uid);
        doc.put(FirestoreConstants.FIELD_USER_ID, uid);
        doc.put(FirestoreConstants.FIELD_DISPLAY_NAME, firstName + " " + lastName);
        doc.put(FirestoreConstants.FIELD_FIRST_NAME, firstName);
        doc.put(FirestoreConstants.FIELD_LAST_NAME, lastName);
        doc.put(FirestoreConstants.FIELD_EMAIL, email);
        doc.put(FirestoreConstants.FIELD_SUBJECTS, subjects);
        doc.put(FirestoreConstants.FIELD_HOURLY_RATE, hourlyRate);
        doc.put(FirestoreConstants.FIELD_AVERAGE_RATING, averageRating);
        doc.put(FirestoreConstants.FIELD_TOTAL_SESSIONS, totalSessions);
        doc.put(FirestoreConstants.FIELD_IS_VERIFIED, true);
        doc.put(FirestoreConstants.FIELD_IS_AVAILABLE, true);
        doc.put("bio", bio);
        doc.put(FirestoreConstants.FIELD_PHOTO_URL, "");
        doc.put(FirestoreConstants.FIELD_CREATED_AT, now);
        doc.put(FirestoreConstants.FIELD_UPDATED_AT, now);

        Map<String, Object> availability = new HashMap<>();
        java.util.List<String> weekdaySlots = Arrays.asList(
                "09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00");
        java.util.List<String> saturdaySlots = Arrays.asList(
                "10:00", "11:00", "13:00", "14:00");
        availability.put("mon", weekdaySlots);
        availability.put("tue", weekdaySlots);
        availability.put("wed", weekdaySlots);
        availability.put("thu", weekdaySlots);
        availability.put("fri", weekdaySlots);
        availability.put("sat", saturdaySlots);
        availability.put("sun", Collections.emptyList());
        doc.put("availability", availability);

        return doc;
    }

    /**
     * Builds a users document map with all required fields.
     *
     * @param uid       the user document ID
     * @param firstName first name
     * @param lastName  last name
     * @param email     email address
     * @param now       creation timestamp
     * @return a map representing the users document
     */
    private static Map<String, Object> buildUserDoc(
            String uid, String firstName, String lastName,
            String email, Timestamp now) {

        Map<String, Object> doc = new HashMap<>();
        doc.put(FirestoreConstants.FIELD_UID, uid);
        doc.put(FirestoreConstants.FIELD_EMAIL, email);
        doc.put(FirestoreConstants.FIELD_FIRST_NAME, firstName);
        doc.put(FirestoreConstants.FIELD_LAST_NAME, lastName);
        doc.put(FirestoreConstants.FIELD_PRIMARY_ROLE, "tutor");
        doc.put(FirestoreConstants.FIELD_IS_ACTIVE, true);
        doc.put(FirestoreConstants.FIELD_CREATED_AT, now);
        doc.put(FirestoreConstants.FIELD_UPDATED_AT, now);
        return doc;
    }
}

package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Notification;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AdvisorRepository extends BaseRepository {
    public static final String ROLE_ADVISOR = "advisor";
    public static final String ADVISOR_EMAIL_DOMAIN = "@lums.edu.pk";
    private static final String ADVISOR_RECOMMENDATIONS = "advisorRecommendations";
    private final NotificationRepository notificationRepository = new NotificationRepository();

    public static boolean isValidAdvisorEmail(String email) {
        return email != null && email.trim().toLowerCase().endsWith(ADVISOR_EMAIL_DOMAIN);
    }

    public void getAssignedStudents(String advisorId,
                                    OnSuccessListener<List<User>> success,
                                    OnErrorListener error) {
        if (advisorId == null || advisorId.trim().isEmpty()) {
            success.onSuccess(new ArrayList<>());
            return;
        }
        db.collection(FirestoreConstants.ADVISOR_STUDENT_LINKS)
                .whereEqualTo(FirestoreConstants.FIELD_ADVISOR_UID, advisorId)
                .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_ACTIVE)
                .get()
                .addOnSuccessListener(snapshot -> {
                    Set<String> studentIds = new HashSet<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        String studentId = doc.getString(FirestoreConstants.FIELD_STUDENT_ID);
                        if (studentId != null && !studentId.trim().isEmpty()) {
                            studentIds.add(studentId.trim());
                        }
                    }
                    if (studentIds.isEmpty()) {
                        success.onSuccess(new ArrayList<>());
                        return;
                    }
                    loadStudentsByIds(new ArrayList<>(studentIds), success, error);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private void loadStudentsByIds(List<String> studentIds,
                                   OnSuccessListener<List<User>> success,
                                   OnErrorListener error) {
        List<User> results = new ArrayList<>();
        List<String> remaining = new ArrayList<>(studentIds);
        loadStudentsByIdsChunked(remaining, results, success, error);
    }

    private void loadStudentsByIdsChunked(List<String> remaining,
                                          List<User> accumulator,
                                          OnSuccessListener<List<User>> success,
                                          OnErrorListener error) {
        if (remaining.isEmpty()) {
            success.onSuccess(accumulator);
            return;
        }
        int end = Math.min(10, remaining.size());
        List<String> chunk = new ArrayList<>(remaining.subList(0, end));
        remaining.subList(0, end).clear();

        db.collection(FirestoreConstants.USERS)
                .whereIn(FirestoreConstants.FIELD_UID, chunk)
                .whereEqualTo(FirestoreConstants.FIELD_PRIMARY_ROLE, FirestoreConstants.ROLE_STUDENT)
                .get()
                .addOnSuccessListener(snapshot -> {
                    accumulator.addAll(snapshot.toObjects(User.class));
                    loadStudentsByIdsChunked(remaining, accumulator, success, error);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void getAllStudents(OnSuccessListener<List<User>> success,
                               OnErrorListener error) {
        db.collection(FirestoreConstants.USERS)
                .whereEqualTo(FirestoreConstants.FIELD_PRIMARY_ROLE, FirestoreConstants.ROLE_STUDENT)
                .get()
                .addOnSuccessListener(snapshot -> success.onSuccess(snapshot.toObjects(User.class)))
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void getStudentSessions(String studentId,
                                   OnSuccessListener<List<Session>> success,
                                   OnErrorListener error) {
        db.collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_STUDENT_ID, studentId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Session> sessions = snapshot.toObjects(Session.class);
                    sessions.sort((a, b) -> {
                        if (b.getScheduledAt() == null && a.getScheduledAt() == null) return 0;
                        if (b.getScheduledAt() == null) return -1;
                        if (a.getScheduledAt() == null) return 1;
                        return b.getScheduledAt().compareTo(a.getScheduledAt());
                    });
                    success.onSuccess(sessions);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void getRecommendedTutorsForSubject(String subject,
                                               OnSuccessListener<List<TutorProfile>> success,
                                               OnErrorListener error) {
        db.collection(FirestoreConstants.TUTOR_PROFILES)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<TutorProfile> tutors = snapshot.toObjects(TutorProfile.class);
                    List<TutorProfile> matches = new ArrayList<>();
                    String query = subject != null ? subject.trim().toLowerCase() : "";
                    for (TutorProfile tutor : tutors) {
                        if (tutor == null || tutor.getSubjects() == null) continue;
                        if (query.isEmpty()) {
                            matches.add(tutor);
                            continue;
                        }
                        for (String tutorSubject : tutor.getSubjects()) {
                            if (tutorSubject != null && tutorSubject.toLowerCase().contains(query)) {
                                matches.add(tutor);
                                break;
                            }
                        }
                    }
                    matches.sort((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating()));
                    success.onSuccess(matches);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void recommendTutor(String advisorId,
                               String studentId,
                               TutorProfile tutor,
                               String subject,
                               String note,
                               OnSuccessListener<Void> success,
                               OnErrorListener error) {
        if (advisorId == null || advisorId.trim().isEmpty()
                || studentId == null || studentId.trim().isEmpty()
                || tutor == null || tutor.getTutorId() == null) {
            error.onError("An unexpected error occurred.");
            return;
        }

        db.collection(FirestoreConstants.ADVISOR_STUDENT_LINKS)
                .whereEqualTo(FirestoreConstants.FIELD_ADVISOR_UID, advisorId)
                .whereEqualTo(FirestoreConstants.FIELD_STUDENT_ID, studentId)
                .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_ACTIVE)
                .limit(1)
                .get()
                .addOnSuccessListener(linkSnapshot -> {
                    if (linkSnapshot.isEmpty()) {
                        error.onError("You can only recommend tutors to linked students.");
                        return;
                    }

                    Timestamp now = Timestamp.now();
                    Map<String, Object> data = new HashMap<>();
                    data.put("advisorId", advisorId);
                    data.put("studentId", studentId);
                    data.put("tutorId", tutor.getTutorId());
                    data.put("tutorName", tutor.getFullName());
                    data.put("subject", subject != null ? subject : "");
                    data.put("note", note != null ? note : "");
                    data.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_ACTIVE);
                    data.put(FirestoreConstants.FIELD_CREATED_AT, now);
                    data.put(FirestoreConstants.FIELD_UPDATED_AT, now);

                    db.collection(ADVISOR_RECOMMENDATIONS)
                            .add(data)
                            .addOnSuccessListener(ref -> success.onSuccess(null))
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void getRecommendedTutorIdsForStudent(String studentId,
                                                 OnSuccessListener<List<String>> success,
                                                 OnErrorListener error) {
        if (studentId == null || studentId.trim().isEmpty()) {
            success.onSuccess(new ArrayList<>());
            return;
        }

        db.collection(ADVISOR_RECOMMENDATIONS)
                .whereEqualTo("studentId", studentId)
                .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_ACTIVE)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<DocumentSnapshot> docs = snapshot.getDocuments();
                    docs.sort((a, b) -> {
                        Timestamp ta = a.getTimestamp(FirestoreConstants.FIELD_CREATED_AT);
                        Timestamp tb = b.getTimestamp(FirestoreConstants.FIELD_CREATED_AT);
                        if (tb == null && ta == null) return 0;
                        if (tb == null) return -1;
                        if (ta == null) return 1;
                        return tb.compareTo(ta);
                    });

                    List<String> orderedTutorIds = new ArrayList<>();
                    for (DocumentSnapshot doc : docs) {
                        String tutorId = doc.getString("tutorId");
                        if (tutorId == null || tutorId.trim().isEmpty()) continue;
                        if (!orderedTutorIds.contains(tutorId)) {
                            orderedTutorIds.add(tutorId);
                        }
                    }
                    success.onSuccess(orderedTutorIds);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void createAdvisorLinkRequest(String advisorUid,
                                         String studentEmail,
                                         OnSuccessListener<Void> success,
                                         OnErrorListener error) {
        if (advisorUid == null || advisorUid.trim().isEmpty()
                || studentEmail == null || studentEmail.trim().isEmpty()) {
            error.onError("Please enter a valid student email.");
            return;
        }
        final String normalizedEmail = studentEmail.trim();

        db.collection(FirestoreConstants.USERS)
                .document(advisorUid)
                .get()
                .addOnSuccessListener(advisorDoc -> {
                    if (!advisorDoc.exists()) {
                        error.onError("Advisor account was not found.");
                        return;
                    }

                    db.collection(FirestoreConstants.USERS)
                            .whereEqualTo(FirestoreConstants.FIELD_EMAIL, normalizedEmail)
                            .whereEqualTo(FirestoreConstants.FIELD_PRIMARY_ROLE, FirestoreConstants.ROLE_STUDENT)
                            .limit(1)
                            .get()
                            .addOnSuccessListener(studentSnapshot -> {
                                if (studentSnapshot.isEmpty()) {
                                    error.onError("No student account found with this email.");
                                    return;
                                }
                                DocumentSnapshot studentDoc = studentSnapshot.getDocuments().get(0);
                                String studentUid = studentDoc.getId();
                                if (advisorUid.equals(studentUid)) {
                                    error.onError("You cannot request your own account.");
                                    return;
                                }
                                validateAndCreateLinkRequest(
                                        advisorUid, advisorDoc, studentUid, studentDoc, normalizedEmail, success, error);
                            })
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private void validateAndCreateLinkRequest(String advisorUid,
                                              DocumentSnapshot advisorDoc,
                                              String studentUid,
                                              DocumentSnapshot studentDoc,
                                              String studentEmail,
                                              OnSuccessListener<Void> success,
                                              OnErrorListener error) {
        db.collection(FirestoreConstants.ADVISOR_STUDENT_LINKS)
                .whereEqualTo(FirestoreConstants.FIELD_ADVISOR_UID, advisorUid)
                .whereEqualTo(FirestoreConstants.FIELD_STUDENT_ID, studentUid)
                .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_ACTIVE)
                .limit(1)
                .get()
                .addOnSuccessListener(activeSnapshot -> {
                    if (!activeSnapshot.isEmpty()) {
                        error.onError("This student is already linked.");
                        return;
                    }

                    db.collection(FirestoreConstants.ADVISOR_LINK_REQUESTS)
                            .whereEqualTo(FirestoreConstants.FIELD_ADVISOR_UID, advisorUid)
                            .whereEqualTo(FirestoreConstants.FIELD_STUDENT_ID, studentUid)
                            .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_PENDING)
                            .limit(1)
                            .get()
                            .addOnSuccessListener(pendingSnapshot -> {
                                if (!pendingSnapshot.isEmpty()) {
                                    error.onError("A pending advisor request already exists.");
                                    return;
                                }
                                Timestamp now = Timestamp.now();
                                Map<String, Object> request = new HashMap<>();
                                request.put(FirestoreConstants.FIELD_ADVISOR_UID, advisorUid);
                                request.put(FirestoreConstants.FIELD_ADVISOR_NAME, extractName(advisorDoc, "Advisor"));
                                request.put(FirestoreConstants.FIELD_ADVISOR_EMAIL,
                                        safeText(advisorDoc.getString(FirestoreConstants.FIELD_EMAIL)));
                                request.put(FirestoreConstants.FIELD_STUDENT_ID, studentUid);
                                request.put(FirestoreConstants.FIELD_CHILD_NAME, extractName(studentDoc, "Student"));
                                request.put(FirestoreConstants.FIELD_CHILD_EMAIL,
                                        safeText(studentDoc.getString(FirestoreConstants.FIELD_EMAIL), studentEmail));
                                request.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_PENDING);
                                request.put(FirestoreConstants.FIELD_CREATED_AT, now);
                                request.put(FirestoreConstants.FIELD_UPDATED_AT, now);
                                db.collection(FirestoreConstants.ADVISOR_LINK_REQUESTS)
                                        .add(request)
                                        .addOnSuccessListener(ref -> {
                                            String advisorName = safeText(
                                                    request.get(FirestoreConstants.FIELD_ADVISOR_NAME) != null
                                                            ? String.valueOf(request.get(FirestoreConstants.FIELD_ADVISOR_NAME))
                                                            : "An advisor");
                                            createLinkRequestNotification(
                                                    studentUid,
                                                    "Advisor link request",
                                                    advisorName + " sent you an advisor link request.",
                                                    "advisor_link_request",
                                                    ref.getId());
                                            success.onSuccess(null);
                                        })
                                        .addOnFailureListener(e -> error.onError(mapError(e)));
                            })
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private void createLinkRequestNotification(String userId,
                                               String title,
                                               String body,
                                               String type,
                                               String requestId) {
        if (userId == null || userId.trim().isEmpty()) return;
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setBody(body);
        notification.setType(type);
        notification.setRead(false);
        notification.setCreatedAt(Timestamp.now());
        Map<String, String> data = new HashMap<>();
        data.put("requestId", requestId != null ? requestId : "");
        data.put("scope", "advisor");
        notification.setData(data);
        notificationRepository.createNotification(notification);
    }

    public void getPendingAdvisorLinkRequests(String studentUid,
                                              OnSuccessListener<List<Map<String, Object>>> success,
                                              OnErrorListener error) {
        db.collection(FirestoreConstants.ADVISOR_LINK_REQUESTS)
                .whereEqualTo(FirestoreConstants.FIELD_STUDENT_ID, studentUid)
                .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_PENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Map<String, Object>> requests = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Map<String, Object> row = new HashMap<>();
                        if (doc.getData() != null) row.putAll(doc.getData());
                        row.put("id", doc.getId());
                        requests.add(row);
                    }
                    requests.sort((a, b) -> {
                        Timestamp ta = (Timestamp) a.get(FirestoreConstants.FIELD_CREATED_AT);
                        Timestamp tb = (Timestamp) b.get(FirestoreConstants.FIELD_CREATED_AT);
                        if (tb == null && ta == null) return 0;
                        if (tb == null) return -1;
                        if (ta == null) return 1;
                        return tb.compareTo(ta);
                    });
                    success.onSuccess(requests);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void respondToAdvisorLinkRequest(String requestId,
                                            String studentUid,
                                            boolean accept,
                                            OnSuccessListener<Void> success,
                                            OnErrorListener error) {
        DocumentReference requestRef = db.collection(FirestoreConstants.ADVISOR_LINK_REQUESTS).document(requestId);
        requestRef.get()
                .addOnSuccessListener(requestDoc -> {
                    if (!requestDoc.exists()) {
                        error.onError("The requested item was not found.");
                        return;
                    }
                    String requestStudentId = requestDoc.getString(FirestoreConstants.FIELD_STUDENT_ID);
                    String status = requestDoc.getString(FirestoreConstants.FIELD_STATUS);
                    if (requestStudentId == null || !requestStudentId.equals(studentUid)) {
                        error.onError("You don't have permission for this action.");
                        return;
                    }
                    if (!FirestoreConstants.STATUS_PENDING.equals(status)) {
                        error.onError("This request has already been processed.");
                        return;
                    }

                    Timestamp now = Timestamp.now();
                    if (!accept) {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put(FirestoreConstants.FIELD_STATUS, "rejected");
                        updates.put("respondedAt", now);
                        updates.put(FirestoreConstants.FIELD_UPDATED_AT, now);
                        requestRef.update(updates)
                                .addOnSuccessListener(v -> success.onSuccess(null))
                                .addOnFailureListener(e -> error.onError(mapError(e)));
                        return;
                    }

                    String advisorUid = safeText(requestDoc.getString(FirestoreConstants.FIELD_ADVISOR_UID));
                    if (advisorUid.isEmpty()) {
                        error.onError("This request is invalid.");
                        return;
                    }

                    WriteBatch batch = db.batch();
                    Map<String, Object> requestUpdate = new HashMap<>();
                    requestUpdate.put(FirestoreConstants.FIELD_STATUS, "accepted");
                    requestUpdate.put("respondedAt", now);
                    requestUpdate.put(FirestoreConstants.FIELD_UPDATED_AT, now);
                    batch.update(requestRef, requestUpdate);

                    DocumentReference linkRef = db.collection(FirestoreConstants.ADVISOR_STUDENT_LINKS)
                            .document(advisorUid + "_" + studentUid);
                    Map<String, Object> link = new HashMap<>();
                    link.put(FirestoreConstants.FIELD_ADVISOR_UID, advisorUid);
                    link.put(FirestoreConstants.FIELD_STUDENT_ID, studentUid);
                    link.put(FirestoreConstants.FIELD_ADVISOR_NAME,
                            safeText(requestDoc.getString(FirestoreConstants.FIELD_ADVISOR_NAME), "Advisor"));
                    link.put(FirestoreConstants.FIELD_ADVISOR_EMAIL,
                            safeText(requestDoc.getString(FirestoreConstants.FIELD_ADVISOR_EMAIL)));
                    link.put(FirestoreConstants.FIELD_CHILD_NAME,
                            safeText(requestDoc.getString(FirestoreConstants.FIELD_CHILD_NAME), "Student"));
                    link.put(FirestoreConstants.FIELD_CHILD_EMAIL,
                            safeText(requestDoc.getString(FirestoreConstants.FIELD_CHILD_EMAIL)));
                    link.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_ACTIVE);
                    link.put(FirestoreConstants.FIELD_CREATED_AT, now);
                    link.put(FirestoreConstants.FIELD_UPDATED_AT, now);
                    batch.set(linkRef, link);

                    batch.commit()
                            .addOnSuccessListener(v -> success.onSuccess(null))
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private String extractName(DocumentSnapshot userDoc, String fallback) {
        String first = safeText(userDoc.getString(FirestoreConstants.FIELD_FIRST_NAME));
        String last = safeText(userDoc.getString(FirestoreConstants.FIELD_LAST_NAME));
        String full = (first + " " + last).trim();
        if (!full.isEmpty()) return full;
        String display = safeText(userDoc.getString(FirestoreConstants.FIELD_DISPLAY_NAME));
        return !display.isEmpty() ? display : fallback;
    }

    private String safeText(String value) {
        return safeText(value, "");
    }

    private String safeText(String value, String fallback) {
        if (value == null) return fallback;
        String text = value.trim();
        return text.isEmpty() ? fallback : text;
    }
}

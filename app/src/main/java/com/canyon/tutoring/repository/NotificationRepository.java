/*
 * NotificationRepository.java
 *
 * Purpose: Manages notification retrieval and read-status updates in Firestore
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-13
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Notification;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for notification operations including retrieval and
 * batch marking all notifications as read.
 */
public class NotificationRepository extends BaseRepository {

    /**
     * Creates a new NotificationRepository instance.
     */
    public NotificationRepository() {
        super();
    }

    /**
     * Creates a new in-app notification document.
     *
     * @param notification notification payload
     */
    public void createNotification(Notification notification) {
        if (notification == null
                || notification.getUserId() == null
                || notification.getUserId().trim().isEmpty()) {
            return;
        }
        if (notification.getCreatedAt() == null) {
            notification.setCreatedAt(Timestamp.now());
        }
        if (notification.getData() == null) {
            notification.setData(new HashMap<>());
        }
        db.collection(FirestoreConstants.NOTIFICATIONS)
                .add(notification)
                .addOnSuccessListener(ref -> {
                    String id = ref.getId();
                    notification.setNotificationId(id);
                    ref.update("notificationId", id);
                });
    }

    /**
     * Fetches all notifications for a given user, sorted by createdAt descending in Java.
     *
     * @param userId  the user's UID
     * @param success callback invoked with the sorted list of notification documents as maps
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getNotifications(String userId,
                                 OnSuccessListener<List<Map<String, Object>>> success,
                                 OnErrorListener error) {
        db.collection(FirestoreConstants.NOTIFICATIONS)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Map<String, Object>> notifications = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Map<String, Object> data = doc.getData();
                        if (data != null) {
                            data.put("id", doc.getId());
                            notifications.add(data);
                        }
                    }
                    notifications.sort((a, b) -> {
                        Timestamp ta = (Timestamp) a.get(FirestoreConstants.FIELD_CREATED_AT);
                        Timestamp tb = (Timestamp) b.get(FirestoreConstants.FIELD_CREATED_AT);
                        if (tb == null && ta == null) return 0;
                        if (tb == null) return -1;
                        if (ta == null) return 1;
                        return tb.compareTo(ta);
                    });
                    success.onSuccess(notifications);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Marks all unread notifications for a given user as read using a batch update.
     *
     * @param userId  the user's UID
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void markAllRead(String userId,
                            OnSuccessListener<Void> success,
                            OnErrorListener error) {
        db.collection(FirestoreConstants.NOTIFICATIONS)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .whereEqualTo(FirestoreConstants.FIELD_IS_READ, false)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        success.onSuccess(null);
                        return;
                    }

                    WriteBatch batch = db.batch();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        batch.update(doc.getReference(), FirestoreConstants.FIELD_IS_READ, true);
                    }
                    batch.commit()
                            .addOnSuccessListener(success::onSuccess)
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }
}

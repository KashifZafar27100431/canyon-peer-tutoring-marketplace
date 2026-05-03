/*
 * NotificationsViewModel.java
 *
 * Purpose: Manages notification list and read status
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-39, US-40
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

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ViewModel for the notifications screen, providing notification
 * listing and mark-all-read functionality.
 */
public class NotificationsViewModel extends AndroidViewModel {

    /**
     * Stores the db instance.
     */
    private final FirebaseFirestore db;

    private final MutableLiveData<List<Map<String, Object>>> notificationsLiveData =
            new MutableLiveData<>();
    private final MutableLiveData<Integer> unreadCountLiveData = new MutableLiveData<>(0);
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private ListenerRegistration unreadCountListener;

    /**
     * Constructs a new NotificationsViewModel.
     *
     * @param app the application context
     */
    public NotificationsViewModel(@NonNull Application app) {
        super(app);
        db = FirebaseFirestore.getInstance();
    }

    /**
     * Returns the list of notifications.
     *
     * @return LiveData containing a list of notification data maps
     */
    public LiveData<List<Map<String, Object>>> getNotifications() {
        return notificationsLiveData;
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
     * Returns unread notification count for the current user.
     *
     * @return LiveData containing unread count
     */
    public LiveData<Integer> getUnreadCount() {
        return unreadCountLiveData;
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
     * Loads all notifications for the given user ID.
     * Notifications are sorted by creation date in descending order.
     *
     * @param userId the user ID
     */
    public void loadNotifications(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        db.collection("notifications")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Map<String, Object>> notifications = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        Map<String, Object> notif = new HashMap<>(doc.getData());
                        notif.put("id", doc.getId());
                        notifications.add(notif);
                    }

                    // Sort by createdAt descending in Java (no orderBy in query)
                    notifications.sort((a, b) -> Long.compare(
                            extractCreatedAtMillis(b.get("createdAt")),
                            extractCreatedAtMillis(a.get("createdAt"))));

                    notificationsLiveData.postValue(notifications);
                    isLoadingLiveData.postValue(false);
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load notifications.");
                });
    }

    /**
     * Starts a real-time listener for unread notifications count.
     * Missing/null isRead is treated as unread.
     *
     * @param userId the user ID
     */
    public void startUnreadCountListener(String userId) {
        stopUnreadCountListener();
        if (userId == null || userId.trim().isEmpty()) {
            unreadCountLiveData.setValue(0);
            return;
        }

        unreadCountListener = db.collection("notifications")
                .whereEqualTo("userId", userId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        return;
                    }
                    int unread = 0;
                    for (QueryDocumentSnapshot doc : snapshot) {
                        Boolean isRead = doc.getBoolean("isRead");
                        if (!Boolean.TRUE.equals(isRead)) {
                            unread++;
                        }
                    }
                    unreadCountLiveData.postValue(unread);
                });
    }

    /**
     * Stops the real-time unread count listener.
     */
    public void stopUnreadCountListener() {
        if (unreadCountListener != null) {
            unreadCountListener.remove();
            unreadCountListener = null;
        }
    }

    /**
     * Marks all notifications as read for the given user ID.
     *
     * @param userId the user ID
     */
    public void markAllRead(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        db.collection("notifications")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        isLoadingLiveData.postValue(false);
                        return;
                    }

                    int toUpdate = 0;
                    for (QueryDocumentSnapshot doc : snapshot) {
                        Boolean isRead = doc.getBoolean("isRead");
                        if (!Boolean.TRUE.equals(isRead)) {
                            toUpdate++;
                        }
                    }
                    if (toUpdate == 0) {
                        isLoadingLiveData.postValue(false);
                        loadNotifications(userId);
                        return;
                    }

                    final int[] remaining = {toUpdate};
                    for (QueryDocumentSnapshot doc : snapshot) {
                        Boolean isRead = doc.getBoolean("isRead");
                        if (Boolean.TRUE.equals(isRead)) {
                            continue;
                        }
                        doc.getReference().update("isRead", true)
                                .addOnCompleteListener(task -> {
                                    remaining[0]--;
                                    if (remaining[0] == 0) {
                                        // Refresh after marking all read
                                        loadNotifications(userId);
                                    }
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to mark notifications as read.");
                });
    }

    private long extractCreatedAtMillis(Object value) {
        if (value instanceof Timestamp) {
            return ((Timestamp) value).toDate().getTime();
        }
        if (value instanceof Date) {
            return ((Date) value).getTime();
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        return 0L;
    }

    @Override
    protected void onCleared() {
        stopUnreadCountListener();
        super.onCleared();
    }
}

/*
 * ParentLinkRequestsViewModel.java
 *
 * Purpose: Handles student parent-link request list and actions
 * Layer:   ViewModel
 * Pattern: MVVM
 */
package com.canyon.tutoring.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.canyon.tutoring.model.ParentLinkRequest;
import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.util.FirestoreConstants;
import com.canyon.tutoring.util.SingleLiveEvent;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ViewModel for student parent-link request approvals.
 */
public class ParentLinkRequestsViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final MutableLiveData<List<ParentLinkRequest>> requestsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final SingleLiveEvent<String> actionLiveData = new SingleLiveEvent<>();

    public ParentLinkRequestsViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository();
    }

    public LiveData<List<ParentLinkRequest>> getRequests() {
        return requestsLiveData;
    }

    public LiveData<Boolean> isLoading() {
        return loadingLiveData;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }

    public LiveData<String> getAction() {
        return actionLiveData;
    }

    public void loadPending(String studentUid) {
        loadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        userRepository.getPendingParentLinkRequests(studentUid,
                rows -> {
                    requestsLiveData.postValue(mapRows(rows));
                    loadingLiveData.postValue(false);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    public void acceptRequest(String requestId, String studentUid) {
        loadingLiveData.setValue(true);
        userRepository.respondToParentLinkRequest(requestId, studentUid, true,
                aVoid -> {
                    loadingLiveData.postValue(false);
                    actionLiveData.postValue("Parent link request accepted.");
                    loadPending(studentUid);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    public void rejectRequest(String requestId, String studentUid) {
        loadingLiveData.setValue(true);
        userRepository.respondToParentLinkRequest(requestId, studentUid, false,
                aVoid -> {
                    loadingLiveData.postValue(false);
                    actionLiveData.postValue("Parent link request rejected.");
                    loadPending(studentUid);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    private List<ParentLinkRequest> mapRows(List<Map<String, Object>> rows) {
        List<ParentLinkRequest> requests = new ArrayList<>();
        if (rows == null) return requests;
        for (Map<String, Object> row : rows) {
            if (row == null) continue;
            ParentLinkRequest request = new ParentLinkRequest();
            request.setRequestId(asString(row.get("id"), ""));
            request.setParentUid(asString(row.get(FirestoreConstants.FIELD_PARENT_UID), ""));
            request.setParentName(asString(row.get(FirestoreConstants.FIELD_PARENT_NAME), "Parent"));
            request.setParentEmail(asString(row.get(FirestoreConstants.FIELD_PARENT_EMAIL), ""));
            request.setChildUid(asString(row.get(FirestoreConstants.FIELD_CHILD_UID), ""));
            request.setChildName(asString(row.get(FirestoreConstants.FIELD_CHILD_NAME), "Student"));
            request.setChildEmail(asString(row.get(FirestoreConstants.FIELD_CHILD_EMAIL), ""));
            request.setStatus(asString(row.get(FirestoreConstants.FIELD_STATUS), ""));
            Object createdAt = row.get(FirestoreConstants.FIELD_CREATED_AT);
            if (createdAt instanceof Timestamp) {
                request.setCreatedAt((Timestamp) createdAt);
            }
            requests.add(request);
        }
        return requests;
    }

    private String asString(Object value, String fallback) {
        if (value == null) return fallback;
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? fallback : text;
    }
}

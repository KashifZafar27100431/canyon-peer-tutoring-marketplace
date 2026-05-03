package com.canyon.tutoring.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.canyon.tutoring.model.AdvisorLinkRequest;
import com.canyon.tutoring.repository.AdvisorRepository;
import com.canyon.tutoring.util.FirestoreConstants;
import com.canyon.tutoring.util.SingleLiveEvent;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdvisorLinkRequestsViewModel extends AndroidViewModel {

    private final AdvisorRepository advisorRepository;
    private final MutableLiveData<List<AdvisorLinkRequest>> requestsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final SingleLiveEvent<String> actionLiveData = new SingleLiveEvent<>();

    public AdvisorLinkRequestsViewModel(@NonNull Application application) {
        super(application);
        advisorRepository = new AdvisorRepository();
    }

    public LiveData<List<AdvisorLinkRequest>> getRequests() {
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
        advisorRepository.getPendingAdvisorLinkRequests(studentUid,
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
        advisorRepository.respondToAdvisorLinkRequest(requestId, studentUid, true,
                aVoid -> {
                    loadingLiveData.postValue(false);
                    actionLiveData.postValue("Advisor link request accepted.");
                    loadPending(studentUid);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    public void rejectRequest(String requestId, String studentUid) {
        loadingLiveData.setValue(true);
        advisorRepository.respondToAdvisorLinkRequest(requestId, studentUid, false,
                aVoid -> {
                    loadingLiveData.postValue(false);
                    actionLiveData.postValue("Advisor link request rejected.");
                    loadPending(studentUid);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    private List<AdvisorLinkRequest> mapRows(List<Map<String, Object>> rows) {
        List<AdvisorLinkRequest> requests = new ArrayList<>();
        if (rows == null) return requests;
        for (Map<String, Object> row : rows) {
            if (row == null) continue;
            AdvisorLinkRequest request = new AdvisorLinkRequest();
            request.setRequestId(asString(row.get("id"), ""));
            request.setAdvisorUid(asString(row.get(FirestoreConstants.FIELD_ADVISOR_UID), ""));
            request.setAdvisorName(asString(row.get(FirestoreConstants.FIELD_ADVISOR_NAME), "Advisor"));
            request.setAdvisorEmail(asString(row.get(FirestoreConstants.FIELD_ADVISOR_EMAIL), ""));
            request.setStudentUid(asString(row.get(FirestoreConstants.FIELD_STUDENT_ID), ""));
            request.setStudentName(asString(row.get(FirestoreConstants.FIELD_CHILD_NAME), "Student"));
            request.setStudentEmail(asString(row.get(FirestoreConstants.FIELD_CHILD_EMAIL), ""));
            request.setStatus(asString(row.get(FirestoreConstants.FIELD_STATUS), ""));
            Object createdAt = row.get(FirestoreConstants.FIELD_CREATED_AT);
            if (createdAt instanceof Timestamp) request.setCreatedAt((Timestamp) createdAt);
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

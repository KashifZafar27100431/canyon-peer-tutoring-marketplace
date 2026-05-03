package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.TutorPayoutMethod;
import com.google.firebase.Timestamp;

import java.util.HashMap;
import java.util.Map;

public class TutorPayoutMethodRepository extends BaseRepository {
    private static final String COLLECTION = "tutorPayoutMethods";

    public void getPayoutMethod(String tutorId,
                                OnSuccessListener<TutorPayoutMethod> success,
                                OnErrorListener error) {
        if (tutorId == null || tutorId.trim().isEmpty()) {
            error.onError("An unexpected error occurred.");
            return;
        }

        db.collection(COLLECTION)
                .document(tutorId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.exists()) {
                        success.onSuccess(null);
                        return;
                    }
                    success.onSuccess(snapshot.toObject(TutorPayoutMethod.class));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void savePayoutMethod(TutorPayoutMethod method,
                                 OnSuccessListener<Void> success,
                                 OnErrorListener error) {
        if (method == null || !method.isComplete()) {
            error.onError("Please complete all payout method fields.");
            return;
        }

        Timestamp now = Timestamp.now();
        if (method.getCreatedAt() == null) {
            method.setCreatedAt(now);
        }
        if (method.getVerificationStatus() == null || method.getVerificationStatus().trim().isEmpty()) {
            method.setVerificationStatus("verified");
        }
        method.setUpdatedAt(now);
        method.setDefaultMethod(true);

        db.collection(COLLECTION)
                .document(method.getTutorId())
                .set(method)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public void deletePayoutMethod(String tutorId,
                                   OnSuccessListener<Void> success,
                                   OnErrorListener error) {
        if (tutorId == null || tutorId.trim().isEmpty()) {
            error.onError("An unexpected error occurred.");
            return;
        }

        db.collection(COLLECTION)
                .document(tutorId)
                .delete()
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    public Map<String, Object> toRedactedMap(TutorPayoutMethod method) {
        Map<String, Object> data = new HashMap<>();
        if (method == null) {
            return data;
        }
        data.put("methodType", method.getMethodType());
        data.put("institutionName", method.getInstitutionName());
        data.put("accountLast4", method.getAccountLast4());
        data.put("routingLast4", method.getRoutingLast4());
        data.put("verificationStatus", method.getVerificationStatus());
        data.put("providerAccountId", method.getProviderAccountId());
        data.put("defaultMethod", method.isDefaultMethod());
        return data;
    }
}

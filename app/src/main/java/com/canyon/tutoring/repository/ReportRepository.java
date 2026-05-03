package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Report;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;

/**
 * Repository for misconduct report submissions.
 */
public class ReportRepository extends BaseRepository {

    public ReportRepository() {
        super();
    }

    public void submitReport(Report report,
                             OnSuccessListener<Void> success,
                             OnErrorListener error) {
        if (report == null
                || report.getReporterUid() == null
                || report.getReporterUid().trim().isEmpty()
                || report.getReportedUid() == null
                || report.getReportedUid().trim().isEmpty()
                || report.getDescription() == null
                || report.getDescription().trim().isEmpty()) {
            error.onError("An unexpected error occurred.");
            return;
        }

        if (report.getCreatedAt() == null) {
            report.setCreatedAt(Timestamp.now());
        }
        if (report.getStatus() == null || report.getStatus().trim().isEmpty()) {
            report.setStatus("pending");
        }

        db.collection(FirestoreConstants.REPORTS)
                .add(report)
                .addOnSuccessListener(ref -> {
                    String id = ref.getId();
                    report.setReportId(id);
                    ref.update("reportId", id)
                            .addOnSuccessListener(v -> success.onSuccess(null))
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }
}

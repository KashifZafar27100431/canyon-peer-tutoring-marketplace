package com.canyon.tutoring.model;

import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.Objects;

public class PayoutRequest {
    private String payoutRequestId;
    private String tutorId;
    private double amount;
    private String status;
    private String payoutMethodLabel;
    private String providerPayoutId;
    private String failureReason;
    private Timestamp requestedAt;
    private Timestamp processedAt;

    public PayoutRequest() {
    }

    @Exclude
    public String getFormattedAmount() {
        return CurrencyUtils.formatCurrency(amount);
    }

    @Exclude
    public String getFormattedDate() {
        Timestamp timestamp = processedAt != null ? processedAt : requestedAt;
        if (timestamp == null) {
            return "";
        }
        return new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                .format(timestamp.toDate());
    }

    @Exclude
    public String getDisplayStatus() {
        if (status == null || status.trim().isEmpty()) {
            return "Pending";
        }
        String normalized = status.trim();
        if (FirestoreConstants.STATUS_PAID.equals(normalized)) {
            return "Paid";
        }
        return normalized.substring(0, 1).toUpperCase(Locale.US)
                + normalized.substring(1).toLowerCase(Locale.US);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PayoutRequest that = (PayoutRequest) o;
        return Objects.equals(payoutRequestId, that.payoutRequestId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(payoutRequestId);
    }

    public String getPayoutRequestId() { return payoutRequestId; }
    public void setPayoutRequestId(String payoutRequestId) { this.payoutRequestId = payoutRequestId; }

    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPayoutMethodLabel() { return payoutMethodLabel; }
    public void setPayoutMethodLabel(String payoutMethodLabel) { this.payoutMethodLabel = payoutMethodLabel; }

    public String getProviderPayoutId() { return providerPayoutId; }
    public void setProviderPayoutId(String providerPayoutId) { this.providerPayoutId = providerPayoutId; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public Timestamp getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Timestamp requestedAt) { this.requestedAt = requestedAt; }

    public Timestamp getProcessedAt() { return processedAt; }
    public void setProcessedAt(Timestamp processedAt) { this.processedAt = processedAt; }
}

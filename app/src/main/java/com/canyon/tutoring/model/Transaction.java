/*
 * Transaction.java
 *
 * Purpose: Represents a financial transaction
 * Layer:   Model
 * Pattern: POJO for Firestore
 *
 * User Stories: US-08
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.model;

import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

/**
 * Transaction model representing a financial transaction document in Firestore.
 */
public class Transaction {
    /**
     * Holds the transactionId value.
     */
    private String transactionId;
    /**
     * Holds the userId value.
     */
    private String userId;
    /**
     * Holds the type value.
     */
    private String type;
    /**
     * Holds the amount value.
     */
    private double amount;
    /**
     * Holds the description value.
     */
    private String description;
    /**
     * Holds the sessionId value.
     */
    private String sessionId;
    /**
     * Holds the status value.
     */
    private String status;
    /**
     * Holds the paymentMethod value.
     */
    private String paymentMethod;
    /**
     * Holds the createdAt value.
     */
    private Timestamp createdAt;

    /** No-arg constructor required for Firestore deserialization. */
    public Transaction() {}

    /**
     * Returns formatted amount with sign.
     * @return amount string like "+$100.00" or "-$45.00"
     */
    @Exclude
    public String getFormattedAmount() {
        String sign = isCredit() ? "+" : "-";
        return sign + String.format(Locale.getDefault(), "$%.2f", Math.abs(amount));
    }

    /**
     * Checks if this transaction is a credit (money in).
     * @return true if credit
     */
    @Exclude
    public boolean isCredit() {
        return "credit".equals(type)
                || "deposit".equals(type)
                || "earnings".equals(type)
                || "refund".equals(type)
                || "payment_in".equals(type)
                || FirestoreConstants.TX_SESSION_EARNING_PENDING.equals(type)
                || FirestoreConstants.TX_SESSION_EARNING_AVAILABLE.equals(type);
    }

    @Exclude
    public boolean isAvailableEarning() {
        return FirestoreConstants.TX_SESSION_EARNING_AVAILABLE.equals(type)
                || FirestoreConstants.TX_EARNINGS.equals(type)
                || ("credit".equals(type)
                && description != null
                && description.toLowerCase(Locale.US).contains("session earnings"));
    }

    @Exclude
    public boolean isPendingEarning() {
        return FirestoreConstants.TX_SESSION_EARNING_PENDING.equals(type)
                || "pending".equalsIgnoreCase(status);
    }

    @Exclude
    public boolean isWithdrawal() {
        return FirestoreConstants.TX_WITHDRAWAL.equals(type)
                || FirestoreConstants.TX_WITHDRAWAL_PENDING.equals(type)
                || FirestoreConstants.TX_WITHDRAWAL_COMPLETED.equals(type)
                || FirestoreConstants.TX_WITHDRAWAL_FAILED.equals(type)
                || "debit".equals(type)
                || "withdrawal".equals(type);
    }

    /**
     * Returns formatted date.
     * @return date string like "Mar 17, 2026"
     */
    @Exclude
    public String getFormattedDate() {
        if (createdAt == null) return "";
        Date date = createdAt.toDate();
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        Calendar today = Calendar.getInstance();
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        if (isSameDay(c, today)) return "Today";
        if (isSameDay(c, yesterday)) return "Yesterday";
        return new SimpleDateFormat("MMM d", Locale.getDefault()).format(date);
    }

    /**
     * Checks whether same day.
     *
     * @param a the a value
     * @param b the b value
     * @return the boolean value
     */
    private boolean isSameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    @Override
    /**
     * Equals and returns the result.
     *
     * @param o the o value
     * @return the boolean value
     */
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(transactionId, that.transactionId);
    }

    @Override
    /**
     * Hash code and returns the result.
     *
     * @return the int value
     */
    public int hashCode() {
        return Objects.hash(transactionId);
    }

    /** Returns the transaction's unique ID. */
    @PropertyName("transactionId")
    public String getTransactionId() { return transactionId; }

    /** Sets the transaction's unique ID. */
    @PropertyName("transactionId")
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    /** Returns the associated user ID. */
    @PropertyName("userId")
    public String getUserId() { return userId; }

    /** Sets the associated user ID. */
    @PropertyName("userId")
    public void setUserId(String userId) { this.userId = userId; }

    /** Returns the transaction type (payment/refund/deposit/withdrawal). */
    @PropertyName("type")
    public String getType() { return type; }

    /** Sets the transaction type. */
    @PropertyName("type")
    public void setType(String type) { this.type = type; }

    /** Returns the transaction amount. */
    @PropertyName("amount")
    public double getAmount() { return amount; }

    /** Sets the transaction amount. */
    @PropertyName("amount")
    public void setAmount(double amount) { this.amount = amount; }

    /** Returns the transaction description. */
    @PropertyName("description")
    public String getDescription() { return description; }

    /** Sets the transaction description. */
    @PropertyName("description")
    public void setDescription(String description) { this.description = description; }

    /** Returns the associated session ID, if applicable. */
    @PropertyName("sessionId")
    public String getSessionId() { return sessionId; }

    /** Sets the associated session ID. */
    @PropertyName("sessionId")
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    /** Returns the transaction status. */
    @PropertyName("status")
    public String getStatus() { return status; }

    /** Sets the transaction status. */
    @PropertyName("status")
    public void setStatus(String status) { this.status = status; }

    /** Returns the payment method used. */
    @PropertyName("paymentMethod")
    public String getPaymentMethod() { return paymentMethod; }

    /** Sets the payment method used. */
    @PropertyName("paymentMethod")
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    /** Returns the transaction creation timestamp. */
    @PropertyName("createdAt")
    public Timestamp getCreatedAt() { return createdAt; }

    /** Sets the transaction creation timestamp. */
    @PropertyName("createdAt")
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}

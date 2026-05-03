package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Receipt;
import com.canyon.tutoring.model.Transaction;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;

/**
 * Repository for receipt persistence and lookup operations.
 */
public class ReceiptRepository extends BaseRepository {

    public ReceiptRepository() {
        super();
    }

    public void createReceipt(Receipt receipt) {
        if (receipt == null
                || receipt.getUserId() == null
                || receipt.getUserId().trim().isEmpty()
                || receipt.getTransactionId() == null
                || receipt.getTransactionId().trim().isEmpty()) {
            return;
        }
        if (receipt.getCreatedAt() == null) {
            receipt.setCreatedAt(Timestamp.now());
        }
        if (receipt.getStatus() == null || receipt.getStatus().trim().isEmpty()) {
            receipt.setStatus("completed");
        }

        db.collection(FirestoreConstants.RECEIPTS)
                .add(receipt)
                .addOnSuccessListener(ref -> {
                    String id = ref.getId();
                    receipt.setReceiptId(id);
                    ref.update("receiptId", id);
                });
    }

    public void getReceiptByTransactionId(String userId,
                                          String transactionId,
                                          OnSuccessListener<Receipt> success,
                                          OnErrorListener error) {
        if (userId == null || userId.trim().isEmpty()
                || transactionId == null || transactionId.trim().isEmpty()) {
            error.onError("Receipt not found.");
            return;
        }

        db.collection(FirestoreConstants.RECEIPTS)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .whereEqualTo(FirestoreConstants.FIELD_TRANSACTION_ID, transactionId)
                .limit(1)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        hydrateFromTransaction(userId, transactionId, null, success, error);
                        return;
                    }
                    Receipt receipt = snapshot.getDocuments().get(0).toObject(Receipt.class);
                    if (receipt == null) {
                        hydrateFromTransaction(userId, transactionId, null, success, error);
                        return;
                    }

                    if (receipt.getReceiptId() == null || receipt.getReceiptId().trim().isEmpty()) {
                        receipt.setReceiptId(snapshot.getDocuments().get(0).getId());
                    }
                    if (isIncomplete(receipt)) {
                        hydrateFromTransaction(userId, transactionId, receipt, success, error);
                        return;
                    }
                    success.onSuccess(receipt);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private boolean isIncomplete(Receipt receipt) {
        if (receipt == null) return true;
        return receipt.getTransactionId() == null || receipt.getTransactionId().trim().isEmpty()
                || receipt.getUserId() == null || receipt.getUserId().trim().isEmpty()
                || receipt.getType() == null || receipt.getType().trim().isEmpty()
                || receipt.getStatus() == null || receipt.getStatus().trim().isEmpty()
                || receipt.getDescription() == null || receipt.getDescription().trim().isEmpty();
    }

    private void hydrateFromTransaction(String userId,
                                        String transactionId,
                                        Receipt baseReceipt,
                                        OnSuccessListener<Receipt> success,
                                        OnErrorListener error) {
        db.collection(FirestoreConstants.TRANSACTIONS)
                .document(transactionId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Transaction tx = doc.toObject(Transaction.class);
                        if (tx != null
                                && userId.equals(tx.getUserId())) {
                            if (tx.getTransactionId() == null || tx.getTransactionId().trim().isEmpty()) {
                                tx.setTransactionId(doc.getId());
                            }
                            Receipt hydrated = mergeWithTransaction(baseReceipt, tx, transactionId);
                            if (baseReceipt == null) {
                                createReceipt(hydrated);
                            }
                            success.onSuccess(hydrated);
                            return;
                        }
                    }
                    error.onError("Receipt not found.");
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private Receipt mergeWithTransaction(Receipt receipt, Transaction tx, String transactionId) {
        Receipt out = receipt != null ? receipt : new Receipt();
        if (out.getReceiptId() == null || out.getReceiptId().trim().isEmpty()) {
            out.setReceiptId("");
        }
        out.setTransactionId(transactionId);
        out.setUserId(tx.getUserId() != null ? tx.getUserId() : "");
        out.setSessionId(tx.getSessionId() != null ? tx.getSessionId() : "");
        out.setType(tx.getType() != null ? tx.getType() : "");
        out.setAmount(tx.getAmount());
        out.setStatus(tx.getStatus() != null ? tx.getStatus() : "completed");
        out.setDescription(tx.getDescription() != null ? tx.getDescription() : "Transaction receipt");
        if (out.getCreatedAt() == null) {
            out.setCreatedAt(tx.getCreatedAt() != null ? tx.getCreatedAt() : Timestamp.now());
        }
        return out;
    }
}

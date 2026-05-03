/*
 * TransactionRepository.java
 *
 * Purpose: Manages financial transaction records and balance calculations
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-09
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Transaction;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;

import java.util.List;

/**
 * Repository for transaction operations including creation, retrieval,
 * and balance calculation.
 */
public class TransactionRepository extends BaseRepository {

    /**
     * Creates a new TransactionRepository instance.
     */
    public TransactionRepository() {
        super();
    }

    /**
     * Fetches all transactions for a given user, sorted by createdAt descending in Java.
     *
     * @param userId  the user's UID
     * @param success callback invoked with the sorted list of transactions
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getTransactions(String userId,
                                OnSuccessListener<List<Transaction>> success,
                                OnErrorListener error) {
        db.collection(FirestoreConstants.TRANSACTIONS)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Transaction> transactions = snapshot.toObjects(Transaction.class);
                    List<com.google.firebase.firestore.DocumentSnapshot> docs = snapshot.getDocuments();
                    for (int i = 0; i < docs.size() && i < transactions.size(); i++) {
                        Transaction tx = transactions.get(i);
                        if (tx.getTransactionId() == null || tx.getTransactionId().trim().isEmpty()) {
                            tx.setTransactionId(docs.get(i).getId());
                        }
                    }
                    transactions.sort((a, b) -> {
                        Timestamp ta = a.getCreatedAt();
                        Timestamp tb = b.getCreatedAt();
                        if (tb == null && ta == null) return 0;
                        if (tb == null) return -1;
                        if (ta == null) return 1;
                        return tb.compareTo(ta);
                    });
                    success.onSuccess(transactions);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Creates a new transaction document in Firestore.
     *
     * @param transaction the Transaction object to create
     * @param success     callback invoked on success
     * @param error       callback invoked with a friendly error message on failure
     */
    public void createTransaction(Transaction transaction,
                                  OnSuccessListener<Void> success,
                                  OnErrorListener error) {
        if (transaction == null) {
            error.onError("An unexpected error occurred.");
            return;
        }
        transaction.setCreatedAt(Timestamp.now());

        db.collection(FirestoreConstants.TRANSACTIONS)
                .add(transaction)
                .addOnSuccessListener(docRef -> success.onSuccess(null))
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Calculates the current balance for a user by summing credits and subtracting debits.
     * Credits: deposit, refund, earnings. Debits: payment, withdrawal.
     *
     * @param userId  the user's UID
     * @param success callback invoked with the calculated balance
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getBalance(String userId,
                           OnSuccessListener<Double> success,
                           OnErrorListener error) {
        db.collection(FirestoreConstants.TRANSACTIONS)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Transaction> transactions = snapshot.toObjects(Transaction.class);
                    double balance = 0;

                    for (Transaction tx : transactions) {
                        String type = tx.getType();
                        double amount = tx.getAmount();

                        if (type == null) {
                            continue;
                        }

                        switch (type) {
                            case FirestoreConstants.TX_DEPOSIT:
                            case FirestoreConstants.TX_REFUND:
                            case FirestoreConstants.TX_EARNINGS:
                            case FirestoreConstants.TX_SESSION_EARNING_AVAILABLE:
                                balance += amount;
                                break;
                            case FirestoreConstants.TX_PAYMENT:
                            case FirestoreConstants.TX_SESSION_PAYMENT:
                            case FirestoreConstants.TX_WITHDRAWAL:
                            case FirestoreConstants.TX_WITHDRAWAL_COMPLETED:
                                balance -= amount;
                                break;
                            default:
                                break;
                        }
                    }
                    success.onSuccess(balance);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }
}

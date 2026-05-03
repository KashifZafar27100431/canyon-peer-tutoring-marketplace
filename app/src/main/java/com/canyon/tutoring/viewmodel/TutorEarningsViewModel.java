/*
 * TutorEarningsViewModel.java
 *
 * Purpose: Manages tutor earnings data and transaction history
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-21, US-22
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

import com.canyon.tutoring.model.PayoutRequest;
import com.canyon.tutoring.model.Transaction;
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.TransactionRepository;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * ViewModel for the tutor earnings/wallet screen, providing total,
 * weekly, and monthly earnings along with transaction history.
 */
public class TutorEarningsViewModel extends AndroidViewModel {

    /**
     * Stores the transactionRepository instance.
     */
    private final TransactionRepository transactionRepository;
    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;

    /**
     * Stores the earningsLiveData instance.
     */
    private final MutableLiveData<List<Transaction>> earningsLiveData = new MutableLiveData<>();
    /**
     * Stores the transactionsLiveData instance.
     */
    private final MutableLiveData<List<Transaction>> transactionsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<PayoutRequest>> payoutRequestsLiveData = new MutableLiveData<>();
    /**
     * Stores the totalEarningsLiveData instance.
     */
    private final MutableLiveData<Double> totalEarningsLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the thisWeekEarningsLiveData instance.
     */
    private final MutableLiveData<Double> thisWeekEarningsLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the thisMonthEarningsLiveData instance.
     */
    private final MutableLiveData<Double> thisMonthEarningsLiveData = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> pendingEarningsLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the liveWalletBalanceLiveData instance.
     */
    private final MutableLiveData<Double> liveWalletBalanceLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Stores the balanceListener instance.
     */
    private ListenerRegistration balanceListener;

    /**
     * Constructs a new TutorEarningsViewModel.
     *
     * @param app the application context
     */
    public TutorEarningsViewModel(@NonNull Application app) {
        super(app);
        transactionRepository = new TransactionRepository();
        sessionRepository = new SessionRepository();
    }

    /**
     * Returns earning transactions (payments received).
     *
     * @return LiveData containing a list of earning Transaction objects
     */
    public LiveData<List<Transaction>> getEarnings() {
        return earningsLiveData;
    }

    /**
     * Returns all transactions for the tutor.
     *
     * @return LiveData containing a list of Transaction objects
     */
    public LiveData<List<Transaction>> getTransactions() {
        return transactionsLiveData;
    }

    public LiveData<List<PayoutRequest>> getPayoutRequests() {
        return payoutRequestsLiveData;
    }

    /**
     * Returns the total lifetime earnings.
     *
     * @return LiveData containing the total earnings as a Double
     */
    public LiveData<Double> getTotalEarnings() {
        return totalEarningsLiveData;
    }

    /**
     * Returns the earnings for the current week.
     *
     * @return LiveData containing this week's earnings as a Double
     */
    public LiveData<Double> getThisWeekEarnings() {
        return thisWeekEarningsLiveData;
    }

    /**
     * Returns the earnings for the current month.
     *
     * @return LiveData containing this month's earnings as a Double
     */
    public LiveData<Double> getThisMonthEarnings() {
        return thisMonthEarningsLiveData;
    }

    public LiveData<Double> getPendingEarnings() {
        return pendingEarningsLiveData;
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
     * Returns the live wallet balance updated in real-time via Firestore snapshot.
     *
     * @return LiveData containing the current wallet balance as a Double
     */
    public LiveData<Double> getLiveWalletBalance() {
        return liveWalletBalanceLiveData;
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
     * Attaches a real-time Firestore snapshot listener to the tutor's wallet balance.
     * Updates liveWalletBalanceLiveData whenever the balance changes in Firestore.
     *
     * @param userId the tutor user ID
     */
    public void listenToBalance(String userId) {
        if (balanceListener != null) {
            balanceListener.remove();
        }
        balanceListener = FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) return;
                    Double balance = snapshot.getDouble("walletBalance");
                    liveWalletBalanceLiveData.postValue(balance != null ? balance : 0.0);
                });
    }

    /** {@inheritDoc} */
    @Override
    /**
     * On cleared.
     */
    protected void onCleared() {
        super.onCleared();
        if (balanceListener != null) {
            balanceListener.remove();
            balanceListener = null;
        }
    }

    /**
     * Loads all earnings data for the given tutor user ID.
     * Calculates total, weekly, and monthly earnings from transactions.
     *
     * @param userId the tutor user ID
     */
    public void loadEarnings(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        transactionRepository.getTransactions(userId,
                transactions -> {
                    List<Transaction> allTransactions = transactions != null
                            ? transactions : new ArrayList<>();

                    // Sort by date descending
                    allTransactions.sort((a, b) -> {
                        if (b.getCreatedAt() == null) return -1;
                        if (a.getCreatedAt() == null) return 1;
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    });
                    transactionsLiveData.postValue(allTransactions);

                    // Filter released earning transactions (payments received by tutor)
                    List<Transaction> earnings = new ArrayList<>();
                    double pendingTotal = 0.0;
                    for (Transaction tx : allTransactions) {
                        if (tx.isAvailableEarning()) {
                            earnings.add(tx);
                        } else if (tx.isPendingEarning()
                                && tx.getStatus() != null
                                && "pending".equalsIgnoreCase(tx.getStatus())) {
                            pendingTotal += tx.getAmount();
                        }
                    }
                    earningsLiveData.postValue(earnings);
                    pendingEarningsLiveData.postValue(pendingTotal);

                    // Calculate time boundaries
                    Calendar weekStart = Calendar.getInstance();
                    weekStart.set(Calendar.DAY_OF_WEEK, weekStart.getFirstDayOfWeek());
                    weekStart.set(Calendar.HOUR_OF_DAY, 0);
                    weekStart.set(Calendar.MINUTE, 0);
                    weekStart.set(Calendar.SECOND, 0);
                    weekStart.set(Calendar.MILLISECOND, 0);

                    Calendar monthStart = Calendar.getInstance();
                    monthStart.set(Calendar.DAY_OF_MONTH, 1);
                    monthStart.set(Calendar.HOUR_OF_DAY, 0);
                    monthStart.set(Calendar.MINUTE, 0);
                    monthStart.set(Calendar.SECOND, 0);
                    monthStart.set(Calendar.MILLISECOND, 0);

                    double total = 0.0;
                    double weekTotal = 0.0;
                    double monthTotal = 0.0;

                    for (Transaction tx : earnings) {
                        double amount = tx.getAmount();
                        total += amount;

                        Timestamp createdAtTs = tx.getCreatedAt();
                        if (createdAtTs != null) {
                            Date createdAt = createdAtTs.toDate();
                            if (!createdAt.before(weekStart.getTime())) {
                                weekTotal += amount;
                            }
                            if (!createdAt.before(monthStart.getTime())) {
                                monthTotal += amount;
                            }
                        }
                    }

                    totalEarningsLiveData.postValue(total);
                    thisWeekEarningsLiveData.postValue(weekTotal);
                    thisMonthEarningsLiveData.postValue(monthTotal);
                    isLoadingLiveData.postValue(false);
                    loadPayoutRequests(userId);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load earnings data.");
                });
    }

    public void loadPayoutRequests(String userId) {
        sessionRepository.getPayoutRequests(userId,
                requests -> payoutRequestsLiveData.postValue(
                        requests != null ? requests : new ArrayList<>()),
                error -> payoutRequestsLiveData.postValue(new ArrayList<>()));
    }
}

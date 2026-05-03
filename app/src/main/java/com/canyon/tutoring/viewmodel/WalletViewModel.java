/*
 * WalletViewModel.java
 *
 * Purpose: Manages wallet balance and transaction history display
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-13, US-14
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

import com.canyon.tutoring.model.Transaction;
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.util.SingleLiveEvent;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the wallet screen, providing balance and
 * transaction history data.
 */
public class WalletViewModel extends AndroidViewModel {

    /**
     * Stores the sessionRepository instance.
     */
    private final SessionRepository sessionRepository;

    /**
     * Stores the balanceLiveData instance.
     */
    private final MutableLiveData<Double> balanceLiveData = new MutableLiveData<>(0.0);
    /**
     * Stores the transactionsLiveData instance.
     */
    private final MutableLiveData<List<Transaction>> transactionsLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    /**
     * Stores the actionSuccessLiveData instance.
     */
    private final SingleLiveEvent<String> actionSuccessLiveData = new SingleLiveEvent<>();
    /**
     * Stores the topUpResultLiveData instance.
     */
    private final SingleLiveEvent<String> topUpResultLiveData = new SingleLiveEvent<>();

    /**
     * Stores the balanceListener instance.
     */
    private ListenerRegistration balanceListener;
    /**
     * Stores the transactionsListener instance.
     */
    private ListenerRegistration transactionsListener;

    /**
     * Constructs a new WalletViewModel.
     *
     * @param app the application context
     */
    public WalletViewModel(@NonNull Application app) {
        super(app);
        sessionRepository = new SessionRepository();
    }

    /**
     * Returns the current wallet balance.
     *
     * @return LiveData containing the balance as a Double
     */
    public LiveData<Double> getBalance() {
        return balanceLiveData;
    }

    /**
     * Returns the list of transactions.
     *
     * @return LiveData containing a list of Transaction objects
     */
    public LiveData<List<Transaction>> getTransactions() {
        return transactionsLiveData;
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
     * Returns the latest error message.
     *
     * @return LiveData containing the error message string
     */
    public LiveData<String> getError() {
        return errorLiveData;
    }

    /**
     * Returns one-time success messages for top-up or other actions.
     *
     * @return SingleLiveEvent containing a success message string
     */
    public LiveData<String> getActionSuccess() {
        return actionSuccessLiveData;
    }

    /**
     * Attaches a real-time Firestore listener for the user's wallet balance.
     * The balance is read directly from the users/{userId}.walletBalance field.
     *
     * @param userId the user ID to listen to
     */
    public void listenToBalance(String userId) {
        if (balanceListener != null) {
            balanceListener.remove();
        }
        balanceListener = sessionRepository.listenWalletBalance(userId,
                balance -> balanceLiveData.postValue(balance != null ? balance : 0.0),
                error -> errorLiveData.postValue(error));
    }

    /**
     * Alias for starting only the wallet balance listener.
     *
     * @param userId the user id
     */
    public void startWalletListener(String userId) {
        listenToBalance(userId);
    }

    /**
     * Starts real-time listening to wallet balance and transactions.
     *
     * @param userId the user ID
     */
    public void startListening(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        listenToBalance(userId);
        if (transactionsListener != null) {
            transactionsListener.remove();
        }
        transactionsListener = sessionRepository.listenWalletTransactions(userId,
                transactions -> {
                    transactionsLiveData.postValue(transactions != null ? transactions : new ArrayList<>());
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Stops active wallet listeners.
     */
    public void stopListening() {
        if (balanceListener != null) {
            balanceListener.remove();
            balanceListener = null;
        }
        if (transactionsListener != null) {
            transactionsListener.remove();
            transactionsListener = null;
        }
    }

    /**
     * Adds funds to the user's wallet (simulated top-up).
     *
     * @param userId the user ID
     * @param amount the amount to add
     */
    public void topUp(String userId, double amount) {
        if (amount <= 0) {
            errorLiveData.setValue("Please enter a valid top-up amount.");
            topUpResultLiveData.setValue("error:invalid_amount");
            return;
        }
        isLoadingLiveData.setValue(true);
        sessionRepository.topUpWallet(userId, amount,
                aVoid -> {
                    isLoadingLiveData.postValue(false);
                    actionSuccessLiveData.postValue("Wallet topped up successfully!");
                    topUpResultLiveData.postValue("success:" + amount);
                    sessionRepository.getWalletTransactions(userId,
                            tx -> transactionsLiveData.postValue(tx != null ? tx : new ArrayList<>()),
                            err -> errorLiveData.postValue(err));
                },
                err -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(err);
                    topUpResultLiveData.postValue("error:" + err);
                });
    }

    /**
     * Loads transactions only.
     *
     * @param userId the user id
     */
    public void loadTransactions(String userId) {
        isLoadingLiveData.setValue(true);
        sessionRepository.getTransactions(userId,
                list -> {
                    isLoadingLiveData.postValue(false);
                    transactionsLiveData.postValue(list != null ? list : new ArrayList<>());
                },
                e -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(e != null ? e.getMessage() : "An unexpected error occurred.");
                });
    }

    /**
     * Loads wallet data including balance and transaction history for the given user.
     *
     * @param userId the user ID
     */
    public void loadWallet(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        listenToBalance(userId);
        sessionRepository.getWalletTransactions(userId,
                transactions -> {
                    List<Transaction> sorted = transactions != null
                            ? transactions : new ArrayList<>();
                    transactionsLiveData.postValue(sorted);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }

    /**
     * Alias for balance LiveData.
     */
    public LiveData<Double> getWalletBalance() {
        return balanceLiveData;
    }

    /**
     * Alias for loading state LiveData.
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoadingLiveData;
    }

    /**
     * Returns one-shot top-up result status.
     */
    public LiveData<String> getTopUpResult() {
        return topUpResultLiveData;
    }

    /** {@inheritDoc} */
    @Override
    /**
     * On cleared.
     */
    protected void onCleared() {
        super.onCleared();
        stopListening();
    }
}

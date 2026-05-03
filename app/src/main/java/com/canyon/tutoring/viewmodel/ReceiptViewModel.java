package com.canyon.tutoring.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.canyon.tutoring.model.Receipt;
import com.canyon.tutoring.repository.ReceiptRepository;

/**
 * ViewModel for receipt detail retrieval.
 */
public class ReceiptViewModel extends AndroidViewModel {

    private final ReceiptRepository receiptRepository;
    private final MutableLiveData<Receipt> receiptLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public ReceiptViewModel(@NonNull Application application) {
        super(application);
        receiptRepository = new ReceiptRepository();
    }

    public LiveData<Receipt> getReceipt() {
        return receiptLiveData;
    }

    public LiveData<Boolean> isLoading() {
        return loadingLiveData;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }

    public void loadReceipt(String userId, String transactionId) {
        loadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        receiptRepository.getReceiptByTransactionId(
                userId,
                transactionId,
                receipt -> {
                    loadingLiveData.postValue(false);
                    if (receipt == null) {
                        errorLiveData.postValue("Receipt not found.");
                        return;
                    }
                    receiptLiveData.postValue(receipt);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error);
                });
    }
}

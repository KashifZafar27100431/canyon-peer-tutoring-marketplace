/*
 * MessagesViewModel.java
 *
 * Purpose: Manages conversation list for the messages screen
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-33, US-34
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

import com.canyon.tutoring.model.Conversation;
import com.canyon.tutoring.repository.MessageRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the messages screen, providing the list of
 * conversations for the current user.
 */
public class MessagesViewModel extends AndroidViewModel {

    /**
     * Stores the messageRepository instance.
     */
    private final MessageRepository messageRepository;

    private final MutableLiveData<List<Conversation>> conversationsLiveData =
            new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Constructs a new MessagesViewModel.
     *
     * @param app the application context
     */
    public MessagesViewModel(@NonNull Application app) {
        super(app);
        messageRepository = new MessageRepository();
    }

    /**
     * Returns the list of conversations.
     *
     * @return LiveData containing a list of Conversation objects
     */
    public LiveData<List<Conversation>> getConversations() {
        return conversationsLiveData;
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
     * Loads all conversations for the given user ID.
     * Conversations are sorted by last message timestamp in descending order.
     *
     * @param userId the current user ID
     */
    public void loadConversations(String userId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        messageRepository.getConversations(userId,
                conversations -> {
                    List<Conversation> sorted = conversations != null
                            ? conversations : new ArrayList<>();
                    sorted.sort((a, b) -> {
                        if (b.getLastMessageAt() == null) return -1;
                        if (a.getLastMessageAt() == null) return 1;
                        return b.getLastMessageAt().compareTo(a.getLastMessageAt());
                    });
                    conversationsLiveData.postValue(sorted);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load conversations.");
                });
    }
}

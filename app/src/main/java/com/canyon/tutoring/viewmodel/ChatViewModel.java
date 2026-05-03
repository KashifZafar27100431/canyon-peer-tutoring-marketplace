/*
 * ChatViewModel.java
 *
 * Purpose: Manages real-time chat messages for a conversation
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-35, US-36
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

import com.canyon.tutoring.model.Message;
import com.canyon.tutoring.repository.MessageRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the chat screen, providing real-time message updates
 * using a Firestore snapshot listener and send/read functionality.
 */
public class ChatViewModel extends AndroidViewModel {

    /**
     * Stores the messageRepository instance.
     */
    private final MessageRepository messageRepository;

    /**
     * Stores the messagesLiveData instance.
     */
    private final MutableLiveData<List<Message>> messagesLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Stores the listenerRegistration instance.
     */
    private ListenerRegistration listenerRegistration;

    /**
     * Constructs a new ChatViewModel.
     *
     * @param app the application context
     */
    public ChatViewModel(@NonNull Application app) {
        super(app);
        messageRepository = new MessageRepository();
    }

    /**
     * Returns the list of messages in the conversation.
     *
     * @return LiveData containing a list of Message objects
     */
    public LiveData<List<Message>> getMessages() {
        return messagesLiveData;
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
     * Loads messages for the given chat ID and sets up a real-time
     * snapshot listener for new messages.
     *
     * @param chatId the conversation document ID
     */
    public void loadMessages(String chatId) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        // Remove any existing listener
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }

        listenerRegistration = messageRepository.listenForMessages(chatId,
                messages -> {
                    List<Message> sorted = messages != null
                            ? messages : new ArrayList<>();
                    sorted.sort((a, b) -> {
                        if (a.getSentAt() == null) return -1;
                        if (b.getSentAt() == null) return 1;
                        return a.getSentAt().compareTo(b.getSentAt());
                    });
                    messagesLiveData.postValue(sorted);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load messages.");
                });
    }

    /**
     * Sends a message in the specified conversation.
     *
     * @param chatId  the conversation document ID
     * @param message the Message object to send
     */
    public void sendMessage(String chatId, Message message) {
        errorLiveData.setValue(null);

        messageRepository.sendMessage(chatId, message,
                aVoid -> {
                    // Message will appear via the real-time listener
                },
                error -> errorLiveData.postValue("Failed to send message."));
    }

    /**
     * Marks all messages in the conversation as read for the given user.
     *
     * @param chatId the conversation document ID
     * @param userId the current user ID
     */
    public void markAsRead(String chatId, String userId) {
        messageRepository.markMessagesAsRead(chatId, userId,
                aVoid -> {
                    // Silent success
                },
                error -> {
                    // Silent failure - non-critical operation
                });
    }

    /**
     * Stops the real-time listener. Call from Fragment's onDestroyView()
     * to avoid callbacks to a detached view.
     */
    public void stopListening() {
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }

    /**
     * Cleans up the real-time listener when the ViewModel is cleared.
     */
    @Override
    protected void onCleared() {
        super.onCleared();
        stopListening();
    }
}

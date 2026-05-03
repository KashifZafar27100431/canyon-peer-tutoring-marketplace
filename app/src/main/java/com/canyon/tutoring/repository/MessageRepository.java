/*
 * MessageRepository.java
 *
 * Purpose: Delegates to ChatRepository with method names expected by ViewModels
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-33, US-34, US-35, US-36
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Conversation;
import com.canyon.tutoring.model.Message;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

/**
 * Repository providing messaging operations. Delegates to ChatRepository
 * with method signatures expected by MessagesViewModel and ChatViewModel.
 */
public class MessageRepository extends BaseRepository {

    /**
     * Stores the chatRepository instance.
     */
    private final ChatRepository chatRepository;

    /**
     * Creates a new MessageRepository instance.
     */
    public MessageRepository() {
        super();
        chatRepository = new ChatRepository();
    }

    /**
     * Fetches all conversations for the given user.
     *
     * @param userId  the user's UID
     * @param success callback invoked with the list of conversations
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getConversations(String userId,
                                 OnSuccessListener<List<Conversation>> success,
                                 OnErrorListener error) {
        chatRepository.getConversations(userId, success, error);
    }

    /**
     * Attaches a real-time listener for messages in a conversation.
     *
     * @param chatId  the conversation document ID
     * @param success callback invoked with updated message list on each snapshot
     * @param error   callback invoked with a friendly error message on failure
     * @return a ListenerRegistration to remove the listener
     */
    public ListenerRegistration listenForMessages(String chatId,
                                                   OnSuccessListener<List<Message>> success,
                                                   OnErrorListener error) {
        return chatRepository.listenToMessages(chatId, success, error);
    }

    /**
     * Sends a message in the specified conversation.
     *
     * @param chatId  the conversation document ID
     * @param message the Message object to send
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void sendMessage(String chatId, Message message,
                            OnSuccessListener<Void> success,
                            OnErrorListener error) {
        chatRepository.sendMessage(chatId, message, success, error);
    }

    /**
     * Marks all messages in a conversation as read for the given user.
     *
     * @param chatId the conversation document ID
     * @param userId the current user's UID
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void markMessagesAsRead(String chatId, String userId,
                                   OnSuccessListener<Void> success,
                                   OnErrorListener error) {
        chatRepository.markAsRead(chatId, userId, success, error);
    }
}

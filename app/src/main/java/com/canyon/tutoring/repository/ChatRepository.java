/*
 * ChatRepository.java
 *
 * Purpose: Manages chat conversations and messages in Firestore
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-11, US-12
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Conversation;
import com.canyon.tutoring.model.Message;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for chat operations including conversation listing,
 * real-time message listening, sending messages, and marking as read.
 */
public class ChatRepository extends BaseRepository {

    /**
     * Creates a new ChatRepository instance.
     */
    public ChatRepository() {
        super();
    }

    ChatRepository(FirebaseFirestore db, FirebaseAuth auth) {
        super(db, auth);
    }

    /**
     * Fetches all conversations that include the given user as a participant,
     * sorted by lastMessageAt descending in Java.
     *
     * @param userId  the user's UID
     * @param success callback invoked with the sorted list of conversations
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getConversations(String userId,
                                 OnSuccessListener<List<Conversation>> success,
                                 OnErrorListener error) {
        db.collection(FirestoreConstants.CHATS)
                .whereArrayContains(FirestoreConstants.FIELD_PARTICIPANTS, userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Conversation> conversations = snapshotToConversations(snapshot, false);
                    // Backward compatibility: old data may still be under `conversations/participantIds`.
                    db.collection(FirestoreConstants.CONVERSATIONS)
                            .whereArrayContains("participantIds", userId)
                            .get()
                            .addOnSuccessListener(legacySnapshot -> {
                                List<Conversation> legacy = snapshotToConversations(legacySnapshot, true);
                                Map<String, Conversation> merged = new HashMap<>();
                                for (Conversation item : conversations) {
                                    if (item == null || item.getChatId() == null) continue;
                                    merged.put(item.getChatId(), item);
                                }
                                for (Conversation item : legacy) {
                                    if (item == null || item.getChatId() == null) continue;
                                    merged.putIfAbsent(item.getChatId(), item);
                                }
                                List<Conversation> all = new ArrayList<>(merged.values());
                                sortByLatest(all);
                                enrichMissingParticipantNames(userId, all, success);
                            })
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Attaches a real-time listener to the messages subcollection of a chat,
     * ordered by sentAt ascending. This is a subcollection query so orderBy
     * alone is safe without a composite index.
     *
     * @param chatId  the chat document ID
     * @param success callback invoked with updated message list on each snapshot
     * @param error   callback invoked with a friendly error message on failure
     * @return a ListenerRegistration that can be used to remove the listener
     */
    public ListenerRegistration listenToMessages(String chatId,
                                                  OnSuccessListener<List<Message>> success,
                                                  OnErrorListener error) {
        return db.collection(FirestoreConstants.CHATS)
                .document(chatId)
                .collection(FirestoreConstants.MESSAGES)
                .orderBy(FirestoreConstants.FIELD_SENT_AT, Query.Direction.ASCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        error.onError(mapError(e));
                        return;
                    }
                    if (snapshot != null) {
                        List<Message> messages = snapshot.toObjects(Message.class);
                        List<com.google.firebase.firestore.DocumentSnapshot> docs = snapshot.getDocuments();
                        for (int i = 0; i < docs.size() && i < messages.size(); i++) {
                            Message message = messages.get(i);
                            if (message.getMessageId() == null || message.getMessageId().trim().isEmpty()) {
                                message.setMessageId(docs.get(i).getId());
                            }
                        }
                        success.onSuccess(messages);
                    }
                });
    }

    /**
     * Sends a message in a chat conversation. Adds the message to the messages
     * subcollection and updates the conversation's last message metadata.
     *
     * @param chatId  the chat document ID
     * @param message the Message object to send
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void sendMessage(String chatId, Message message,
                            OnSuccessListener<Void> success,
                            OnErrorListener error) {
        if (message == null) {
            error.onError("An unexpected error occurred.");
            return;
        }

        message.setSentAt(Timestamp.now());

        db.collection(FirestoreConstants.CHATS)
                .document(chatId)
                .collection(FirestoreConstants.MESSAGES)
                .add(message)
                .addOnSuccessListener(docRef -> {
                    upsertChatHeaderOnSend(chatId, message, success, error);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private void upsertChatHeaderOnSend(String chatId,
                                        Message message,
                                        OnSuccessListener<Void> success,
                                        OnErrorListener error) {
        db.collection(FirestoreConstants.CHATS)
                .document(chatId)
                .get()
                .addOnSuccessListener(chatDoc -> {
                    List<String> participants = getParticipants(chatDoc);
                    if (participants.isEmpty()) {
                        participants = participantsFromChatId(chatId);
                    }
                    String senderId = message.getSenderId() != null ? message.getSenderId() : "";
                    String otherUserId = "";
                    for (String participant : participants) {
                        if (participant != null && !participant.equals(senderId)) {
                            otherUserId = participant;
                            break;
                        }
                    }

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("chatId", chatId);
                    updates.put(FirestoreConstants.FIELD_LAST_MESSAGE,
                            message.getContent() != null ? message.getContent() : "");
                    updates.put(FirestoreConstants.FIELD_LAST_MESSAGE_AT, message.getSentAt());
                    updates.put(FirestoreConstants.FIELD_LAST_MESSAGE_BY, senderId);
                    updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
                    if (!senderId.trim().isEmpty()) {
                        updates.put("unreadCount." + senderId, 0);
                    }
                    if (!otherUserId.trim().isEmpty()) {
                        Long existingUnread = chatDoc.getLong("unreadCount." + otherUserId);
                        long nextUnread = (existingUnread != null ? existingUnread : 0L) + 1L;
                        updates.put("unreadCount." + otherUserId, nextUnread);
                    }

                    if (chatDoc.exists()) {
                        db.collection(FirestoreConstants.CHATS)
                                .document(chatId)
                                .update(updates)
                                .addOnSuccessListener(success::onSuccess)
                                .addOnFailureListener(e -> error.onError(mapError(e)));
                        return;
                    }

                    Map<String, Object> create = new HashMap<>();
                    create.put("chatId", chatId);
                    create.put(FirestoreConstants.FIELD_PARTICIPANTS, participants);
                    create.put("participantNames", new HashMap<String, String>());
                    create.put("participantPhotos", new HashMap<String, String>());
                    Map<String, Integer> unread = new HashMap<>();
                    if (!senderId.trim().isEmpty()) {
                        unread.put(senderId, 0);
                    }
                    if (!otherUserId.trim().isEmpty()) {
                        unread.put(otherUserId, 1);
                    }
                    create.put("unreadCount", unread);
                    create.put(FirestoreConstants.FIELD_CREATED_AT, Timestamp.now());
                    create.putAll(updates);
                    db.collection(FirestoreConstants.CHATS)
                            .document(chatId)
                            .set(create, SetOptions.merge())
                            .addOnSuccessListener(success::onSuccess)
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Marks all unread messages in a chat as read for the given user.
     *
     * @param chatId  the chat document ID
     * @param userId  the user's UID (messages NOT sent by this user will be marked read)
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void markAsRead(String chatId, String userId,
                           OnSuccessListener<Void> success,
                           OnErrorListener error) {
        db.collection(FirestoreConstants.CHATS)
                .document(chatId)
                .collection(FirestoreConstants.MESSAGES)
                .whereEqualTo(FirestoreConstants.FIELD_IS_READ, false)
                .get()
                .addOnSuccessListener(snapshot -> {
                    WriteBatch batch = db.batch();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        String senderId = doc.getString(FirestoreConstants.FIELD_SENDER_ID);
                        if (senderId != null && !senderId.equals(userId)) {
                            batch.update(doc.getReference(), FirestoreConstants.FIELD_IS_READ, true);
                        }
                    }
                    batch.commit()
                            .addOnSuccessListener(v -> resetUnreadForUser(chatId, userId, success, error))
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private void resetUnreadForUser(String chatId,
                                    String userId,
                                    OnSuccessListener<Void> success,
                                    OnErrorListener error) {
        db.collection(FirestoreConstants.CHATS)
                .document(chatId)
                .update(
                        FieldPath.of("unreadCount", userId), 0,
                        FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now())
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> {
                    Map<String, Object> unread = new HashMap<>();
                    unread.put(userId, 0);
                    Map<String, Object> fallback = new HashMap<>();
                    fallback.put("chatId", chatId);
                    fallback.put("unreadCount", unread);
                    fallback.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
                    db.collection(FirestoreConstants.CHATS)
                            .document(chatId)
                            .set(fallback, SetOptions.merge())
                            .addOnSuccessListener(success::onSuccess)
                            .addOnFailureListener(err -> error.onError(mapError(err)));
                });
    }

    private void sortByLatest(List<Conversation> conversations) {
        conversations.sort((a, b) -> {
            Timestamp ta = a.getLastMessageAt();
            Timestamp tb = b.getLastMessageAt();
            if (tb == null && ta == null) return 0;
            if (tb == null) return -1;
            if (ta == null) return 1;
            return tb.compareTo(ta);
        });
    }

    private List<Conversation> snapshotToConversations(QuerySnapshot snapshot, boolean legacy) {
        List<Conversation> list = new ArrayList<>();
        if (snapshot == null) return list;

        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            Conversation item = doc.toObject(Conversation.class);
            if (item == null) item = new Conversation();
            if (item.getChatId() == null || item.getChatId().trim().isEmpty()) {
                item.setChatId(doc.getId());
            }

            if (legacy && (item.getParticipants() == null || item.getParticipants().isEmpty())) {
                Object legacyParticipants = doc.get("participantIds");
                if (legacyParticipants instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<String> participants = (List<String>) legacyParticipants;
                    item.setParticipants(participants);
                }
            }

            if (item.getParticipantNames() == null || item.getParticipantNames().isEmpty()) {
                item.setParticipantNames(new HashMap<>());
            }
            if (item.getParticipantPhotos() == null || item.getParticipantPhotos().isEmpty()) {
                item.setParticipantPhotos(new HashMap<>());
            }
            if (item.getUnreadCount() == null || item.getUnreadCount().isEmpty()) {
                item.setUnreadCount(new HashMap<>());
            }
            list.add(item);
        }
        return list;
    }

    private List<String> getParticipants(DocumentSnapshot doc) {
        Object raw = doc.get(FirestoreConstants.FIELD_PARTICIPANTS);
        if (raw instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> participants = (List<String>) raw;
            return participants;
        }
        Object legacy = doc.get("participantIds");
        if (legacy instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> participants = (List<String>) legacy;
            return participants;
        }
        return new ArrayList<>();
    }

    private List<String> participantsFromChatId(String chatId) {
        List<String> participants = new ArrayList<>();
        if (chatId == null || chatId.trim().isEmpty()) return participants;
        String[] parts = chatId.split("_");
        if (parts.length == 2) {
            participants.add(parts[0]);
            participants.add(parts[1]);
        }
        return participants;
    }

    private void enrichMissingParticipantNames(String currentUserId,
                                               List<Conversation> conversations,
                                               OnSuccessListener<List<Conversation>> success) {
        if (conversations == null || conversations.isEmpty()) {
            success.onSuccess(conversations);
            return;
        }

        Map<String, Task<DocumentSnapshot>> lookupTasks = new HashMap<>();
        for (Conversation conversation : conversations) {
            if (conversation == null) continue;
            String otherId = conversation.getOtherParticipantId(currentUserId);
            String otherName = conversation.getOtherParticipantName(currentUserId);
            if (otherId == null || otherId.trim().isEmpty()) continue;
            if (otherName != null && !otherName.trim().isEmpty()) continue;
            if (!lookupTasks.containsKey(otherId)) {
                Task<DocumentSnapshot> task = db.collection(FirestoreConstants.USERS)
                        .document(otherId)
                        .get();
                lookupTasks.put(otherId, task);
            }
        }

        if (lookupTasks.isEmpty()) {
            success.onSuccess(conversations);
            return;
        }

        Tasks.whenAllComplete(new ArrayList<>(lookupTasks.values()))
                .addOnSuccessListener(unused -> {
                    Map<String, String> resolved = new HashMap<>();
                    for (Map.Entry<String, Task<DocumentSnapshot>> entry : lookupTasks.entrySet()) {
                        String uid = entry.getKey();
                        Task<DocumentSnapshot> task = entry.getValue();
                        String name = "";
                        if (task != null && task.isSuccessful()) {
                            DocumentSnapshot userDoc = task.getResult();
                            if (userDoc != null && userDoc.exists()) {
                                name = resolveUserDisplayName(uid, userDoc);
                            }
                        }
                        if (name.trim().isEmpty()) {
                            name = uid;
                        }
                        resolved.put(uid, name);
                    }

                    for (Conversation conversation : conversations) {
                        if (conversation == null) continue;
                        String otherId = conversation.getOtherParticipantId(currentUserId);
                        if (otherId == null || otherId.trim().isEmpty()) continue;
                        String existing = conversation.getOtherParticipantName(currentUserId);
                        if (existing != null && !existing.trim().isEmpty()) continue;

                        Map<String, String> names = conversation.getParticipantNames();
                        if (names == null) {
                            names = new HashMap<>();
                            conversation.setParticipantNames(names);
                        }
                        String resolvedName = resolved.get(otherId);
                        if (resolvedName != null && !resolvedName.trim().isEmpty()) {
                            names.put(otherId, resolvedName);
                        }
                    }
                    success.onSuccess(conversations);
                })
                .addOnFailureListener(e -> success.onSuccess(conversations));
    }

    private String resolveUserDisplayName(String uid, DocumentSnapshot userDoc) {
        String displayName = userDoc.getString(FirestoreConstants.FIELD_DISPLAY_NAME);
        if (displayName != null && !displayName.trim().isEmpty()) {
            return displayName.trim();
        }
        String first = userDoc.getString(FirestoreConstants.FIELD_FIRST_NAME);
        String last = userDoc.getString(FirestoreConstants.FIELD_LAST_NAME);
        if (first != null && !first.trim().isEmpty()) {
            String full = first.trim() + " " + (last != null ? last.trim() : "");
            return full.trim();
        }
        String email = userDoc.getString(FirestoreConstants.FIELD_EMAIL);
        if (email != null && !email.trim().isEmpty()) {
            return email.trim();
        }
        return uid != null ? uid : "";
    }
}

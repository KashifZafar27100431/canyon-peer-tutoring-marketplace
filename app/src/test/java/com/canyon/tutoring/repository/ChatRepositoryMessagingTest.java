package com.canyon.tutoring.repository;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.canyon.tutoring.model.Message;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
public class ChatRepositoryMessagingTest {
    @Mock private FirebaseFirestore db;
    @Mock private FirebaseAuth auth;
    @Mock private CollectionReference chatsCollection;
    @Mock private CollectionReference messagesCollection;
    @Mock private DocumentReference chatRef;
    @Mock private DocumentReference messageRef;
    @Mock private DocumentSnapshot chatDoc;
    @Mock private Query unreadQuery;
    @Mock private QuerySnapshot unreadSnapshot;
    @Mock private QueryDocumentSnapshot studentMessageDoc;
    @Mock private QueryDocumentSnapshot tutorMessageDoc;
    @Mock private DocumentReference studentMessageRef;
    @Mock private DocumentReference tutorMessageRef;
    @Mock private WriteBatch batch;

    private ChatRepository repository;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        repository = new ChatRepository(db, auth);

        when(db.collection(FirestoreConstants.CHATS)).thenReturn(chatsCollection);
        when(chatsCollection.document("student-1_tutor-1")).thenReturn(chatRef);
        when(chatRef.collection(FirestoreConstants.MESSAGES)).thenReturn(messagesCollection);
        when(messagesCollection.add(any(Message.class))).thenReturn(Tasks.forResult(messageRef));
        when(chatRef.get()).thenReturn(Tasks.forResult(chatDoc));
    }

    @Test
    public void sendMessage_existingChatUpdatesPreviewAndUnreadForTutorRecipient() {
        when(chatDoc.exists()).thenReturn(true);
        when(chatDoc.get(FirestoreConstants.FIELD_PARTICIPANTS))
                .thenReturn(Arrays.asList("student-1", "tutor-1"));
        when(chatDoc.getLong("unreadCount.tutor-1")).thenReturn(2L);
        when(chatRef.update(anyMap())).thenReturn(Tasks.forResult(null));

        Message message = messageFromStudent("Can we review integrals?");
        List<Void> successes = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        repository.sendMessage("student-1_tutor-1", message, successes::add, errors::add);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();

        assertThat(message.getSentAt()).isNotNull();
        assertThat(errors).isEmpty();
        assertThat(successes).hasSize(1);

        ArgumentCaptor<Map<String, Object>> updateCaptor = mapCaptor();
        verify(chatRef).update(updateCaptor.capture());
        Map<String, Object> update = updateCaptor.getValue();
        assertThat(update).containsEntry(FirestoreConstants.FIELD_LAST_MESSAGE,
                "Can we review integrals?");
        assertThat(update).containsEntry(FirestoreConstants.FIELD_LAST_MESSAGE_BY, "student-1");
        assertThat(update).containsEntry("unreadCount.student-1", 0);
        assertThat(update).containsEntry("unreadCount.tutor-1", 3L);
    }

    @Test
    public void sendMessage_newChatDerivesBothParticipantsAndMarksTutorUnread() {
        when(chatDoc.exists()).thenReturn(false);
        when(chatDoc.get(FirestoreConstants.FIELD_PARTICIPANTS)).thenReturn(null);
        when(chatRef.set(anyMap(), any(SetOptions.class))).thenReturn(Tasks.forResult(null));

        List<String> errors = new ArrayList<>();

        repository.sendMessage("student-1_tutor-1", messageFromStudent("Hello"),
                ignored -> {}, errors::add);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();

        assertThat(errors).isEmpty();
        ArgumentCaptor<Map<String, Object>> createCaptor = mapCaptor();
        verify(chatRef).set(createCaptor.capture(), any(SetOptions.class));
        Map<String, Object> created = createCaptor.getValue();
        assertThat((List<String>) created.get(FirestoreConstants.FIELD_PARTICIPANTS))
                .containsExactly("student-1", "tutor-1").inOrder();
        assertThat((Map<String, Integer>) created.get("unreadCount"))
                .containsEntry("tutor-1", 1);
        assertThat((Map<String, Integer>) created.get("unreadCount"))
                .containsEntry("student-1", 0);
    }

    @Test
    public void markAsRead_marksOnlyMessagesSentByOtherParticipantAndClearsTutorUnread() {
        when(messagesCollection.whereEqualTo(FirestoreConstants.FIELD_IS_READ, false))
                .thenReturn(unreadQuery);
        when(unreadQuery.get()).thenReturn(Tasks.forResult(unreadSnapshot));
        Iterator<QueryDocumentSnapshot> docs =
                Arrays.asList(studentMessageDoc, tutorMessageDoc).iterator();
        when(unreadSnapshot.iterator()).thenReturn(docs);
        when(db.batch()).thenReturn(batch);
        when(batch.update(any(DocumentReference.class), anyString(), any())).thenReturn(batch);
        when(batch.commit()).thenReturn(Tasks.forResult(null));
        when(studentMessageDoc.getString(FirestoreConstants.FIELD_SENDER_ID)).thenReturn("student-1");
        when(studentMessageDoc.getReference()).thenReturn(studentMessageRef);
        when(tutorMessageDoc.getString(FirestoreConstants.FIELD_SENDER_ID)).thenReturn("tutor-1");
        when(tutorMessageDoc.getReference()).thenReturn(tutorMessageRef);
        when(chatRef.update(any(FieldPath.class), eq(0), eq(FirestoreConstants.FIELD_UPDATED_AT),
                any(Timestamp.class))).thenReturn(Tasks.forResult(null));

        List<Void> successes = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        repository.markAsRead("student-1_tutor-1", "tutor-1", successes::add, errors::add);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();

        verify(batch, times(1)).update(studentMessageRef,
                FirestoreConstants.FIELD_IS_READ, true);
        verify(batch, never()).update(tutorMessageRef, FirestoreConstants.FIELD_IS_READ, true);
        assertThat(errors).isEmpty();
        assertThat(successes).hasSize(1);
    }

    private Message messageFromStudent(String content) {
        Message message = new Message();
        message.setSenderId("student-1");
        message.setSenderName("Sam Student");
        message.setContent(content);
        return message;
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<Map<String, Object>> mapCaptor() {
        return ArgumentCaptor.forClass(Map.class);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> anyMap() {
        return any(Map.class);
    }
}

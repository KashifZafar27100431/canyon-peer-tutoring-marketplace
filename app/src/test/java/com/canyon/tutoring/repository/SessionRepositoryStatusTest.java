package com.canyon.tutoring.repository;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.canyon.tutoring.model.Notification;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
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
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
public class SessionRepositoryStatusTest {
    @Mock private FirebaseFirestore db;
    @Mock private FirebaseAuth auth;
    @Mock private NotificationRepository notificationRepository;
    @Mock private ReceiptRepository receiptRepository;
    @Mock private CollectionReference sessionsCollection;
    @Mock private CollectionReference slotLocksCollection;
    @Mock private DocumentReference sessionRef;
    @Mock private DocumentReference slotRef;
    @Mock private DocumentSnapshot sessionDoc;
    @Mock private WriteBatch batch;

    private SessionRepository repository;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        repository = new SessionRepository(db, auth, notificationRepository, receiptRepository);

        when(db.collection(FirestoreConstants.SESSIONS)).thenReturn(sessionsCollection);
        when(db.collection(FirestoreConstants.SLOT_LOCKS)).thenReturn(slotLocksCollection);
        when(sessionsCollection.document("session-1")).thenReturn(sessionRef);
        when(sessionRef.get()).thenReturn(Tasks.forResult(sessionDoc));
        when(sessionRef.update(anyMap())).thenReturn(Tasks.forResult(null));

        when(slotLocksCollection.document(anyString())).thenReturn(slotRef);
        when(db.batch()).thenReturn(batch);
        when(batch.delete(any(DocumentReference.class))).thenReturn(batch);
        when(batch.commit()).thenReturn(Tasks.forResult(null));
    }

    @Test
    public void updateStatus_pendingToConfirmed_notifiesStudentAndUpdatesSession() {
        Session session = baseSession(FirestoreConstants.STATUS_PENDING);
        session.setTutorName("Taylor Tutor");
        when(sessionDoc.exists()).thenReturn(true);
        when(sessionDoc.getId()).thenReturn("session-1");
        when(sessionDoc.toObject(Session.class)).thenReturn(session);

        List<Void> successes = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        repository.updateStatus("session-1", FirestoreConstants.STATUS_CONFIRMED,
                successes::add, errors::add);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();

        ArgumentCaptor<Map<String, Object>> updateCaptor = mapCaptor();
        verify(sessionRef, times(2)).update(updateCaptor.capture());
        assertThat(hasUpdate(updateCaptor.getAllValues(),
                FirestoreConstants.FIELD_STATUS,
                FirestoreConstants.STATUS_CONFIRMED)).isTrue();
        assertThat(errors).isEmpty();
        assertThat(successes).hasSize(1);

        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).createNotification(notificationCaptor.capture());
        Notification notification = notificationCaptor.getValue();
        assertThat(notification.getUserId()).isEqualTo("student-1");
        assertThat(notification.getType()).isEqualTo("session_confirmed");
        assertThat(notification.getBody()).contains("Taylor Tutor");
    }

    @Test
    public void updateStatus_pendingToCompleted_isRejectedBeforeWrite() {
        when(sessionDoc.exists()).thenReturn(true);
        when(sessionDoc.toObject(Session.class)).thenReturn(baseSession(FirestoreConstants.STATUS_PENDING));

        List<String> errors = new ArrayList<>();

        repository.updateStatus("session-1", FirestoreConstants.STATUS_COMPLETED,
                ignored -> {}, errors::add);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();

        assertThat(errors).containsExactly("This status change is not allowed.");
        verify(sessionRef, never()).update(anyMap());
        verify(notificationRepository, never()).createNotification(any(Notification.class));
    }

    @Test
    public void updateStatus_terminalSession_isRejectedBeforeWrite() {
        when(sessionDoc.exists()).thenReturn(true);
        when(sessionDoc.toObject(Session.class)).thenReturn(baseSession(FirestoreConstants.STATUS_CANCELLED));

        List<String> errors = new ArrayList<>();

        repository.updateStatus("session-1", FirestoreConstants.STATUS_CONFIRMED,
                ignored -> {}, errors::add);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();

        assertThat(errors).containsExactly("This session can no longer be updated.");
        verify(sessionRef, never()).update(anyMap());
    }

    @Test
    public void updateStatus_confirmedToCancelled_notifiesTutorAndReleasesSlotLocks() {
        Session session = baseSession(FirestoreConstants.STATUS_CONFIRMED);
        session.setStudentName("Sam Student");
        session.setDurationMinutes(60);
        session.setScheduledAt(futureTimestamp());
        when(sessionDoc.exists()).thenReturn(true);
        when(sessionDoc.getId()).thenReturn("session-1");
        when(sessionDoc.toObject(Session.class)).thenReturn(session);

        List<String> errors = new ArrayList<>();

        repository.updateStatus("session-1", FirestoreConstants.STATUS_CANCELLED,
                ignored -> {}, errors::add);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();

        assertThat(errors).isEmpty();
        verify(batch, times(2)).delete(slotRef);

        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).createNotification(notificationCaptor.capture());
        Notification notification = notificationCaptor.getValue();
        assertThat(notification.getUserId()).isEqualTo("tutor-1");
        assertThat(notification.getType()).isEqualTo("session_cancelled");
        assertThat(notification.getBody()).contains("Sam Student");
    }

    private Session baseSession(String status) {
        Session session = new Session();
        session.setSessionId("session-1");
        session.setStudentId("student-1");
        session.setStudentFirstName("Sam");
        session.setTutorId("tutor-1");
        session.setTutorFirstName("Taylor");
        session.setSubject("Math");
        session.setStatus(status);
        return session;
    }

    private Timestamp futureTimestamp() {
        Calendar calendar = Calendar.getInstance(Locale.US);
        calendar.add(Calendar.DAY_OF_YEAR, 2);
        calendar.set(Calendar.HOUR_OF_DAY, 10);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return new Timestamp(calendar.getTime());
    }

    private boolean hasUpdate(List<Map<String, Object>> updates, String key, Object value) {
        for (Map<String, Object> update : updates) {
            if (value.equals(update.get(key))) {
                return true;
            }
        }
        return false;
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

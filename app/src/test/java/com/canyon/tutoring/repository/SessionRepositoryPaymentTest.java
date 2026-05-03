package com.canyon.tutoring.repository;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.canyon.tutoring.util.FirestoreConstants;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
public class SessionRepositoryPaymentTest {
    @Mock private FirebaseFirestore db;
    @Mock private FirebaseAuth auth;
    @Mock private NotificationRepository notificationRepository;
    @Mock private ReceiptRepository receiptRepository;
    @Mock private CollectionReference usersCollection;
    @Mock private CollectionReference sessionsCollection;
    @Mock private CollectionReference transactionsCollection;
    @Mock private DocumentReference studentRef;
    @Mock private DocumentReference sessionRef;
    @Mock private DocumentReference transactionRef;
    @Mock private DocumentSnapshot studentDoc;
    @Mock private DocumentSnapshot sessionDoc;
    @Mock private com.google.firebase.firestore.Transaction firestoreTransaction;

    private SessionRepository repository;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        repository = new SessionRepository(db, auth, notificationRepository, receiptRepository);

        when(db.collection(FirestoreConstants.USERS)).thenReturn(usersCollection);
        when(db.collection(FirestoreConstants.SESSIONS)).thenReturn(sessionsCollection);
        when(db.collection(FirestoreConstants.TRANSACTIONS)).thenReturn(transactionsCollection);
        when(usersCollection.document("student-1")).thenReturn(studentRef);
        when(sessionsCollection.document("session-1")).thenReturn(sessionRef);
        when(transactionsCollection.add(anyMap())).thenReturn(Tasks.forResult(transactionRef));
        when(transactionRef.getId()).thenReturn("transaction-1");
        when(transactionRef.update(eq(FirestoreConstants.FIELD_TRANSACTION_ID), anyString()))
                .thenReturn(Tasks.forResult(null));

        when(firestoreTransaction.get(studentRef)).thenReturn(studentDoc);
        when(firestoreTransaction.get(sessionRef)).thenReturn(sessionDoc);
        when(firestoreTransaction.update(eq(studentRef), eq("walletBalance"), any()))
                .thenReturn(firestoreTransaction);
        when(firestoreTransaction.update(eq(sessionRef), anyMap()))
                .thenReturn(firestoreTransaction);
    }

    @Test
    public void payForSession_withSufficientWallet_confirmsSessionAndCreatesStudentTutorLedger() {
        runTransactionsAgainstMock();
        when(studentDoc.getDouble("walletBalance")).thenReturn(100.0);
        when(sessionDoc.exists()).thenReturn(true);
        when(sessionDoc.getBoolean(FirestoreConstants.FIELD_IS_PAID)).thenReturn(false);

        List<Void> successes = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        repository.payForSession("session-1", "student-1", "tutor-1", 45.0,
                successes::add, errors::add);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();

        verify(firestoreTransaction).update(studentRef, "walletBalance", 55.0);
        ArgumentCaptor<Map<String, Object>> sessionUpdateCaptor = mapCaptor();
        verify(firestoreTransaction).update(eq(sessionRef), sessionUpdateCaptor.capture());
        assertThat(sessionUpdateCaptor.getValue())
                .containsEntry(FirestoreConstants.FIELD_IS_PAID, true);
        assertThat(sessionUpdateCaptor.getValue())
                .containsEntry(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_CONFIRMED);
        assertThat(sessionUpdateCaptor.getValue())
                .containsEntry(FirestoreConstants.FIELD_PAYMENT_STATUS, FirestoreConstants.PAYMENT_HELD);

        ArgumentCaptor<Map<String, Object>> transactionCaptor = mapCaptor();
        verify(transactionsCollection, times(2)).add(transactionCaptor.capture());
        List<Map<String, Object>> records = transactionCaptor.getAllValues();

        assertThat(containsTransaction(records, "student-1",
                FirestoreConstants.TX_SESSION_PAYMENT,
                FirestoreConstants.STATUS_COMPLETED)).isTrue();
        assertThat(containsTransaction(records, "tutor-1",
                FirestoreConstants.TX_SESSION_EARNING_PENDING,
                FirestoreConstants.STATUS_PENDING)).isTrue();
        assertThat(errors).isEmpty();
        assertThat(successes).hasSize(1);
    }

    @Test
    public void payForSession_withInsufficientWallet_returnsFriendlyErrorAndDoesNotWriteLedger() {
        runTransactionsAgainstMock();
        when(studentDoc.getDouble("walletBalance")).thenReturn(20.0);
        when(sessionDoc.exists()).thenReturn(true);
        when(sessionDoc.getBoolean(FirestoreConstants.FIELD_IS_PAID)).thenReturn(false);

        List<String> errors = new ArrayList<>();

        repository.payForSession("session-1", "student-1", "tutor-1", 45.0,
                ignored -> {}, errors::add);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();

        assertThat(errors).containsExactly("Insufficient wallet balance. Please top up your wallet.");
        verify(transactionsCollection, never()).add(anyMap());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void runTransactionsAgainstMock() {
        when(db.runTransaction(any(com.google.firebase.firestore.Transaction.Function.class)))
                .thenAnswer(invocation -> {
                    com.google.firebase.firestore.Transaction.Function function = invocation.getArgument(0);
                    try {
                        Object result = function.apply(firestoreTransaction);
                        return Tasks.forResult(result);
                    } catch (FirebaseFirestoreException e) {
                        return Tasks.forException(e);
                    }
                });
    }

    private boolean containsTransaction(List<Map<String, Object>> records,
                                        String userId,
                                        String type,
                                        String status) {
        for (Map<String, Object> record : records) {
            if (userId.equals(record.get(FirestoreConstants.FIELD_USER_ID))
                    && type.equals(record.get(FirestoreConstants.FIELD_TYPE))
                    && status.equals(record.get(FirestoreConstants.FIELD_STATUS))
                    && Double.valueOf(45.0).equals(record.get(FirestoreConstants.FIELD_AMOUNT))
                    && "session-1".equals(record.get(FirestoreConstants.FIELD_SESSION_ID))) {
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

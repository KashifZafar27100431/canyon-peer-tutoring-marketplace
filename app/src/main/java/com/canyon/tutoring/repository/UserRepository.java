/*
 * UserRepository.java
 *
 * Purpose: Manages user profile CRUD operations and real-time listeners in Firestore
 * Layer:   Repository
 * Pattern: Repository
 *
 * User Stories: US-01, US-02, US-10, US-15
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.repository;

import com.canyon.tutoring.model.Notification;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.util.FirestoreConstants;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for user profile operations including fetching, saving,
 * field updates, real-time listening, and admin actions.
 */
public class UserRepository extends BaseRepository {
    private final NotificationRepository notificationRepository;

    /**
     * Creates a new UserRepository instance.
     */
    public UserRepository() {
        super();
        notificationRepository = new NotificationRepository();
    }

    /**
     * Fetches a user document by UID.
     *
     * @param uid     the user's UID
     * @param success callback invoked with the User object on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getUserById(String uid,
                            OnSuccessListener<User> success,
                            OnErrorListener error) {
        db.collection(FirestoreConstants.USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        User user = doc.toObject(User.class);
                        success.onSuccess(user);
                    } else {
                        // Doc missing — auto-create from current Firebase Auth user
                        FirebaseUser fbUser = FirebaseAuth.getInstance().getCurrentUser();
                        if (fbUser != null && uid.equals(fbUser.getUid())) {
                            User newUser = buildUserFromAuth(fbUser);
                            saveUser(newUser,
                                    aVoid -> success.onSuccess(newUser),
                                    error);
                        } else {
                            error.onError("The requested item was not found.");
                        }
                    }
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Builds a minimal User from a FirebaseUser, inferring role from email.
     *
     * @param fbUser the authenticated Firebase user
     * @return a User object populated from Auth data
     */
    private User buildUserFromAuth(FirebaseUser fbUser) {
        User user = new User();
        user.setUid(fbUser.getUid());
        String email = fbUser.getEmail() != null ? fbUser.getEmail() : "";
        user.setEmail(email);
        user.setActive(true);
        user.setCreatedAt(Timestamp.now());

        String displayName = fbUser.getDisplayName();
        if (displayName != null && !displayName.isEmpty()) {
            String[] parts = displayName.split(" ", 2);
            user.setFirstName(parts[0]);
            user.setLastName(parts.length > 1 ? parts[1] : "");
        } else {
            user.setFirstName("User");
            user.setLastName("");
        }

        // Infer role from email prefix for test accounts
        String role;
        if (email.toLowerCase().endsWith("@lums.edu.pk")) role = "advisor";
        else if (email.contains("tutor"))       role = "tutor";
        else if (email.contains("parent")) role = "parent";
        else if (email.contains("admin"))  role = "admin";
        else                               role = "student";
        user.setPrimaryRole(role);

        return user;
    }

    /**
     * Saves (creates or overwrites) a user document in Firestore.
     * Automatically sets the updatedAt timestamp.
     *
     * @param user    the User object to save
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void saveUser(User user,
                         OnSuccessListener<Void> success,
                         OnErrorListener error) {
        if (user == null || user.getUid() == null) {
            error.onError("An unexpected error occurred.");
            return;
        }
        user.setUpdatedAt(Timestamp.now());
        db.collection(FirestoreConstants.USERS)
                .document(user.getUid())
                .set(user)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Updates a single field on a user document.
     *
     * @param uid     the user's UID
     * @param field   the field name to update
     * @param value   the new value
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void updateField(String uid, String field, Object value,
                            OnSuccessListener<Void> success,
                            OnErrorListener error) {
        Map<String, Object> updates = new HashMap<>();
        updates.put(field, value);
        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());

        db.collection(FirestoreConstants.USERS)
                .document(uid)
                .update(updates)
                .addOnSuccessListener(success::onSuccess)
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Attaches a real-time snapshot listener to the current user's document.
     *
     * @param uid     the user's UID to listen to
     * @param success callback invoked with updated User on each snapshot
     * @param error   callback invoked with a friendly error message on failure
     * @return a ListenerRegistration that can be used to remove the listener
     */
    public ListenerRegistration listenToCurrentUser(String uid,
                                                    OnSuccessListener<User> success,
                                                    OnErrorListener error) {
        return db.collection(FirestoreConstants.USERS)
                .document(uid)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        error.onError(mapError(e));
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        User user = snapshot.toObject(User.class);
                        success.onSuccess(user);
                    }
                });
    }

    /**
     * Fetches all user documents from Firestore.
     *
     * @param success callback invoked with the list of users
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getAllUsers(OnSuccessListener<List<User>> success,
                           OnErrorListener error) {
        db.collection(FirestoreConstants.USERS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<User> users = snapshot.toObjects(User.class);
                    success.onSuccess(users);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Suspends a user account by setting isActive to false.
     *
     * @param uid     the user's UID
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void suspendUser(String uid,
                            OnSuccessListener<Void> success,
                            OnErrorListener error) {
        updateField(uid, FirestoreConstants.FIELD_IS_ACTIVE, false, success, error);
    }

    /**
     * Activates a user account by setting isActive to true.
     *
     * @param uid     the user's UID
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void activateUser(String uid,
                             OnSuccessListener<Void> success,
                             OnErrorListener error) {
        updateField(uid, FirestoreConstants.FIELD_IS_ACTIVE, true, success, error);
    }

    /**
     * Alias for getUserById for ViewModel compatibility.
     *
     * @param uid     the user's UID
     * @param success callback invoked with the User object
     * @param error   callback invoked with a friendly error message on failure
     */
    public void getUser(String uid,
                        OnSuccessListener<User> success,
                        OnErrorListener error) {
        getUserById(uid, success, error);
    }

    /**
     * Updates a user document. Alias for saveUser for ViewModel compatibility.
     *
     * @param user    the User object with updated fields
     * @param success callback invoked on success
     * @param error   callback invoked with a friendly error message on failure
     */
    public void updateUser(User user,
                           OnSuccessListener<Void> success,
                           OnErrorListener error) {
        saveUser(user, success, error);
    }

    /**
     * Updates a user's active status.
     *
     * @param uid      the user's UID
     * @param isActive the new active status
     * @param success  callback invoked on success
     * @param error    callback invoked with a friendly error message on failure
     */
    public void updateUserActiveStatus(String uid, boolean isActive,
                                       OnSuccessListener<Void> success,
                                       OnErrorListener error) {
        updateField(uid, FirestoreConstants.FIELD_IS_ACTIVE, isActive, success, error);
    }

    /**
     * Fetches linked children from the users/{parentId}/children subcollection.
     *
     * @param parentId the parent user ID
     * @param success  callback invoked with the list of child data maps
     * @param error    callback invoked with a friendly error message on failure
     */
    public void getChildren(String parentId,
                            OnSuccessListener<List<Map<String, Object>>> success,
                            OnErrorListener error) {
        db.collection(FirestoreConstants.USERS)
                .document(parentId)
                .collection("children")
                .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_ACTIVE)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Map<String, Object>> children = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        Map<String, Object> child = new HashMap<>(doc.getData());
                        String childUid = firstNonEmpty(
                                child.get(FirestoreConstants.FIELD_CHILD_UID),
                                child.get(FirestoreConstants.FIELD_UID),
                                doc.getId());
                        child.put("linkId", doc.getId());
                        child.put(FirestoreConstants.FIELD_UID, childUid);
                        child.put(FirestoreConstants.FIELD_CHILD_UID, childUid);
                        children.add(child);
                    }
                    success.onSuccess(children);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Adds a child to the parent's linked children subcollection.
     *
     * @param parentId the parent user ID
     * @param child    a map containing the child data
     * @param success  callback invoked on success
     * @param error    callback invoked with a friendly error message on failure
     */
    public void addChild(String parentId, Map<String, Object> child,
                         OnSuccessListener<Void> success,
                         OnErrorListener error) {
        db.collection(FirestoreConstants.USERS)
                .document(parentId)
                .collection("children")
                .add(child)
                .addOnSuccessListener(docRef -> success.onSuccess(null))
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Creates a pending parent-child link request after validating the child email.
     */
    public void createParentLinkRequest(String parentUid,
                                        String childEmail,
                                        OnSuccessListener<Void> success,
                                        OnErrorListener error) {
        if (parentUid == null || parentUid.trim().isEmpty()
                || childEmail == null || childEmail.trim().isEmpty()) {
            error.onError("Please enter a valid child email.");
            return;
        }
        final String normalizedEmail = childEmail.trim();

        db.collection(FirestoreConstants.USERS)
                .document(parentUid)
                .get()
                .addOnSuccessListener(parentDoc -> {
                    if (!parentDoc.exists()) {
                        error.onError("Parent account was not found.");
                        return;
                    }

                    db.collection(FirestoreConstants.USERS)
                            .whereEqualTo(FirestoreConstants.FIELD_EMAIL, normalizedEmail)
                            .whereEqualTo(FirestoreConstants.FIELD_PRIMARY_ROLE, FirestoreConstants.ROLE_STUDENT)
                            .limit(1)
                            .get()
                            .addOnSuccessListener(childSnapshot -> {
                                if (childSnapshot.isEmpty()) {
                                    error.onError("No student account found with this email.");
                                    return;
                                }
                                DocumentSnapshot childDoc = childSnapshot.getDocuments().get(0);
                                String childUid = childDoc.getId();
                                if (parentUid.equals(childUid)) {
                                    error.onError("You cannot link your own account as a child.");
                                    return;
                                }
                                validateBeforeRequestCreate(
                                        parentUid, parentDoc, childUid, childDoc, normalizedEmail, success, error);
                            })
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Returns pending link requests for the given student uid.
     */
    public void getPendingParentLinkRequests(String childUid,
                                             OnSuccessListener<List<Map<String, Object>>> success,
                                             OnErrorListener error) {
        db.collection(FirestoreConstants.PARENT_LINK_REQUESTS)
                .whereEqualTo(FirestoreConstants.FIELD_CHILD_UID, childUid)
                .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_PENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Map<String, Object>> requests = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Map<String, Object> row = new HashMap<>();
                        if (doc.getData() != null) {
                            row.putAll(doc.getData());
                        }
                        row.put("id", doc.getId());
                        requests.add(row);
                    }
                    requests.sort((a, b) -> {
                        Timestamp ta = (Timestamp) a.get(FirestoreConstants.FIELD_CREATED_AT);
                        Timestamp tb = (Timestamp) b.get(FirestoreConstants.FIELD_CREATED_AT);
                        if (tb == null && ta == null) return 0;
                        if (tb == null) return -1;
                        if (ta == null) return 1;
                        return tb.compareTo(ta);
                    });
                    success.onSuccess(requests);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    /**
     * Accepts or rejects a parent link request for the student.
     */
    public void respondToParentLinkRequest(String requestId,
                                           String childUid,
                                           boolean accept,
                                           OnSuccessListener<Void> success,
                                           OnErrorListener error) {
        DocumentReference requestRef = db.collection(FirestoreConstants.PARENT_LINK_REQUESTS).document(requestId);
        requestRef.get()
                .addOnSuccessListener(requestDoc -> {
                    if (!requestDoc.exists()) {
                        error.onError("The requested item was not found.");
                        return;
                    }

                    String requestChildUid = requestDoc.getString(FirestoreConstants.FIELD_CHILD_UID);
                    String requestStatus = requestDoc.getString(FirestoreConstants.FIELD_STATUS);
                    if (requestChildUid == null || !requestChildUid.equals(childUid)) {
                        error.onError("You don't have permission for this action.");
                        return;
                    }
                    if (!FirestoreConstants.STATUS_PENDING.equals(requestStatus)) {
                        error.onError("This request has already been processed.");
                        return;
                    }

                    if (!accept) {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put(FirestoreConstants.FIELD_STATUS, "rejected");
                        updates.put("respondedAt", Timestamp.now());
                        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
                        requestRef.update(updates)
                                .addOnSuccessListener(aVoid -> success.onSuccess(null))
                                .addOnFailureListener(e -> error.onError(mapError(e)));
                        return;
                    }

                    String parentUid = safeText(requestDoc.getString(FirestoreConstants.FIELD_PARENT_UID));
                    if (parentUid.isEmpty()) {
                        error.onError("This request is invalid.");
                        return;
                    }

                    Timestamp now = Timestamp.now();
                    WriteBatch batch = db.batch();

                    Map<String, Object> requestUpdates = new HashMap<>();
                    requestUpdates.put(FirestoreConstants.FIELD_STATUS, "accepted");
                    requestUpdates.put("respondedAt", now);
                    requestUpdates.put(FirestoreConstants.FIELD_UPDATED_AT, now);
                    batch.update(requestRef, requestUpdates);

                    DocumentReference childLinkRef = db.collection(FirestoreConstants.USERS)
                            .document(parentUid)
                            .collection(FirestoreConstants.CHILDREN)
                            .document(childUid);
                    Map<String, Object> childLink = new HashMap<>();
                    childLink.put(FirestoreConstants.FIELD_CHILD_UID, childUid);
                    childLink.put(FirestoreConstants.FIELD_UID, childUid);
                    childLink.put(FirestoreConstants.FIELD_CHILD_NAME,
                            safeText(requestDoc.getString(FirestoreConstants.FIELD_CHILD_NAME), "Student"));
                    childLink.put(FirestoreConstants.FIELD_CHILD_EMAIL,
                            safeText(requestDoc.getString(FirestoreConstants.FIELD_CHILD_EMAIL)));
                    childLink.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_ACTIVE);
                    childLink.put(FirestoreConstants.FIELD_CREATED_AT, now);
                    childLink.put(FirestoreConstants.FIELD_UPDATED_AT, now);
                    batch.set(childLinkRef, childLink);

                    DocumentReference parentLinkRef = db.collection(FirestoreConstants.USERS)
                            .document(childUid)
                            .collection(FirestoreConstants.PARENTS)
                            .document(parentUid);
                    Map<String, Object> parentLink = new HashMap<>();
                    parentLink.put(FirestoreConstants.FIELD_PARENT_UID, parentUid);
                    parentLink.put(FirestoreConstants.FIELD_UID, parentUid);
                    parentLink.put(FirestoreConstants.FIELD_PARENT_NAME,
                            safeText(requestDoc.getString(FirestoreConstants.FIELD_PARENT_NAME), "Parent"));
                    parentLink.put(FirestoreConstants.FIELD_PARENT_EMAIL,
                            safeText(requestDoc.getString(FirestoreConstants.FIELD_PARENT_EMAIL)));
                    parentLink.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_ACTIVE);
                    parentLink.put(FirestoreConstants.FIELD_CREATED_AT, now);
                    parentLink.put(FirestoreConstants.FIELD_UPDATED_AT, now);
                    batch.set(parentLinkRef, parentLink);

                    batch.commit()
                            .addOnSuccessListener(aVoid -> success.onSuccess(null))
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private void validateBeforeRequestCreate(String parentUid,
                                             DocumentSnapshot parentDoc,
                                             String childUid,
                                             DocumentSnapshot childDoc,
                                             String childEmail,
                                             OnSuccessListener<Void> success,
                                             OnErrorListener error) {
        DocumentReference activeLinkRef = db.collection(FirestoreConstants.USERS)
                .document(parentUid)
                .collection(FirestoreConstants.CHILDREN)
                .document(childUid);
        activeLinkRef.get()
                .addOnSuccessListener(activeLinkDoc -> {
                    if (activeLinkDoc.exists()
                            && FirestoreConstants.STATUS_ACTIVE.equals(
                            activeLinkDoc.getString(FirestoreConstants.FIELD_STATUS))) {
                        error.onError("This student is already linked.");
                        return;
                    }

                    db.collection(FirestoreConstants.PARENT_LINK_REQUESTS)
                            .whereEqualTo(FirestoreConstants.FIELD_PARENT_UID, parentUid)
                            .whereEqualTo(FirestoreConstants.FIELD_CHILD_UID, childUid)
                            .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_PENDING)
                            .limit(1)
                            .get()
                            .addOnSuccessListener(snapshot -> {
                                if (!snapshot.isEmpty()) {
                                    error.onError("A pending request already exists.");
                                    return;
                                }
                                createPendingRequest(
                                        parentUid, parentDoc, childUid, childDoc, childEmail, success, error);
                            })
                            .addOnFailureListener(e -> error.onError(mapError(e)));
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private void createPendingRequest(String parentUid,
                                      DocumentSnapshot parentDoc,
                                      String childUid,
                                      DocumentSnapshot childDoc,
                                      String childEmail,
                                      OnSuccessListener<Void> success,
                                      OnErrorListener error) {
        Timestamp now = Timestamp.now();
        Map<String, Object> request = new HashMap<>();
        request.put(FirestoreConstants.FIELD_PARENT_UID, parentUid);
        request.put(FirestoreConstants.FIELD_PARENT_NAME, extractName(parentDoc, "Parent"));
        request.put(FirestoreConstants.FIELD_PARENT_EMAIL,
                safeText(parentDoc.getString(FirestoreConstants.FIELD_EMAIL)));
        request.put(FirestoreConstants.FIELD_CHILD_UID, childUid);
        request.put(FirestoreConstants.FIELD_CHILD_NAME, extractName(childDoc, "Student"));
        request.put(FirestoreConstants.FIELD_CHILD_EMAIL,
                safeText(childDoc.getString(FirestoreConstants.FIELD_EMAIL), childEmail));
        request.put(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_PENDING);
        request.put(FirestoreConstants.FIELD_CREATED_AT, now);
        request.put(FirestoreConstants.FIELD_UPDATED_AT, now);
        db.collection(FirestoreConstants.PARENT_LINK_REQUESTS)
                .add(request)
                .addOnSuccessListener(docRef -> {
                    String parentName = safeText(
                            request.get(FirestoreConstants.FIELD_PARENT_NAME) != null
                                    ? String.valueOf(request.get(FirestoreConstants.FIELD_PARENT_NAME))
                                    : "A parent");
                    createLinkRequestNotification(
                            childUid,
                            "Parent link request",
                            parentName + " sent you a parent link request.",
                            "parent_link_request",
                            docRef.getId());
                    success.onSuccess(null);
                })
                .addOnFailureListener(e -> error.onError(mapError(e)));
    }

    private void createLinkRequestNotification(String userId,
                                               String title,
                                               String body,
                                               String type,
                                               String requestId) {
        if (userId == null || userId.trim().isEmpty()) return;
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setBody(body);
        notification.setType(type);
        notification.setRead(false);
        notification.setCreatedAt(Timestamp.now());
        Map<String, String> data = new HashMap<>();
        data.put("requestId", requestId != null ? requestId : "");
        data.put("scope", "parent");
        notification.setData(data);
        notificationRepository.createNotification(notification);
    }

    private String extractName(DocumentSnapshot userDoc, String fallback) {
        String first = safeText(userDoc.getString(FirestoreConstants.FIELD_FIRST_NAME));
        String last = safeText(userDoc.getString(FirestoreConstants.FIELD_LAST_NAME));
        String full = (first + " " + last).trim();
        if (!full.isEmpty()) return full;
        String display = safeText(userDoc.getString(FirestoreConstants.FIELD_DISPLAY_NAME));
        return !display.isEmpty() ? display : fallback;
    }

    private String safeText(String value) {
        return safeText(value, "");
    }

    private String safeText(String value, String fallback) {
        if (value == null) return fallback;
        String text = value.trim();
        return text.isEmpty() ? fallback : text;
    }

    private String firstNonEmpty(Object... values) {
        if (values == null) return "";
        for (Object value : values) {
            if (value == null) continue;
            String text = String.valueOf(value).trim();
            if (!text.isEmpty()) {
                return text;
            }
        }
        return "";
    }
}

/*
 * AuthViewModel.java
 *
 * Purpose: Manages authentication state and user registration flow
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-01, US-02, US-03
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

import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.repository.AdvisorRepository;
import com.canyon.tutoring.repository.TutorRepository;
import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.util.SingleLiveEvent;

import com.google.firebase.Timestamp;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * ViewModel responsible for authentication operations including
 * sign-in, registration, password reset, and user profile fetching.
 */
public class AuthViewModel extends AndroidViewModel {

    /**
     * Stores the userRepository instance.
     */
    private final UserRepository userRepository;
    /**
     * Stores the tutorRepository instance.
     */
    private final TutorRepository tutorRepository;
    /**
     * Stores the firebaseAuth instance.
     */
    private final FirebaseAuth firebaseAuth;

    /**
     * Stores the userLiveData instance.
     */
    private final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    /**
     * Stores the isAuthenticatedLiveData instance.
     */
    private final SingleLiveEvent<Boolean> isAuthenticatedLiveData = new SingleLiveEvent<>();
    /**
     * Stores the registrationStepLiveData instance.
     */
    private final MutableLiveData<Integer> registrationStepLiveData = new MutableLiveData<>(0);
    /**
     * Stores the selectedRoleLiveData instance.
     */
    private final MutableLiveData<String> selectedRoleLiveData = new MutableLiveData<>();

    /**
     * Constructs a new AuthViewModel.
     *
     * @param app the application context
     */
    public AuthViewModel(@NonNull Application app) {
        super(app);
        userRepository = new UserRepository();
        tutorRepository = new TutorRepository();
        firebaseAuth = FirebaseAuth.getInstance();

        // Fire once if user is already signed in, so LoginActivity skips straight to home
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            fetchUserProfile(currentUser.getUid());
        }
    }

    /**
     * Returns the current user profile data.
     *
     * @return LiveData containing the User object
     */
    public LiveData<User> getUser() {
        return userLiveData;
    }

    /**
     * Returns the loading state.
     *
     * @return LiveData containing true if a request is in progress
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
     * Returns the authentication state.
     *
     * @return LiveData containing true if user is authenticated
     */
    public LiveData<Boolean> isAuthenticated() {
        return isAuthenticatedLiveData;
    }

    /**
     * Returns the current registration step index.
     *
     * @return LiveData containing the step index
     */
    public LiveData<Integer> getRegistrationStep() {
        return registrationStepLiveData;
    }

    /**
     * Returns the selected role during registration.
     *
     * @return LiveData containing the role string
     */
    public LiveData<String> getSelectedRole() {
        return selectedRoleLiveData;
    }

    /**
     * Signs in a user with email and password.
     *
     * @param email    the user email address
     * @param password the user password
     */
    public void signIn(String email, String password) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser fbUser = authResult.getUser();
                    if (fbUser != null) {
                        fetchUserProfile(fbUser.getUid());
                    } else {
                        isLoadingLiveData.postValue(false);
                        errorLiveData.postValue("Authentication failed. Please try again.");
                    }
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(mapAuthError(e));
                });
    }

    /**
     * Registers a new user with email, password, name, and role.
     *
     * @param email     the user email address
     * @param password  the user password
     * @param firstName the user first name
     * @param lastName  the user last name
     * @param role      the user primary role
     */
    public void register(String email, String password, String firstName,
                         String lastName, String role) {
        register(email, password, firstName, lastName, role, null);
    }

    /**
     * Registers a new user with optional student academic year.
     *
     * @param email        the user email address
     * @param password     the user password
     * @param firstName    the user first name
     * @param lastName     the user last name
     * @param role         the user primary role
     * @param academicYear selected student academic year, if applicable
     */
    public void register(String email, String password, String firstName,
                         String lastName, String role, String academicYear) {
        // Admin accounts are created manually via Firebase Console only
        if ("admin".equalsIgnoreCase(role)) {
            errorLiveData.setValue("Admin accounts cannot be created from the app.");
            return;
        }
        if ("advisor".equalsIgnoreCase(role) && !AdvisorRepository.isValidAdvisorEmail(email)) {
            errorLiveData.setValue("Academic advisor email must end with @lums.edu.pk.");
            return;
        }

        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser fbUser = authResult.getUser();
                    if (fbUser != null) {
                        User user = new User();
                        user.setUid(fbUser.getUid());
                        user.setEmail(email);
                        user.setFirstName(firstName);
                        user.setLastName(lastName);
                        user.setPrimaryRole(role);
                        if ("student".equalsIgnoreCase(role)) {
                            user.setAcademicYear(academicYear);
                        }
                        user.setActive(true);

                        userRepository.saveUser(user,
                                aVoid -> {
                                    isAuthenticatedLiveData.postValue(true);
                                    userLiveData.postValue(user);
                                    isLoadingLiveData.postValue(false);
                                },
                                error -> {
                                    isLoadingLiveData.postValue(false);
                                    errorLiveData.postValue("Account created but profile save failed.");
                                });
                    } else {
                        isLoadingLiveData.postValue(false);
                        errorLiveData.postValue("Registration failed. Please try again.");
                    }
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(mapAuthError(e));
                });
    }

    /**
     * Registers a new tutor with email, password, name, and hourly rate.
     * Creates both the users/{uid} and tutorProfiles/{uid} documents.
     *
     * @param email      the user email address
     * @param password   the user password
     * @param firstName  the user first name
     * @param lastName   the user last name
     * @param hourlyRate the tutor's hourly rate
     */
    public void registerWithProfile(String email, String password, String firstName,
                                    String lastName, double hourlyRate) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    com.google.firebase.auth.FirebaseUser fbUser = authResult.getUser();
                    if (fbUser == null) {
                        isLoadingLiveData.postValue(false);
                        errorLiveData.postValue("Registration failed. Please try again.");
                        return;
                    }

                    String uid = fbUser.getUid();
                    String displayName = firstName + " " + lastName;

                    User user = new User();
                    user.setUid(uid);
                    user.setEmail(email);
                    user.setFirstName(firstName);
                    user.setLastName(lastName);
                    user.setDisplayName(displayName);
                    user.setPrimaryRole("tutor");
                    user.setActive(true);
                    user.setCreatedAt(Timestamp.now());

                    userRepository.saveUser(user,
                            aVoid -> {
                                TutorProfile profile = new TutorProfile();
                                profile.setTutorId(uid);
                                profile.setUserId(uid);
                                profile.setDisplayName(displayName);
                                profile.setFirstName(firstName);
                                profile.setLastName(lastName);
                                profile.setHourlyRate(hourlyRate);
                                profile.setVerified(true);
                                profile.setAverageRating(0.0);
                                profile.setTotalSessions(0);
                                profile.setBio("");
                                profile.setAvailable(true);

                                tutorRepository.createTutorProfile(profile,
                                        profileVoid -> {
                                            isAuthenticatedLiveData.postValue(true);
                                            userLiveData.postValue(user);
                                            isLoadingLiveData.postValue(false);
                                        },
                                        profileError -> {
                                            // User doc saved but profile failed — still authenticate
                                            isAuthenticatedLiveData.postValue(true);
                                            userLiveData.postValue(user);
                                            isLoadingLiveData.postValue(false);
                                            errorLiveData.postValue(
                                                    "Account created but tutor profile setup failed.");
                                        });
                            },
                            error -> {
                                isLoadingLiveData.postValue(false);
                                errorLiveData.postValue("Account created but profile save failed.");
                            });
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(mapAuthError(e));
                });
    }

    /**
     * Signs out the current user.
     */
    public void signOut() {
        firebaseAuth.signOut();
        isAuthenticatedLiveData.setValue(false);
        userLiveData.setValue(null);
    }

    /**
     * Sends a password reset email.
     *
     * @param email the email address to send the reset link to
     */
    public void resetPassword(String email) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        firebaseAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(aVoid -> {
                    isLoadingLiveData.postValue(false);
                })
                .addOnFailureListener(e -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue(mapAuthError(e));
                });
    }

    /**
     * Returns the currently signed-in Firebase user.
     *
     * @return the FirebaseUser or null if not signed in
     */
    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    /**
     * Sets the selected role during registration.
     *
     * @param role the role string to set
     */
    public void setSelectedRole(String role) {
        selectedRoleLiveData.setValue(role);
    }

    /**
     * Sets the current registration step index.
     *
     * @param step the step index
     */
    public void setRegistrationStep(int step) {
        registrationStepLiveData.setValue(step);
    }

    /**
     * Fetches the user profile from Firestore by UID.
     *
     * @param uid the user UID
     */
    public void fetchUserProfile(String uid) {
        isLoadingLiveData.setValue(true);

        userRepository.getUser(uid,
                user -> {
                    if (user != null
                            && "advisor".equalsIgnoreCase(user.getPrimaryRole())
                            && !AdvisorRepository.isValidAdvisorEmail(user.getEmail())) {
                        firebaseAuth.signOut();
                        isLoadingLiveData.postValue(false);
                        errorLiveData.postValue("Academic advisor email must end with @lums.edu.pk.");
                        return;
                    }
                    userLiveData.postValue(user);
                    isLoadingLiveData.postValue(false);
                    isAuthenticatedLiveData.postValue(true);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load profile. Please try again.");
                });
    }

    /**
     * Maps Firebase authentication exceptions to user-friendly messages.
     *
     * @param e the exception to map
     * @return a friendly error message
     */
    private String mapAuthError(Exception e) {
        if (e == null) return "An unexpected error occurred.";
        String m = e.getMessage();
        if (m == null) return "An unexpected error occurred.";
        if (m.contains("already-in-use"))
            return "An account with this email already exists.";
        if (m.contains("wrong-password") || m.contains("invalid-credential"))
            return "Incorrect email or password.";
        if (m.contains("user-not-found"))
            return "No account found with this email.";
        if (m.contains("too-many-requests"))
            return "Too many attempts. Please try again later.";
        if (m.contains("network-request-failed"))
            return "No internet connection.";
        if (m.contains("weak-password"))
            return "Password is too weak. Please use at least 6 characters.";
        if (m.contains("invalid-email"))
            return "Please enter a valid email address.";
        return "Something went wrong. Please try again.";
    }
}

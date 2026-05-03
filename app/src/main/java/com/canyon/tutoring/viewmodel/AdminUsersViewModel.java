/*
 * AdminUsersViewModel.java
 *
 * Purpose: Manages user list with search, filter, and moderation for admin
 * Layer:   ViewModel
 * Pattern: MVVM
 *
 * User Stories: US-29, US-30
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

import com.canyon.tutoring.model.User;
import com.canyon.tutoring.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for the admin user management screen, providing user listing,
 * search, role filtering, and suspension/activation capabilities.
 */
public class AdminUsersViewModel extends AndroidViewModel {

    /**
     * Stores the userRepository instance.
     */
    private final UserRepository userRepository;

    /**
     * Stores the usersLiveData instance.
     */
    private final MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>();
    /**
     * Stores the filteredUsersLiveData instance.
     */
    private final MutableLiveData<List<User>> filteredUsersLiveData = new MutableLiveData<>();
    /**
     * Stores the isLoadingLiveData instance.
     */
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    /**
     * Stores the errorLiveData instance.
     */
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    /**
     * Holds the cachedUsers value.
     */
    private List<User> cachedUsers = new ArrayList<>();

    /**
     * Constructs a new AdminUsersViewModel.
     *
     * @param app the application context
     */
    public AdminUsersViewModel(@NonNull Application app) {
        super(app);
        userRepository = new UserRepository();
    }

    /**
     * Returns the full list of users.
     *
     * @return LiveData containing a list of User objects
     */
    public LiveData<List<User>> getUsers() {
        return usersLiveData;
    }

    /**
     * Returns the filtered list of users.
     *
     * @return LiveData containing a filtered list of User objects
     */
    public LiveData<List<User>> getFilteredUsers() {
        return filteredUsersLiveData;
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
     * Loads all users from the repository.
     */
    public void loadUsers() {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        userRepository.getAllUsers(
                users -> {
                    cachedUsers = users != null ? users : new ArrayList<>();
                    usersLiveData.postValue(cachedUsers);
                    filteredUsersLiveData.postValue(cachedUsers);
                    isLoadingLiveData.postValue(false);
                },
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to load users.");
                });
    }

    /**
     * Searches users by name or email matching the query string.
     *
     * @param query the search query
     */
    public void searchUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            filteredUsersLiveData.setValue(cachedUsers);
            return;
        }

        String lowerQuery = query.toLowerCase().trim();
        List<User> filtered = new ArrayList<>();

        for (User user : cachedUsers) {
            String fullName = "";
            if (user.getFirstName() != null) {
                fullName += user.getFirstName().toLowerCase();
            }
            if (user.getLastName() != null) {
                fullName += " " + user.getLastName().toLowerCase();
            }
            String email = user.getEmail() != null
                    ? user.getEmail().toLowerCase() : "";

            if (fullName.contains(lowerQuery) || email.contains(lowerQuery)) {
                filtered.add(user);
            }
        }

        filteredUsersLiveData.setValue(filtered);
    }

    /**
     * Filters users by the specified role.
     *
     * @param role the role to filter by, or null to show all users
     */
    public void filterByRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            filteredUsersLiveData.setValue(cachedUsers);
            return;
        }

        List<User> filtered = new ArrayList<>();
        for (User user : cachedUsers) {
            if (role.equalsIgnoreCase(user.getPrimaryRole())) {
                filtered.add(user);
            }
        }

        filteredUsersLiveData.setValue(filtered);
    }

    /**
     * Suspends a user account by setting their active status to false.
     *
     * @param uid the user ID to suspend
     */
    public void suspendUser(String uid) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        userRepository.updateUserActiveStatus(uid, false,
                aVoid -> loadUsers(),
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to suspend user.");
                });
    }

    /**
     * Activates a suspended user account by setting their active status to true.
     *
     * @param uid the user ID to activate
     */
    public void activateUser(String uid) {
        isLoadingLiveData.setValue(true);
        errorLiveData.setValue(null);

        userRepository.updateUserActiveStatus(uid, true,
                aVoid -> loadUsers(),
                error -> {
                    isLoadingLiveData.postValue(false);
                    errorLiveData.postValue("Failed to activate user.");
                });
    }
}

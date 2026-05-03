/*
 * MainActivity.java
 *
 * Purpose: Main activity that hosts navigation for all user roles
 * Layer:   Activity
 * Pattern: MVVM
 *
 * User Stories: All
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.canyon.tutoring.databinding.ActivityMainBinding;
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.ui.auth.LoginActivity;
import com.canyon.tutoring.util.FirestoreConstants;
import com.canyon.tutoring.util.PrefsHelper;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

/**
 * Main activity hosting role-based navigation with bottom navigation bar.
 * Routes to the appropriate navigation graph based on the user's role.
 */
public class MainActivity extends AppCompatActivity {

    /** Static field for test role override in instrumented tests. */
    public static String testRoleOverride = null;

    private ActivityMainBinding binding;
    private final UserRepository userRepository = new UserRepository();
    private ListenerRegistration pendingBadgeListener;

    /**
     * Initializes the main activity, checks authentication, and sets up navigation.
     *
     * @param savedInstanceState the saved instance state bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null && !isRunningTest()) {
            redirectToLogin();
            return;
        }

        if (testRoleOverride != null) {
            setupNavForRole(testRoleOverride, savedInstanceState == null);
            return;
        }

        if (currentUser != null) {
            if (savedInstanceState != null) {
                // Activity recreated (rotation, process death) — NavController already
                // restored its graph from saved state. Only re-attach the bottom nav menu.
                String cachedRole = PrefsHelper.getLastKnownRole(this);
                if (cachedRole != null) {
                    setupNavForRole(cachedRole, false);
                } else {
                    fetchRoleAndSetup(currentUser.getUid());
                }
            } else {
                fetchRoleAndSetup(currentUser.getUid());
            }
        }
    }

    /**
     * Checks if the app is running in test mode.
     *
     * @return true if running instrumented tests
     */
    public static boolean isRunningTest() {
        return testRoleOverride != null;
    }

    /**
     * Fetches the user role from Firestore and sets up navigation accordingly.
     * Uses a cached role for faster startup when available.
     * Guards against callbacks arriving after the Activity has been destroyed.
     *
     * @param uid the current user UID
     */
    private void fetchRoleAndSetup(String uid) {
        String cachedRole = PrefsHelper.getLastKnownRole(this);
        if (cachedRole != null) {
            setupNavForRole(cachedRole, true);
        }

        userRepository.getUserById(uid,
                user -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (user != null && user.getPrimaryRole() != null) {
                        String role = user.getPrimaryRole();
                        PrefsHelper.setLastKnownRole(MainActivity.this, role);
                        if (cachedRole == null || !cachedRole.equals(role)) {
                            setupNavForRole(role, true);
                        }
                    }
                },
                error -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (cachedRole == null) {
                        Snackbar.make(binding.getRoot(),
                                        getString(R.string.error_generic),
                                        Snackbar.LENGTH_INDEFINITE)
                                .setAction(getString(R.string.retry),
                                        v -> fetchRoleAndSetup(uid))
                                .show();
                    }
                });
    }

    /**
     * Configures the navigation graph and bottom navigation menu for the given role.
     * Gets the NavController through NavHostFragment for reliable null-safe access.
     *
     * @param role       the user role string (student, tutor, parent, or admin)
     * @param resetGraph true to call nav.setGraph() (fresh start); false to only
     *                   re-inflate the menu (Activity recreated from saved state)
     */
    private void setupNavForRole(String role, boolean resetGraph) {
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navHostMain);
        if (navHost == null) return;

        NavController nav = navHost.getNavController();
        BottomNavigationView bottomNav = binding.bottomNavigation;

        bottomNav.getMenu().clear();

        switch (role) {
            case "student":
                clearPendingRequestBadge(bottomNav);
                bottomNav.inflateMenu(R.menu.menu_student_bottom_nav);
                if (resetGraph) nav.setGraph(R.navigation.nav_student);
                break;
            case "tutor":
                bottomNav.inflateMenu(R.menu.menu_tutor_bottom_nav);
                if (resetGraph) nav.setGraph(R.navigation.nav_tutor);
                break;
            case "parent":
                clearPendingRequestBadge(bottomNav);
                bottomNav.inflateMenu(R.menu.menu_parent_bottom_nav);
                if (resetGraph) nav.setGraph(R.navigation.nav_parent);
                break;
            case "admin":
                clearPendingRequestBadge(bottomNav);
                bottomNav.inflateMenu(R.menu.menu_admin_bottom_nav);
                if (resetGraph) nav.setGraph(R.navigation.nav_admin);
                break;
            case "advisor":
                clearPendingRequestBadge(bottomNav);
                bottomNav.inflateMenu(R.menu.menu_advisor_bottom_nav);
                if (resetGraph) nav.setGraph(R.navigation.nav_advisor);
                break;
            default:
                clearPendingRequestBadge(bottomNav);
                redirectToLogin();
                return;
        }
        NavigationUI.setupWithNavController(bottomNav, nav);
        bottomNav.setVisibility(View.VISIBLE);

        if ("tutor".equals(role)) {
            attachPendingRequestBadge(bottomNav);
        }
    }

    /**
     * Clears tutor-only pending request listener and badge for non-tutor roles.
     *
     * @param bottomNav the currently active bottom navigation view
     */
    private void clearPendingRequestBadge(BottomNavigationView bottomNav) {
        if (pendingBadgeListener != null) {
            pendingBadgeListener.remove();
            pendingBadgeListener = null;
        }
        bottomNav.removeBadge(R.id.nav_requests);
    }

    /**
     * Attaches a real-time Firestore listener that updates the pending requests badge
     * on the tutor bottom navigation.
     *
     * @param bottomNav the tutor's bottom navigation view
     */
    private void attachPendingRequestBadge(BottomNavigationView bottomNav) {
        if (pendingBadgeListener != null) {
            pendingBadgeListener.remove();
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        pendingBadgeListener = FirebaseFirestore.getInstance()
                .collection(FirestoreConstants.SESSIONS)
                .whereEqualTo(FirestoreConstants.FIELD_TUTOR_ID, user.getUid())
                .whereEqualTo(FirestoreConstants.FIELD_STATUS, FirestoreConstants.STATUS_PENDING)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) return;
                    int count = snapshot.size();
                    BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_requests);
                    if (count > 0) {
                        badge.setNumber(count);
                        badge.setVisible(true);
                    } else {
                        badge.setVisible(false);
                        badge.clearNumber();
                    }
                });
    }

    /** {@inheritDoc} */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (pendingBadgeListener != null) {
            pendingBadgeListener.remove();
            pendingBadgeListener = null;
        }
    }

    /**
     * Redirects to the login screen and finishes this activity.
     */
    private void redirectToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}

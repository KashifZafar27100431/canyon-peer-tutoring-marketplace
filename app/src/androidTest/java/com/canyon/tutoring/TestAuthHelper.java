/*
 * TestAuthHelper.java
 *
 * Purpose: Helper utility for instrumented test authentication
 * Layer:   Test
 * Pattern: Utility
 *
 * User Stories: All
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;

import java.util.concurrent.TimeUnit;

/**
 * Helper class for managing authentication in instrumented tests.
 */
public class TestAuthHelper {
    /** Student test account email. */
    public static final String STUDENT_EMAIL = "test.student@canyon.edu";
    /** Tutor test account email. */
    public static final String TUTOR_EMAIL = "test.tutor@canyon.edu";
    /** Parent test account email. */
    public static final String PARENT_EMAIL = "test.parent@canyon.edu";
    /** Admin test account email. */
    public static final String ADMIN_EMAIL = "test.admin@canyon.edu";
    /** Test password for all test accounts. */
    public static final String TEST_PASSWORD = "TestPass123!";

    /**
     * Synchronously signs in with the given email.
     * @param email the test account email
     * @throws Exception if sign-in fails or times out
     */
    public static void signInSync(String email) throws Exception {
        Tasks.await(
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, TEST_PASSWORD),
            10, TimeUnit.SECONDS
        );
    }

    /**
     * Signs out the current user.
     */
    public static void signOut() {
        FirebaseAuth.getInstance().signOut();
    }

    /**
     * Sets the test role override on MainActivity.
     * @param role the role to override (student, tutor, parent, admin)
     */
    public static void setRoleOverride(String role) {
        MainActivity.testRoleOverride = role;
    }

    /**
     * Clears the test role override.
     */
    public static void clearRoleOverride() {
        MainActivity.testRoleOverride = null;
    }
}

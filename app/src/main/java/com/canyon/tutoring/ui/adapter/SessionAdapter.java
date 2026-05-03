/*
 * SessionAdapter.java
 *
 * Purpose: Compatibility wrapper for role-aware SessionsAdapter
 * Layer:   Adapter
 * Pattern: Adapter wrapper
 *
 * User Stories: US-05, US-06
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import androidx.annotation.NonNull;

import com.canyon.tutoring.model.Session;

/**
 * Backward-compatible adapter that preserves the existing listener API.
 */
public class SessionAdapter extends SessionsAdapter {

    /** Listener interface preserved for existing fragment usage. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /** Called when the card or non-special action is tapped. */
        void onClick(Session session);

        /** Called when cancel action is tapped. */
        void onCancelClick(Session session);

        /** Called when rate action is tapped. */
        void onRateClick(Session session);
    }

    /**
     * Creates an adapter with default student role behavior.
     *
     * @param listener legacy callback listener
     */
    public SessionAdapter(@NonNull Listener listener) {
        this(UserRole.STUDENT, listener);
    }

    /**
     * Creates an adapter with explicit role behavior.
     *
     * @param role role used for action configuration
     * @param listener legacy callback listener
     */
    public SessionAdapter(@NonNull UserRole role, @NonNull Listener listener) {
        super(role, new ListenerBridge(listener));
    }

    /** Bridges new action callbacks to legacy SessionAdapter callbacks. */
    /**
     * Represents the ListenerBridge component.
     */
    private static final class ListenerBridge implements SessionsAdapter.Listener {

        /**
         * Holds the listener value.
         */
        private final SessionAdapter.Listener listener;

        ListenerBridge(@NonNull SessionAdapter.Listener listener) {
            this.listener = listener;
        }

        @Override
        /**
         * On session click.
         *
         * @param session the session value
         */
        public void onSessionClick(@NonNull Session session) {
            listener.onClick(session);
        }

        @Override
        /**
         * On session action.
         *
         * @param session the session value
         * @param action the action value
         */
        public void onSessionAction(@NonNull Session session, @NonNull SessionAction action) {
            switch (action) {
                case CANCEL:
                    listener.onCancelClick(session);
                    break;
                case RATE_REVIEW:
                    listener.onRateClick(session);
                    break;
                default:
                    listener.onClick(session);
                    break;
            }
        }
    }
}

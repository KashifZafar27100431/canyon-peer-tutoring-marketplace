/*
 * SessionsAdapter.java
 *
 * Purpose: Displays role-aware session cards with contextual actions
 * Layer:   Adapter
 * Pattern: ListAdapter + DiffUtil
 *
 * User Stories: US-05, US-06
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ItemSessionCardBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.util.CurrencyUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

/**
 * ListAdapter for displaying sessions with role-aware action buttons.
 */
public class SessionsAdapter extends ListAdapter<Session, SessionsAdapter.SessionViewHolder> {

    /** Supported user roles for action configuration. */
    /**
     * Represents user role values.
     */
    public enum UserRole {
        STUDENT,
        TUTOR,
        PARENT,
        READ_ONLY,
        ADMIN
    }

    /** Supported session actions emitted by this adapter. */
    /**
     * Represents session action values.
     */
    public enum SessionAction {
        NONE,
        VIEW_DETAILS,
        JOIN,
        CANCEL,
        RATE_REVIEW,
        REBOOK
    }

    /** Listener for session item interactions. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /** Called when the card itself is tapped. */
        void onSessionClick(@NonNull Session session);

        /** Called when a contextual action button is tapped. */
        void onSessionAction(@NonNull Session session, @NonNull SessionAction action);
    }

    private static final DiffUtil.ItemCallback<Session> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Session>() {
                @Override
                /**
                 * Are items the same and returns the result.
                 *
                 * @param oldItem the oldItem value
                 * @param newItem the newItem value
                 * @return the boolean value
                 */
                public boolean areItemsTheSame(@NonNull Session oldItem, @NonNull Session newItem) {
                    return Objects.equals(oldItem.getStableSessionIdentity(),
                            newItem.getStableSessionIdentity());
                }

                @Override
                /**
                 * Are contents the same and returns the result.
                 *
                 * @param oldItem the oldItem value
                 * @param newItem the newItem value
                 * @return the boolean value
                 */
                public boolean areContentsTheSame(@NonNull Session oldItem, @NonNull Session newItem) {
                    return Objects.equals(oldItem.getStatus(), newItem.getStatus())
                            && Objects.equals(oldItem.getSubject(), newItem.getSubject())
                            && Objects.equals(oldItem.getTutorDisplayName(), newItem.getTutorDisplayName())
                            && Objects.equals(oldItem.getStudentDisplayName(), newItem.getStudentDisplayName())
                            && Objects.equals(oldItem.getScheduledAt(), newItem.getScheduledAt())
                            && oldItem.getDurationMinutes() == newItem.getDurationMinutes()
                            && Double.compare(oldItem.getTotalAmount(), newItem.getTotalAmount()) == 0
                            && Objects.equals(oldItem.getPaymentStatus(), newItem.getPaymentStatus())
                            && oldItem.isPaid() == newItem.isPaid()
                            && Objects.equals(oldItem.getStudentRating(), newItem.getStudentRating())
                            && oldItem.hasStudentReview() == newItem.hasStudentReview();
                }
            };

    /**
     * Holds the listener value.
     */
    private final Listener listener;
    /**
     * Holds the role value.
     */
    private UserRole role;

    /**
     * Creates a sessions adapter for a role.
     *
     * @param role role used for action rendering
     * @param listener listener for interactions
     */
    public SessionsAdapter(@NonNull UserRole role, @NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.role = role;
        this.listener = listener;
    }

    /**
     * Updates the role and refreshes visible actions.
     *
     * @param role new role value
     */
    public void setRole(@NonNull UserRole role) {
        this.role = role;
        notifyDataSetChanged();
    }

    /**
     * Creates a ViewHolder by inflating the session card layout.
     *
     * @param parent parent container that hosts the new item view
     * @param viewType adapter view type for the row
     * @return a new {@link SessionViewHolder} for session rows
     */
    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSessionCardBinding binding = ItemSessionCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SessionViewHolder(binding);
    }

    /**
     * Binds the session at the given position to the supplied view holder.
     *
     * @param holder target holder to update
     * @param position adapter position of the session item
     */
    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** ViewHolder for role-aware session cards. */
    /**
     * Represents the SessionViewHolder component.
     */
    class SessionViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for `item_session_card.xml` views. */
        /**
         * Holds the binding value.
         */
        private final ItemSessionCardBinding binding;

        SessionViewHolder(@NonNull ItemSessionCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Session session) {
            Context context = binding.getRoot().getContext();
            String status = session.getStatus() == null ? "" : session.getStatus().toLowerCase(Locale.US);

            binding.tvSessionName.setText(resolveDisplayName(context, session));
            binding.tvSubject.setText(session.getSubject() == null ? "" : session.getSubject());
            binding.tvDateTime.setText(formatDateTime(session));
            binding.tvDuration.setText(session.getDurationString());
            binding.tvAmount.setText(CurrencyUtils.formatCurrency(session.getTotalAmount()));

            bindStatus(context, status);
            bindPaymentBanner(context, session);
            bindActions(session, status);

            binding.getRoot().setOnClickListener(v -> listener.onSessionClick(session));
        }

        /**
         * Performs bind status.
         * @param context the context value
         * @param status the status value
         */
        private void bindStatus(@NonNull Context context, @NonNull String status) {
            int accentColorRes;
            int chipDrawableRes;
            int textColorRes;
            int labelRes;

            switch (status) {
                case "confirmed":
                    accentColorRes = R.color.colorSuccess;
                    chipDrawableRes = R.drawable.bg_status_chip_confirmed;
                    textColorRes = R.color.colorStatusConfirmedText;
                    labelRes = R.string.session_confirmed;
                    break;
                case "completed":
                    accentColorRes = R.color.colorInfo;
                    chipDrawableRes = R.drawable.bg_status_chip_completed;
                    textColorRes = R.color.colorStatusCompletedText;
                    labelRes = R.string.session_completed;
                    break;
                case "cancelled":
                    accentColorRes = R.color.colorError;
                    chipDrawableRes = R.drawable.bg_status_chip_cancelled;
                    textColorRes = R.color.colorStatusCancelledText;
                    labelRes = R.string.cancelled;
                    break;
                case "active":
                    accentColorRes = R.color.colorInfo;
                    chipDrawableRes = R.drawable.bg_status_chip_upcoming;
                    textColorRes = R.color.colorStatusUpcomingText;
                    labelRes = R.string.session_active;
                    break;
                case "pending":
                default:
                    accentColorRes = R.color.colorWarning;
                    chipDrawableRes = R.drawable.bg_status_chip_pending;
                    textColorRes = R.color.colorStatusPendingText;
                    labelRes = R.string.session_pending;
                    break;
            }

            binding.viewAccentBar.setBackgroundColor(ContextCompat.getColor(context, accentColorRes));
            binding.tvStatusChip.setText(labelRes);
            binding.tvStatusChip.setBackground(ContextCompat.getDrawable(context, chipDrawableRes));
            binding.tvStatusChip.setTextColor(ContextCompat.getColor(context, textColorRes));
        }

        /**
         * Performs bind payment banner.
         * @param context the context value
         * @param session the session value
         */
        private void bindPaymentBanner(@NonNull Context context, @NonNull Session session) {
            boolean showBanner = "completed".equals(session.getStatus()) || session.isPaid();
            binding.layoutPaymentBanner.setVisibility(showBanner ? View.VISIBLE : View.GONE);
            if (!showBanner) {
                return;
            }

            boolean paid = session.isPaid() || "paid".equalsIgnoreCase(session.getPaymentStatus());
            binding.tvPaymentBanner.setText(paid ? R.string.payment_received : R.string.payment_pending);
            int bg = paid ? R.color.colorSuccessBg : R.color.colorWarningBg;
            int textColor = paid ? R.color.colorSuccess : R.color.colorWarning;
            binding.layoutPaymentBanner.setBackgroundColor(ContextCompat.getColor(context, bg));
            binding.tvPaymentBanner.setTextColor(ContextCompat.getColor(context, textColor));
        }

        /**
         * Performs bind actions.
         * @param session the session value
         * @param status the status value
         */
        private void bindActions(@NonNull Session session, @NonNull String status) {
            ActionConfig config = createActionConfig(session, status);
            bindButton(binding.btnPrimaryAction, config.primaryVisible, config.primaryLabel, () ->
                    listener.onSessionAction(session, config.primaryAction));
            bindButton(binding.btnSecondaryAction, config.secondaryVisible, config.secondaryLabel, () ->
                    listener.onSessionAction(session, config.secondaryAction));
        }

        private void bindButton(@NonNull View buttonView,
                                boolean visible,
                                int labelRes,
                                @NonNull Runnable action) {
            com.google.android.material.button.MaterialButton button =
                    (com.google.android.material.button.MaterialButton) buttonView;
            button.setVisibility(visible ? View.VISIBLE : View.GONE);
            if (!visible) {
                button.setOnClickListener(null);
                return;
            }
            button.setText(labelRes);
            button.setOnClickListener(v -> action.run());
        }

        /**
         * Performs create action config.
         * @param session the session value
         * @param status the status value
         * @return the resulting value
         */
        private ActionConfig createActionConfig(@NonNull Session session, @NonNull String status) {
            if (role == UserRole.STUDENT) {
                return createStudentActionConfig(session, status);
            }
            if (role == UserRole.TUTOR) {
                return createTutorActionConfig(session, status);
            }
            if (role == UserRole.PARENT || role == UserRole.READ_ONLY) {
                return new ActionConfig(false, 0, SessionAction.NONE,
                        false, 0, SessionAction.NONE);
            }
            return new ActionConfig(true, R.string.view_details, SessionAction.VIEW_DETAILS,
                    false, 0, SessionAction.NONE);
        }

        /**
         * Performs create student action config.
         * @param session the session value
         * @param status the status value
         * @return the resulting value
         */
        private ActionConfig createStudentActionConfig(@NonNull Session session, @NonNull String status) {
            if ("completed".equals(status) && session.getStudentRating() == null) {
                return new ActionConfig(true, R.string.rate_and_review, SessionAction.RATE_REVIEW,
                        false, 0, SessionAction.NONE);
            }
            if ("cancelled".equals(status)) {
                return new ActionConfig(true, R.string.rebook, SessionAction.REBOOK,
                        false, 0, SessionAction.NONE);
            }

            boolean showJoin = shouldShowJoin(session, status);
            boolean canCancel = session.isCancellable();
            int primaryLabel = showJoin ? R.string.join_session : R.string.view_details;
            SessionAction primaryAction = showJoin ? SessionAction.JOIN : SessionAction.VIEW_DETAILS;

            return new ActionConfig(true, primaryLabel, primaryAction,
                    canCancel, R.string.cancel, SessionAction.CANCEL);
        }

        /**
         * Performs create tutor action config.
         * @param session the session value
         * @param status the status value
         * @return the resulting value
         */
        private ActionConfig createTutorActionConfig(@NonNull Session session, @NonNull String status) {
            boolean showJoin = shouldShowJoin(session, status);
            int primaryLabel = showJoin ? R.string.join_session : R.string.view_details;
            SessionAction primaryAction = showJoin ? SessionAction.JOIN : SessionAction.VIEW_DETAILS;
            return new ActionConfig(true, primaryLabel, primaryAction,
                    false, 0, SessionAction.NONE);
        }

        /**
         * Should show join and returns the result.
         *
         * @param session the session value
         * @param status the status value
         * @return the boolean value
         */
        private boolean shouldShowJoin(@NonNull Session session, @NonNull String status) {
            if (!("confirmed".equals(status) || "active".equals(status))) {
                return false;
            }
            if (session.getScheduledAt() == null) {
                return false;
            }

            Date sessionTime = session.getScheduledAt().toDate();
            long now = System.currentTimeMillis();
            long diffMs = sessionTime.getTime() - now;
            long earlyWindowMs = 15L * 60L * 1000L;
            long lateWindowMs = Math.max(15L, session.getDurationMinutes()) * 60L * 1000L;
            return diffMs <= earlyWindowMs && diffMs >= -lateWindowMs;
        }

        /**
         * Performs resolve display name.
         * @param session the session value
         * @return the resulting value
         */
        private String resolveDisplayName(@NonNull Context context, @NonNull Session session) {
            if (role == UserRole.TUTOR) {
                return session.getStudentDisplayName();
            }
            if (role == UserRole.PARENT) {
                String childName = session.getStudentDisplayName();
                if (childName == null || childName.trim().isEmpty()) {
                    childName = context.getString(R.string.child);
                }
                return context.getString(R.string.child_label_format, childName);
            }
            return session.getTutorDisplayName();
        }

        /**
         * Format date time and returns the result.
         *
         * @param session the session value
         * @return the String value
         */
        private String formatDateTime(@NonNull Session session) {
            if (session.getScheduledAt() == null) {
                return "";
            }
            SimpleDateFormat format = new SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault());
            return format.format(session.getScheduledAt().toDate());
        }
    }

    /** Lightweight model for button visibility and labels. */
    /**
     * Represents the ActionConfig component.
     */
    private static final class ActionConfig {
        final boolean primaryVisible;
        final int primaryLabel;
        final SessionAction primaryAction;
        final boolean secondaryVisible;
        final int secondaryLabel;
        final SessionAction secondaryAction;

        ActionConfig(boolean primaryVisible,
                     int primaryLabel,
                     SessionAction primaryAction,
                     boolean secondaryVisible,
                     int secondaryLabel,
                     SessionAction secondaryAction) {
            this.primaryVisible = primaryVisible;
            this.primaryLabel = primaryLabel;
            this.primaryAction = primaryAction;
            this.secondaryVisible = secondaryVisible;
            this.secondaryLabel = secondaryLabel;
            this.secondaryAction = secondaryAction;
        }
    }
}

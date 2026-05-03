/*
 * TutorAdapter.java
 *
 * Purpose: Displays tutor cards with profile and booking callbacks
 * Layer:   Adapter
 * Pattern: ListAdapter + DiffUtil
 *
 * User Stories: US-03, US-04
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ItemTutorCardBinding;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.util.AvatarUtils;

import java.util.Locale;

/**
 * ListAdapter for tutor profile cards.
 */
public class TutorAdapter extends ListAdapter<TutorProfile, TutorAdapter.TutorViewHolder> {

    /** Listener for card actions. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /** Called when profile row is tapped. */
        void onViewProfile(@NonNull TutorProfile tutor);

        /** Called when Book button is tapped. */
        void onBookSession(@NonNull TutorProfile tutor);
    }

    private static final DiffUtil.ItemCallback<TutorProfile> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TutorProfile>() {
                @Override
                /**
                 * Are items the same and returns the result.
                 *
                 * @param oldItem the oldItem value
                 * @param newItem the newItem value
                 * @return the boolean value
                 */
                public boolean areItemsTheSame(@NonNull TutorProfile oldItem, @NonNull TutorProfile newItem) {
                    return oldItem.getTutorId() != null
                            && oldItem.getTutorId().equals(newItem.getTutorId());
                }

                @Override
                /**
                 * Are contents the same and returns the result.
                 *
                 * @param oldItem the oldItem value
                 * @param newItem the newItem value
                 * @return the boolean value
                 */
                public boolean areContentsTheSame(@NonNull TutorProfile oldItem, @NonNull TutorProfile newItem) {
                    return safeEquals(oldItem.getFullName(), newItem.getFullName())
                            && oldItem.getHourlyRate() == newItem.getHourlyRate()
                            && oldItem.getAverageRating() == newItem.getAverageRating()
                            && oldItem.getTotalReviews() == newItem.getTotalReviews()
                            && oldItem.isVerified() == newItem.isVerified()
                            && oldItem.isAvailable() == newItem.isAvailable();
                }

                /**
                 * Performs safe equals.
                 * @param a the a value
                 * @param b the b value
                 * @return the resulting value
                 */
                private boolean safeEquals(String a, String b) {
                    if (a == null) {
                        return b == null;
                    }
                    return a.equals(b);
                }
            };

    /**
     * Holds the listener value.
     */
    private final Listener listener;

    /**
     * Creates the adapter.
     *
     * @param listener callback for profile and booking actions
     */
    public TutorAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /**
     * Creates a ViewHolder by inflating the tutor card layout.
     *
     * @param parent parent container that hosts item views
     * @param viewType adapter view type for this row
     * @return a new {@link TutorViewHolder}
     */
    @NonNull
    @Override
    public TutorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTutorCardBinding binding = ItemTutorCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TutorViewHolder(binding);
    }

    /**
     * Binds tutor data for the current adapter position.
     *
     * @param holder row holder to update
     * @param position adapter position to bind
     */
    @Override
    public void onBindViewHolder(@NonNull TutorViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** ViewHolder for tutor cards. */
    /**
     * Represents the TutorViewHolder component.
     */
    class TutorViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for tutor card item views. */
        /**
         * Holds the binding value.
         */
        private final ItemTutorCardBinding binding;

        TutorViewHolder(@NonNull ItemTutorCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull TutorProfile tutor) {
            bindAvatar(tutor);

            binding.tvName.setText(tutor.getFullName());
            binding.tvSubjects.setText(tutor.getSubjectsString());
            binding.tvRating.setText(String.format(Locale.US, "%.1f", tutor.getAverageRating()));
            binding.tvReviewCount.setText(
                    binding.getRoot().getContext().getString(R.string.reviews_count_format, tutor.getTotalReviews()));
            binding.tvRate.setText(tutor.getFormattedRate());

            boolean showPending = !tutor.isVerified();
            binding.tvPendingVerification.setVisibility(showPending ? View.VISIBLE : View.GONE);

            binding.btnBook.setEnabled(tutor.isAvailable());
            binding.btnBook.setAlpha(tutor.isAvailable() ? 1f : 0.5f);

            binding.getRoot().setOnClickListener(v -> listener.onViewProfile(tutor));
            binding.btnBook.setOnClickListener(v -> {
                if (tutor.isAvailable()) {
                    listener.onBookSession(tutor);
                }
            });
        }

        /**
         * Performs bind avatar.
         * @param tutor the tutor value
         */
        private void bindAvatar(@NonNull TutorProfile tutor) {
            if (tutor.getPhotoUrl() != null && !tutor.getPhotoUrl().isEmpty()) {
                binding.ivAvatar.setVisibility(View.VISIBLE);
                binding.tvInitials.setVisibility(View.GONE);
                Glide.with(binding.getRoot().getContext())
                        .load(tutor.getPhotoUrl())
                        .placeholder(R.drawable.ic_person)
                        .circleCrop()
                        .into(binding.ivAvatar);
            } else {
                binding.ivAvatar.setVisibility(View.GONE);
                binding.tvInitials.setVisibility(View.VISIBLE);
                AvatarUtils.setupAvatar(
                        binding.getRoot().getContext(),
                        binding.tvInitials,
                        tutor.getFullName(),
                        tutor.getInitials());
            }
        }
    }
}

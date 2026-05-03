/*
 * TutorCardAdapter.java
 *
 * Purpose: Displays tutor profile cards in a RecyclerView list
 * Layer:   Adapter
 * Pattern: ListAdapter with DiffUtil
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
import java.util.Objects;

/**
 * ListAdapter for displaying tutor profile cards with avatar, name,
 * subjects, rating, hourly rate, and a book button.
 */
public class TutorCardAdapter extends ListAdapter<TutorProfile, TutorCardAdapter.TutorViewHolder> {

    /** DiffUtil callback for comparing TutorProfile items by tutorId. */
    private static final DiffUtil.ItemCallback<TutorProfile> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TutorProfile>() {
                @Override
                public boolean areItemsTheSame(@NonNull TutorProfile oldItem,
                                               @NonNull TutorProfile newItem) {
                    String oldKey = oldItem.getTutorId() != null && !oldItem.getTutorId().trim().isEmpty()
                        ? oldItem.getTutorId().trim()
                        : (oldItem.getUserId() != null ? oldItem.getUserId().trim() : oldItem.getFullName());
                    String newKey = newItem.getTutorId() != null && !newItem.getTutorId().trim().isEmpty()
                        ? newItem.getTutorId().trim()
                        : (newItem.getUserId() != null ? newItem.getUserId().trim() : newItem.getFullName());
                    return Objects.equals(oldKey, newKey);
                }

                @Override
                public boolean areContentsTheSame(@NonNull TutorProfile oldItem,
                                                  @NonNull TutorProfile newItem) {
                    return Objects.equals(oldItem.getFullName(), newItem.getFullName())
                        && Objects.equals(oldItem.getPhotoUrl(), newItem.getPhotoUrl())
                        && Objects.equals(oldItem.getSubjectsString(), newItem.getSubjectsString())
                            && oldItem.getHourlyRate() == newItem.getHourlyRate()
                            && oldItem.getAverageRating() == newItem.getAverageRating()
                        && oldItem.getTotalReviews() == newItem.getTotalReviews()
                        && oldItem.isVerified() == newItem.isVerified()
                        && oldItem.isAvailable() == newItem.isAvailable();
                }
            };

    /** Listener interface for tutor card interactions. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /** Called when the entire card is clicked. */
        void onClick(TutorProfile tutor);

        /** Called when the book button is clicked. */
        void onBookClick(TutorProfile tutor);
    }

    /**
     * Holds the listener value.
     */
    private final Listener listener;

    /**
     * Constructs a TutorCardAdapter with the given listener.
     *
     * @param listener the callback for card click events
     */
    public TutorCardAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /**
     * Creates a new ViewHolder by inflating the tutor card layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType the view type (unused)
     * @return a new TutorViewHolder
     */
    @NonNull
    @Override
    public TutorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTutorCardBinding binding = ItemTutorCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TutorViewHolder(binding);
    }

    /**
     * Binds tutor data to the ViewHolder at the given position.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull TutorViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** ViewHolder for tutor card items using ViewBinding. */
    /**
     * Represents the TutorViewHolder component.
     */
    class TutorViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for `item_tutor_card.xml` views. */
        /**
         * Holds the binding value.
         */
        private final ItemTutorCardBinding binding;

        /**
         * Constructs a TutorViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the tutor card layout
         */
        TutorViewHolder(@NonNull ItemTutorCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a TutorProfile to the views in this ViewHolder.
         *
         * @param tutor the tutor profile to display
         */
        void bind(@NonNull TutorProfile tutor) {
            // Avatar: use Glide if photo URL exists, otherwise show initials
            if (tutor.getPhotoUrl() != null && !tutor.getPhotoUrl().isEmpty()) {
                binding.ivAvatar.setVisibility(View.VISIBLE);
                binding.tvInitials.setVisibility(View.GONE);
                Glide.with(binding.getRoot().getContext())
                        .load(tutor.getPhotoUrl())
                        .circleCrop()
                        .placeholder(R.drawable.ic_person)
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

            // Name and subjects
            binding.tvName.setText(tutor.getFullName());
            binding.tvSubjects.setText(tutor.getSubjectsString());

            // Rating
            binding.tvRating.setText(String.format(Locale.US, "%.1f", tutor.getAverageRating()));
            binding.tvReviewCount.setText(String.format(Locale.US, "(%d reviews)",
                    tutor.getTotalReviews()));

            // Hourly rate
            binding.tvRate.setText(tutor.getFormattedRate());

            // Click listeners
            binding.getRoot().setOnClickListener(v -> listener.onClick(tutor));
            binding.btnBook.setOnClickListener(v -> listener.onBookClick(tutor));
        }
    }
}

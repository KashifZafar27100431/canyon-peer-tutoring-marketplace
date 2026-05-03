/*
 * ReviewAdapter.java
 *
 * Purpose: Displays review items with student info, rating stars, and comments
 * Layer:   Adapter
 * Pattern: ListAdapter with DiffUtil
 *
 * User Stories: US-07
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.databinding.ItemReviewBinding;
import com.canyon.tutoring.model.Review;
import com.canyon.tutoring.util.AvatarUtils;

import java.util.Objects;

/**
 * ListAdapter for displaying review items with student avatar initials,
 * name, date, star rating, and comment text.
 */
public class ReviewAdapter extends ListAdapter<Review, ReviewAdapter.ReviewViewHolder> {

    /** DiffUtil callback for comparing Review items by reviewId. */
    private static final DiffUtil.ItemCallback<Review> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Review>() {
                @Override
                public boolean areItemsTheSame(@NonNull Review oldItem,
                                               @NonNull Review newItem) {
                    String oldKey = oldItem.getReviewId();
                    String newKey = newItem.getReviewId();
                    if (oldKey != null && !oldKey.trim().isEmpty()
                        && newKey != null && !newKey.trim().isEmpty()) {
                    return oldKey.equals(newKey);
                    }

                    return Objects.equals(oldItem.getSessionId(), newItem.getSessionId())
                        && Objects.equals(oldItem.getStudentId(), newItem.getStudentId())
                        && Objects.equals(oldItem.getTutorId(), newItem.getTutorId())
                        && Objects.equals(oldItem.getCreatedAt(), newItem.getCreatedAt());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Review oldItem,
                                                  @NonNull Review newItem) {
                    return oldItem.getRating() == newItem.getRating()
                        && Objects.equals(oldItem.getComment(), newItem.getComment())
                        && Objects.equals(oldItem.getStudentName(), newItem.getStudentName())
                        && Objects.equals(oldItem.getStudentPhotoUrl(), newItem.getStudentPhotoUrl())
                        && Objects.equals(oldItem.getCreatedAt(), newItem.getCreatedAt());
                }
            };

    /**
     * Constructs a ReviewAdapter.
     */
    public ReviewAdapter() {
        super(DIFF_CALLBACK);
    }

    /**
     * Creates a new ViewHolder by inflating the review layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType the view type (unused)
     * @return a new ReviewViewHolder
     */
    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReviewBinding binding = ItemReviewBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ReviewViewHolder(binding);
    }

    /**
     * Binds review data to the ViewHolder at the given position.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** ViewHolder for review items using ViewBinding. */
    /**
     * Represents the ReviewViewHolder component.
     */
    static class ReviewViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for `item_review.xml` views. */
        /**
         * Holds the binding value.
         */
        private final ItemReviewBinding binding;

        /**
         * Constructs a ReviewViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the review layout
         */
        ReviewViewHolder(@NonNull ItemReviewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a Review to the views in this ViewHolder.
         *
         * @param review the review to display
         */
        void bind(@NonNull Review review) {
            // Student avatar initials
            String studentName = review.getStudentName() != null
                    ? review.getStudentName() : "";
            String initials = getInitials(studentName);
            AvatarUtils.setupAvatar(
                    binding.getRoot().getContext(),
                    binding.tvInitials,
                    studentName,
                    initials);

            // Name and date
            binding.tvName.setText(studentName);
            binding.tvDate.setText(review.getFormattedDate());

            // Rating stars
            binding.ratingBar.setRating(review.getRating());

            // Comment
            binding.tvComment.setText(review.getComment() != null
                    ? review.getComment() : "");
        }

        /**
         * Extracts initials from a full name string.
         *
         * @param name the full name
         * @return uppercase initials
         */
        private static String getInitials(String name) {
            if (name == null || name.isEmpty()) return "";
            String[] parts = name.trim().split("\\s+");
            StringBuilder sb = new StringBuilder();
            if (parts.length > 0 && !parts[0].isEmpty()) {
                sb.append(parts[0].charAt(0));
            }
            if (parts.length > 1 && !parts[parts.length - 1].isEmpty()) {
                sb.append(parts[parts.length - 1].charAt(0));
            }
            return sb.toString().toUpperCase();
        }
    }
}

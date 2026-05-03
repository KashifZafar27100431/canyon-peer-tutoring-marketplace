/*
 * TutorMiniCardAdapter.java
 *
 * Purpose: Displays compact horizontal tutor cards for the home screen
 * Layer:   Adapter
 * Pattern: ListAdapter with DiffUtil
 *
 * User Stories: US-03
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
import com.canyon.tutoring.databinding.ItemTutorMiniCardBinding;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.util.AvatarUtils;

import java.util.Locale;

/**
 * ListAdapter for displaying compact tutor cards in a horizontal scroll
 * on the home screen, showing avatar, name, rating, price, and book button.
 */
public class TutorMiniCardAdapter extends ListAdapter<TutorProfile, TutorMiniCardAdapter.MiniViewHolder> {

    /** DiffUtil callback for comparing TutorProfile items by tutorId. */
    private static final DiffUtil.ItemCallback<TutorProfile> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TutorProfile>() {
                @Override
                public boolean areItemsTheSame(@NonNull TutorProfile oldItem,
                                               @NonNull TutorProfile newItem) {
                    return oldItem.getTutorId() != null
                            && oldItem.getTutorId().equals(newItem.getTutorId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull TutorProfile oldItem,
                                                  @NonNull TutorProfile newItem) {
                    return oldItem.getFullName().equals(newItem.getFullName())
                            && oldItem.getHourlyRate() == newItem.getHourlyRate()
                            && oldItem.getAverageRating() == newItem.getAverageRating();
                }
            };

    /** Listener interface for mini tutor card interactions. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /** Called when the card is clicked. */
        void onClick(TutorProfile tutor);

        /** Called when the book button is clicked. */
        void onBookClick(TutorProfile tutor);
    }

    /**
     * Holds the listener value.
     */
    private final Listener listener;

    /**
     * Constructs a TutorMiniCardAdapter with the given listener.
     *
     * @param listener the callback for card click events
     */
    public TutorMiniCardAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /**
     * Creates a new ViewHolder by inflating the mini card layout.
     *
     * @param parent   the parent ViewGroup
     * @param viewType the view type (unused)
     * @return a new MiniViewHolder
     */
    @NonNull
    @Override
    public MiniViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTutorMiniCardBinding binding = ItemTutorMiniCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MiniViewHolder(binding);
    }

    /**
     * Binds tutor data to the ViewHolder at the given position.
     *
     * @param holder   the ViewHolder to bind
     * @param position the adapter position
     */
    @Override
    public void onBindViewHolder(@NonNull MiniViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** ViewHolder for compact tutor mini card items using ViewBinding. */
    /**
     * Represents the MiniViewHolder component.
     */
    class MiniViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for `item_tutor_mini_card.xml` views. */
        /**
         * Holds the binding value.
         */
        private final ItemTutorMiniCardBinding binding;

        /**
         * Constructs a MiniViewHolder with the given binding.
         *
         * @param binding the ViewBinding for the mini card layout
         */
        MiniViewHolder(@NonNull ItemTutorMiniCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * Binds a TutorProfile to the compact mini card views.
         *
         * @param tutor the tutor profile to display
         */
        void bind(@NonNull TutorProfile tutor) {
            // Avatar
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

            // Name, subject, rating, price
            binding.tvName.setText(tutor.getFullName());
            if (binding.tvSubject != null && tutor.getSubjects() != null && !tutor.getSubjects().isEmpty()) {
                binding.tvSubject.setText(tutor.getSubjects().get(0));
            }
            if (binding.tvRating != null) {
                binding.tvRating.setText(String.format(Locale.US, "%.1f", tutor.getAverageRating()));
            }
            binding.tvRate.setText(tutor.getFormattedRate());

            // Click listeners
            binding.getRoot().setOnClickListener(v -> listener.onClick(tutor));
            if (binding.btnBook != null) {
                binding.btnBook.setOnClickListener(v -> listener.onBookClick(tutor));
            }
        }
    }
}

/*
 * TimeSlotAdapter.java
 *
 * Purpose: Displays single-select time slots with deterministic booked states
 * Layer:   Adapter
 * Pattern: RecyclerView.Adapter
 *
 * User Stories: US-04, US-05
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ItemTimeSlotBinding;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Adapter for displaying time slots with deterministic booked logic.
 */
public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.TimeSlotViewHolder> {

    /** Listener for time slot selection. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /** Called when selection changes. */
        void onTimeSlotSelected(@Nullable String timeSlot);
    }

    /**
     * Holds the slots value.
     */
    private final List<String> slots = new ArrayList<>();
    /**
     * Holds the bookedSlots value.
     */
    private final Set<String> bookedSlots = new HashSet<>();
    /**
     * Holds the listener value.
     */
    private final Listener listener;

    /**
     * Holds the selectedPosition value.
     */
    private int selectedPosition = RecyclerView.NO_POSITION;

    /**
     * Creates a TimeSlotAdapter.
     *
     * @param listener callback for slot selection
     */
    public TimeSlotAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    /**
     * Updates slots and recomputes deterministic booked values for a date and tutor.
     *
     * @param timeSlots candidate slot labels
     * @param date selected date
     * @param tutorId tutor id used as deterministic seed
     */
    public void submitSlots(@NonNull List<String> timeSlots,
                            @NonNull LocalDate date,
                            @NonNull String tutorId) {
        slots.clear();
        slots.addAll(timeSlots);
        bookedSlots.clear();
        bookedSlots.addAll(generateBookedSlots(timeSlots, date, tutorId));

        if (selectedPosition != RecyclerView.NO_POSITION) {
            if (selectedPosition >= slots.size() || bookedSlots.contains(slots.get(selectedPosition))) {
                selectedPosition = RecyclerView.NO_POSITION;
                listener.onTimeSlotSelected(null);
            }
        }

        notifyDataSetChanged();
    }

    /**
     * Returns the currently selected slot.
     *
     * @return selected slot label or null
     */
    @Nullable
    public String getSelectedSlot() {
        if (selectedPosition == RecyclerView.NO_POSITION || selectedPosition >= slots.size()) {
            return null;
        }
        return slots.get(selectedPosition);
    }

    /**
     * Computes deterministic booked slots for a given date/tutor pair.
     *
     * @param timeSlots candidate slot labels
     * @param date date used as seed
     * @param tutorId tutor id used as seed
     * @return booked slot set
     */
    @NonNull
    public static Set<String> generateBookedSlots(@NonNull List<String> timeSlots,
                                                  @NonNull LocalDate date,
                                                  @NonNull String tutorId) {
        Set<String> booked = new HashSet<>();
        for (String slot : timeSlots) {
            int hash = Math.abs(Objects.hash(tutorId, date.toString(), slot.toLowerCase(Locale.US)));
            if (hash % 4 == 0) {
                booked.add(slot);
            }
        }
        return booked;
    }

    /**
     * Creates a ViewHolder for a selectable time slot row.
     *
     * @param parent parent container for slot rows
     * @param viewType adapter view type for the row
     * @return a new {@link TimeSlotViewHolder}
     */
    @NonNull
    @Override
    public TimeSlotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTimeSlotBinding binding = ItemTimeSlotBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TimeSlotViewHolder(binding);
    }

    /**
     * Binds the slot item for the given adapter position.
     *
     * @param holder row holder to update
     * @param position adapter position to bind
     */
    @Override
    public void onBindViewHolder(@NonNull TimeSlotViewHolder holder, int position) {
        holder.bind(position);
    }

    @Override
    /**
     * Returns the item count.
     *
     * @return the int value
     */
    public int getItemCount() {
        return slots.size();
    }

    /** ViewHolder for time slot rows. */
    /**
     * Represents the TimeSlotViewHolder component.
     */
    class TimeSlotViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for time slot item views. */
        /**
         * Holds the binding value.
         */
        private final ItemTimeSlotBinding binding;

        TimeSlotViewHolder(@NonNull ItemTimeSlotBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(int position) {
            Context context = binding.getRoot().getContext();
            String time = slots.get(position);
            boolean booked = bookedSlots.contains(time);
            boolean selected = selectedPosition == position;

            binding.tvTime.setText(time);
            binding.tvAvailability.setText(booked ? R.string.booked : R.string.available_now);

            if (booked) {
                binding.getRoot().setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorSlotUnavailableBg));
                binding.getRoot().setStrokeColor(ContextCompat.getColor(context, R.color.colorDisabledStroke));
                binding.tvTime.setTextColor(ContextCompat.getColor(context, R.color.colorTextHint));
                binding.tvAvailability.setTextColor(ContextCompat.getColor(context, R.color.colorTimeBooked));
                binding.getRoot().setEnabled(false);
                binding.getRoot().setAlpha(0.8f);
            } else if (selected) {
                binding.getRoot().setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorSlotSelectedBg));
                binding.getRoot().setStrokeColor(ContextCompat.getColor(context, R.color.colorPrimary));
                binding.tvTime.setTextColor(ContextCompat.getColor(context, R.color.colorPrimaryDark));
                binding.tvAvailability.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
                binding.getRoot().setEnabled(true);
                binding.getRoot().setAlpha(1f);
            } else {
                binding.getRoot().setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorSlotAvailableBg));
                binding.getRoot().setStrokeColor(ContextCompat.getColor(context, R.color.colorBorder));
                binding.tvTime.setTextColor(ContextCompat.getColor(context, R.color.colorTextPrimary));
                binding.tvAvailability.setTextColor(ContextCompat.getColor(context, R.color.colorSuccess));
                binding.getRoot().setEnabled(true);
                binding.getRoot().setAlpha(1f);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (booked) {
                    return;
                }
                int oldPosition = selectedPosition;
                selectedPosition = getBindingAdapterPosition();
                if (selectedPosition == RecyclerView.NO_POSITION) {
                    selectedPosition = oldPosition;
                    return;
                }
                if (oldPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(oldPosition);
                }
                notifyItemChanged(selectedPosition);
                listener.onTimeSlotSelected(slots.get(selectedPosition));
            });
        }
    }
}

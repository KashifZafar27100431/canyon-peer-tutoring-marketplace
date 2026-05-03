/*
 * DateChipAdapter.java
 *
 * Purpose: Displays a 14-day single-select date chip list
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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.ItemDateChipBinding;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying date chips with single-select behavior.
 */
public class DateChipAdapter extends RecyclerView.Adapter<DateChipAdapter.DateChipViewHolder> {

    /** Listener for date selection updates. */
    /**
     * Defines the listener contract.
     */
    public interface Listener {
        /** Called when a date is selected. */
        void onDateSelected(@NonNull LocalDate date);
    }

    /**
     * Holds the DAYS_COUNT value.
     */
    private static final int DAYS_COUNT = 14;

    /**
     * Holds the dates value.
     */
    private final List<LocalDate> dates = new ArrayList<>();
    /**
     * Holds the listener value.
     */
    private final Listener listener;
    /**
     * Holds the dayFormatter value.
     */
    private final DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.US);
    /**
     * Holds the dateFormatter value.
     */
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.US);

    /**
     * Holds the selectedPosition value.
     */
    private int selectedPosition = 0;

    /**
     * Creates a DateChipAdapter that starts from today.
     *
     * @param listener callback for selected date updates
     */
    public DateChipAdapter(@NonNull Listener listener) {
        this.listener = listener;
        setStartDate(LocalDate.now());
    }

    /**
     * Sets the first date in the 14-day range.
     *
     * @param startDate first date shown
     */
    public void setStartDate(@NonNull LocalDate startDate) {
        dates.clear();
        for (int i = 0; i < DAYS_COUNT; i++) {
            dates.add(startDate.plusDays(i));
        }
        selectedPosition = 0;
        notifyDataSetChanged();
        if (!dates.isEmpty()) {
            listener.onDateSelected(dates.get(selectedPosition));
        }
    }

    /**
     * Returns the currently selected date.
     *
     * @return selected LocalDate
     */
    @NonNull
    public LocalDate getSelectedDate() {
        if (dates.isEmpty()) {
            return LocalDate.now();
        }
        return dates.get(Math.max(0, Math.min(selectedPosition, dates.size() - 1)));
    }

    /**
     * Creates a ViewHolder for a selectable date chip.
     *
     * @param parent parent container for chip rows
     * @param viewType adapter view type for the row
     * @return a new {@link DateChipViewHolder}
     */
    @NonNull
    @Override
    public DateChipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDateChipBinding binding = ItemDateChipBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DateChipViewHolder(binding);
    }

    /**
     * Binds the date chip at the requested position.
     *
     * @param holder row holder to update
     * @param position adapter position to bind
     */
    @Override
    public void onBindViewHolder(@NonNull DateChipViewHolder holder, int position) {
        holder.bind(dates.get(position), position == selectedPosition);
    }

    @Override
    /**
     * Returns the item count.
     *
     * @return the int value
     */
    public int getItemCount() {
        return dates.size();
    }

    /** ViewHolder for date chips. */
    /**
     * Represents the DateChipViewHolder component.
     */
    class DateChipViewHolder extends RecyclerView.ViewHolder {

        /** Binding instance for date chip item views. */
        /**
         * Holds the binding value.
         */
        private final ItemDateChipBinding binding;

        DateChipViewHolder(@NonNull ItemDateChipBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull LocalDate date, boolean selected) {
            Context context = binding.getRoot().getContext();

            String dayText = date.equals(LocalDate.now())
                    ? context.getString(R.string.today)
                    : date.format(dayFormatter);
            binding.tvDayLabel.setText(dayText);
            binding.tvDateLabel.setText(date.format(dateFormatter));

            int backgroundColor = selected ? R.color.colorPrimaryContainer : R.color.colorSurface;
            int strokeColor = selected ? R.color.colorPrimary : R.color.colorBorder;
            int titleColor = selected ? R.color.colorPrimaryDark : R.color.colorTextPrimary;
            int subtitleColor = selected ? R.color.colorPrimary : R.color.colorTextSecondary;

            binding.getRoot().setCardBackgroundColor(ContextCompat.getColor(context, backgroundColor));
            binding.getRoot().setStrokeColor(ContextCompat.getColor(context, strokeColor));
            binding.tvDateLabel.setTextColor(ContextCompat.getColor(context, titleColor));
            binding.tvDayLabel.setTextColor(ContextCompat.getColor(context, subtitleColor));

            binding.getRoot().setOnClickListener(v -> {
                int oldPosition = selectedPosition;
                selectedPosition = getBindingAdapterPosition();
                if (selectedPosition == RecyclerView.NO_POSITION) {
                    selectedPosition = oldPosition;
                    return;
                }
                notifyItemChanged(oldPosition);
                notifyItemChanged(selectedPosition);
                listener.onDateSelected(dates.get(selectedPosition));
            });
        }
    }
}

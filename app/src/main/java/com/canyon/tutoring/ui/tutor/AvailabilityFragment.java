/*
 * AvailabilityFragment.java
 *
 * Purpose: Tutor weekly availability grid editor
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-32
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.tutor;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentAvailabilityBinding;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.repository.TutorRepository;
import com.canyon.tutoring.util.TutorAvailabilityPlanner;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fragment allowing tutors to set their weekly availability by
 * toggling time slots in a day x hour grid.
 */
public class AvailabilityFragment extends Fragment {

    /**
     * Holds the DAYS value.
     */
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private static final String[] TIMES = {
            "8:00 AM", "9:00 AM", "10:00 AM", "11:00 AM",
            "12:00 PM", "1:00 PM", "2:00 PM", "3:00 PM",
            "4:00 PM", "5:00 PM", "6:00 PM", "7:00 PM"
    };

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentAvailabilityBinding binding;
    /** Slot view references indexed by [dayIndex][timeIndex]. */
    /**
     * Holds the slotViews value.
     */
    private final View[][] slotViews = new View[DAYS.length][TIMES.length];
    /** Selection state indexed by [dayIndex][timeIndex]. */
    /**
     * Holds the selected value.
     */
    private final boolean[][] selected = new boolean[DAYS.length][TIMES.length];
    private final TutorRepository tutorRepository = new TutorRepository();
    private Map<String, List<String>> availabilityExceptions = new HashMap<>();
    private String currentTutorId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAvailabilityBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    /**
     * On view created.
     *
     * @param view the view value
     * @param savedInstanceState the savedInstanceState value
     */
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        buildGrid();
        loadAvailability();
        updateSubtitle();
        binding.btnSaveAvailability.setOnClickListener(v -> saveAvailability());
        binding.btnBlockTime.setOnClickListener(v -> showBlockTimeDialog());
    }

    /**
     * Pre-selects the default availability slots.
     * Mon 9am, Mon 2pm, Wed 10am, Wed 3pm, Wed 4pm, Fri 11am.
     */
    private void setDefaultSlots() {
        clearSelections();
        selected[0][1] = true;  // Mon 9am
        selected[0][6] = true;  // Mon 2pm
        selected[2][2] = true;  // Wed 10am
        selected[2][7] = true;  // Wed 3pm
        selected[2][8] = true;  // Wed 4pm
        selected[4][3] = true;  // Fri 11am
    }

    private void clearSelections() {
        for (int d = 0; d < DAYS.length; d++) {
            for (int t = 0; t < TIMES.length; t++) {
                selected[d][t] = false;
            }
        }
    }

    /**
     * Builds the day-header row and 11 time-slot rows programmatically
     * inside layoutAvailabilityGrid.
     */
    private void buildGrid() {
        LinearLayout grid = binding.layoutAvailabilityGrid;
        grid.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        int slotSize = (int) (44 * density);
        int timeLabelWidth = (int) (50 * density);
        int gap = (int) (6 * density);

        // ── Day header row ──────────────────────────────────────────────
        LinearLayout headerRow = new LinearLayout(requireContext());
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setPadding(0, 0, 0, (int) (8 * density));

        // Corner spacer aligned with time labels
        View corner = new View(requireContext());
        corner.setLayoutParams(new LinearLayout.LayoutParams(timeLabelWidth, slotSize));
        headerRow.addView(corner);

        for (String day : DAYS) {
            TextView tv = new TextView(requireContext());
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(slotSize + gap, slotSize);
            lp.setMarginStart(gap);
            tv.setLayoutParams(lp);
            tv.setText(day);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(13f);
            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorPrimary));
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            headerRow.addView(tv);
        }
        grid.addView(headerRow);

        // ── Time slot rows ───────────────────────────────────────────────
        for (int t = 0; t < TIMES.length; t++) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, slotSize);
            rowLp.bottomMargin = gap;
            row.setLayoutParams(rowLp);

            // Time label
            TextView timeLabel = new TextView(requireContext());
            LinearLayout.LayoutParams tlLp =
                    new LinearLayout.LayoutParams(timeLabelWidth, slotSize);
            timeLabel.setLayoutParams(tlLp);
            timeLabel.setText(TIMES[t]);
            timeLabel.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            timeLabel.setTextSize(12f);
            timeLabel.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.colorTextSecondary));
            timeLabel.setPadding(0, 0, (int) (10 * density), 0);
            row.addView(timeLabel);

            // Day slot cells
            for (int d = 0; d < DAYS.length; d++) {
                View slot = new View(requireContext());
                LinearLayout.LayoutParams slotLp =
                        new LinearLayout.LayoutParams(slotSize, slotSize);
                slotLp.setMarginStart(gap);
                slot.setLayoutParams(slotLp);
                slotViews[d][t] = slot;
                updateSlotAppearance(slot, selected[d][t]);

                final int day = d;
                final int time = t;
                slot.setOnClickListener(v -> {
                    selected[day][time] = !selected[day][time];
                    updateSlotAppearance(v, selected[day][time]);
                    updateSubtitle();
                });
                row.addView(slot);
            }
            grid.addView(row);
        }
    }

    /**
     * Sets the background drawable on a slot view based on its selected state.
     *
     * @param slot       the slot View to update
     * @param isSelected true if the slot is selected (available)
     */
    private void updateSlotAppearance(View slot, boolean isSelected) {
        slot.setBackground(ContextCompat.getDrawable(requireContext(),
                isSelected ? R.drawable.bg_slot_selected : R.drawable.bg_slot_empty));
    }

    /**
     * Updates the subtitle TextView to reflect the current number of selected slots.
     */
    private void updateSubtitle() {
        int count = 0;
        for (boolean[] row : selected) {
            for (boolean b : row) {
                if (b) count++;
            }
        }
        if (binding != null) {
            binding.tvAvailabilitySubtitle.setText(
                    getString(R.string.availability_subtitle_format, count));
        }
    }

    /**
     * Saves the selected availability grid to Firestore via the tutorProfiles collection.
     * Disables the button while the write is in flight and re-enables on completion.
     */
    private void loadAvailability() {
        currentTutorId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (currentTutorId.isEmpty()) {
            setDefaultSlots();
            refreshGridAppearance();
            return;
        }

        tutorRepository.getTutorById(currentTutorId,
                this::applyTutorProfile,
                error -> {
                    setDefaultSlots();
                    refreshGridAppearance();
                    updateSubtitle();
                });
    }

    private void applyTutorProfile(TutorProfile profile) {
        clearSelections();
        Map<String, List<String>> availability = profile != null
                ? TutorAvailabilityPlanner.normalizeAvailability(profile.getAvailability())
                : new HashMap<>();
        availabilityExceptions = profile != null
                ? TutorAvailabilityPlanner.normalizeExceptions(profile.getAvailabilityExceptions())
                : new HashMap<>();

        if (availability.isEmpty()) {
            setDefaultSlots();
        } else {
            for (int d = 0; d < DAYS.length; d++) {
                List<String> slots = availability.get(DAYS[d]);
                if (slots == null) {
                    continue;
                }
                for (int t = 0; t < TIMES.length; t++) {
                    selected[d][t] = slots.contains(TIMES[t]);
                }
            }
        }
        refreshGridAppearance();
        updateSubtitle();
        updateBlockedSummary();
    }

    private void refreshGridAppearance() {
        for (int d = 0; d < DAYS.length; d++) {
            for (int t = 0; t < TIMES.length; t++) {
                if (slotViews[d][t] != null) {
                    updateSlotAppearance(slotViews[d][t], selected[d][t]);
                }
            }
        }
    }

    private void showBlockTimeDialog() {
        if (binding == null) return;
        LinearLayout form = new LinearLayout(requireContext());
        form.setOrientation(LinearLayout.VERTICAL);
        int padding = getResources().getDimensionPixelSize(R.dimen.spacing_md);
        form.setPadding(padding, 0, padding, 0);

        DatePicker datePicker = new DatePicker(requireContext());
        datePicker.setMinDate(System.currentTimeMillis() - 1000L);
        Spinner slotSpinner = new Spinner(requireContext());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, TIMES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        slotSpinner.setAdapter(adapter);

        form.addView(datePicker);
        form.addView(slotSpinner);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.block_time)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.block_time, (dialog, which) -> {
                    Calendar date = Calendar.getInstance();
                    date.set(datePicker.getYear(), datePicker.getMonth(), datePicker.getDayOfMonth(),
                            0, 0, 0);
                    date.set(Calendar.MILLISECOND, 0);
                    String key = TutorAvailabilityPlanner.dateKey(date);
                    String slot = TutorAvailabilityPlanner.normalizeSlot(
                            (String) slotSpinner.getSelectedItem());
                    List<String> slots = availabilityExceptions.get(key);
                    if (slots == null) {
                        slots = new ArrayList<>();
                        availabilityExceptions.put(key, slots);
                    }
                    if (slots.contains(slot)) {
                        slots.remove(slot);
                        if (slots.isEmpty()) {
                            availabilityExceptions.remove(key);
                        }
                    } else {
                        slots.add(slot);
                    }
                    updateBlockedSummary();
                })
                .show();
    }

    private void updateBlockedSummary() {
        if (binding == null) return;
        int blockedCount = 0;
        for (List<String> slots : availabilityExceptions.values()) {
            blockedCount += slots != null ? slots.size() : 0;
        }
        binding.tvBlockedSummary.setText(blockedCount == 0
                ? getString(R.string.no_blocked_slots)
                : getResources().getQuantityString(R.plurals.blocked_slots_count, blockedCount, blockedCount));
    }

    private void saveAvailability() {
        if (binding == null) return;
        binding.btnSaveAvailability.setEnabled(false);

        Map<String, List<String>> availability = new HashMap<>();
        for (int d = 0; d < DAYS.length; d++) {
            List<String> slots = new ArrayList<>();
            for (int t = 0; t < TIMES.length; t++) {
                if (selected[d][t]) slots.add(TIMES[t]);
            }
            availability.put(DAYS[d], slots);
        }

        if (currentTutorId.isEmpty()) {
            Snackbar.make(binding.getRoot(),
                    getString(R.string.error_generic), Snackbar.LENGTH_SHORT).show();
            binding.btnSaveAvailability.setEnabled(true);
            return;
        }

        tutorRepository.updateAvailabilitySettings(currentTutorId,
                TutorAvailabilityPlanner.normalizeAvailability(availability),
                TutorAvailabilityPlanner.normalizeExceptions(availabilityExceptions),
                aVoid -> {
                    if (binding != null) {
                        Snackbar.make(binding.getRoot(),
                                getString(R.string.availability_saved),
                                Snackbar.LENGTH_SHORT).show();
                        binding.btnSaveAvailability.setEnabled(true);
                    }
                },
                error -> {
                    if (binding != null) {
                        Snackbar.make(binding.getRoot(),
                                error != null && !error.trim().isEmpty()
                                        ? error : getString(R.string.error_generic),
                                Snackbar.LENGTH_SHORT).show();
                        binding.btnSaveAvailability.setEnabled(true);
                    }
                });
    }

    @Override
    /**
     * On destroy view.
     */
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

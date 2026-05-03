/*
 * BookSessionFragment.java
 *
 * Purpose: Multi-step booking wizard for scheduling a tutoring session
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-05, US-06
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.student;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentBookSessionBinding;
import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.viewmodel.BookSessionViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Fragment implementing a 3-step booking wizard:
 * Step 0 (layoutStep1) — Select date and time slot
 * Step 1 (layoutStep2) — Choose subject, duration, add notes, confirm
 * Step 2 (layoutStep3) — Booking confirmation success screen
 */
public class BookSessionFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentBookSessionBinding binding;
    /**
     * Holds the viewModel value.
     */
    private BookSessionViewModel viewModel;
    /**
     * Holds the tutorId value.
     */
    private String tutorId;
    /**
     * Stores the dateAdapter instance.
     */
    private DateAdapter dateAdapter;
    /**
     * Stores the timeSlotAdapter instance.
     */
    private TimeSlotAdapter timeSlotAdapter;
    /**
     * Holds the selectedCalendar value.
     */
    private Calendar selectedCalendar;
    /**
     * Holds the selectedTime value.
     */
    private String selectedTime;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBookSessionBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(BookSessionViewModel.class);

        if (getArguments() != null) {
            tutorId = getArguments().getString("tutorId");
        }

        setupDateRecycler();
        setupTimeSlotRecycler();
        setupBackNavigation();
        setupStep2();
        setupStep3();
        observeViewModel();

        if (tutorId != null) {
            viewModel.loadTutor(tutorId);
        }

        FirebaseUser fbUser = FirebaseAuth.getInstance().getCurrentUser();
        if (fbUser != null) {
            viewModel.loadStudentInfo(fbUser.getUid(),
                    fbUser.getDisplayName() != null ? fbUser.getDisplayName() : "");
        }

        binding.btnContinue.setOnClickListener(v -> {
            if (selectedCalendar == null) {
                showMessage(getString(R.string.select_date_prompt));
                return;
            }
            if (selectedTime == null) {
                showMessage(getString(R.string.select_time_prompt));
                return;
            }
            viewModel.nextStep();
        });
    }

    /**
     * Sets up the date selection RecyclerView with the next 14 days.
     */
    private void setupDateRecycler() {
        List<Calendar> dates = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 14; i++) {
            Calendar day = Calendar.getInstance();
            day.setTimeInMillis(cal.getTimeInMillis());
            dates.add(day);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        dateAdapter = new DateAdapter(dates, date -> {
            selectedCalendar = date;
            selectedTime = null;
            viewModel.setDate(date);
            dateAdapter.setSelectedIndex(dates.indexOf(date));
        });

        binding.rvDates.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvDates.setAdapter(dateAdapter);
    }

    /**
     * Sets up the time slot RecyclerView with a grid of time options.
     */
    private void setupTimeSlotRecycler() {
        timeSlotAdapter = new TimeSlotAdapter(time -> {
            selectedTime = time;
            viewModel.setTime(time);
        });

        binding.rvTimeSlots.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        binding.rvTimeSlots.setAdapter(timeSlotAdapter);
    }

    /**
     * Configures Step 2 UI: subject dropdown, duration radio buttons,
     * notes field, and confirm booking button.
     */
    private void setupStep2() {
        String[] subjects = requireContext().getResources().getStringArray(R.array.subjects);
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, subjects);
        binding.spinnerSubject.setAdapter(subjectAdapter);

        binding.rgDuration.setOnCheckedChangeListener((group, checkedId) -> {
            int minutes = 60;
            if (checkedId == R.id.rb30min) {
                minutes = 30;
            } else if (checkedId == R.id.rb60min) {
                minutes = 60;
            } else if (checkedId == R.id.rb90min) {
                minutes = 90;
            }
            viewModel.setDuration(minutes);
        });

        binding.btnConfirmBooking.setOnClickListener(v -> {
            String subject = binding.spinnerSubject.getText() != null
                    ? binding.spinnerSubject.getText().toString().trim() : "";
            String notes = binding.etNotes.getText() != null
                    ? binding.etNotes.getText().toString().trim() : "";

            if (subject.isEmpty()) {
                showMessage(getString(R.string.select_subject_prompt));
                return;
            }

            viewModel.setSubject(subject);
            viewModel.setNotes(notes);

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            String studentId = user != null ? user.getUid() : "";
            String studentName = user != null && user.getDisplayName() != null
                    ? user.getDisplayName() : "";

            viewModel.confirmBooking(studentId, studentName);
        });
    }

    /**
     * Configures Step 3 success screen buttons.
     */
    private void setupStep3() {
        binding.btnViewSessions.setOnClickListener(v -> safeNavigate(R.id.nav_sessions, null));
        binding.btnBackToHome.setOnClickListener(v -> safeNavigate(R.id.nav_home, null));
    }

    /**
     * Allows the student to return to the tutor profile from the booking wizard.
     */
    private void setupBackNavigation() {
        binding.btnBack.setOnClickListener(v -> safeNavigateUp());
    }

    /**
     * Observes ViewModel LiveData to update wizard step visibility and price summary.
     */
    private void observeViewModel() {
        viewModel.getCurrentStep().observe(getViewLifecycleOwner(), step -> {
            if (step == null) return;
            binding.layoutStep1.setVisibility(step == 0 ? View.VISIBLE : View.GONE);
            binding.layoutStep2.setVisibility(step == 1 ? View.VISIBLE : View.GONE);
            binding.layoutStep3.setVisibility(step == 2 ? View.VISIBLE : View.GONE);
            binding.btnContinue.setVisibility(step == 0 ? View.VISIBLE : View.GONE);
            binding.btnBack.setVisibility(step == 2 ? View.GONE : View.VISIBLE);
        });

        viewModel.getTutor().observe(getViewLifecycleOwner(), tutor -> {
            if (tutor != null) {
                binding.tvHourlyRate.setText(CurrencyUtils.formatCurrency(tutor.getHourlyRate()));
                updateTotalCost(tutor);
            }
        });

        viewModel.getSelectedDuration().observe(getViewLifecycleOwner(), duration -> {
            TutorProfile tutor = viewModel.getTutor().getValue();
            if (tutor != null && duration != null) {
                double total = (tutor.getHourlyRate() * duration) / 60.0;
                binding.tvTotalCost.setText(CurrencyUtils.formatCurrency(total));
            }
        });

        viewModel.getAvailableTimeSlots().observe(getViewLifecycleOwner(), slots -> {
            List<String> safeSlots = slots != null ? slots : new ArrayList<>();
            timeSlotAdapter.submitSlots(safeSlots);
            if (safeSlots.isEmpty()
                    && selectedCalendar != null
                    && viewModel.getTutor().getValue() != null) {
                selectedTime = null;
                showMessage("No open slots for this date. Try another date or duration.");
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            binding.progressBar.setVisibility(loading != null && loading ? View.VISIBLE : View.GONE);
            binding.btnConfirmBooking.setEnabled(loading == null || !loading);
        });

        viewModel.getBookingResult().observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                // Populate summary before advancing to step 3
                TutorProfile tutor = viewModel.getTutor().getValue();
                Calendar date = viewModel.getSelectedDate().getValue();
                String time = viewModel.getSelectedTime().getValue();
                String subject = viewModel.getSelectedSubject().getValue();
                Integer mins = viewModel.getSelectedDuration().getValue();
                if (tutor != null && date != null && time != null) {
                    String tutorName = tutor.getDisplayName() != null
                            ? tutor.getDisplayName() : tutor.getFullName();
                    String dateStr = new java.text.SimpleDateFormat("EEE, MMM d", Locale.US)
                            .format(date.getTime());
                    int dur = mins != null ? mins : 60;
                    double total = (tutor.getHourlyRate() * dur) / 60.0;
                    String summary = subject + " with " + tutorName
                            + "\n" + dateStr + " at " + time
                            + "\n" + dur + " min · "
                            + com.canyon.tutoring.util.CurrencyUtils.formatCurrency(total)
                            + "\n\nWaiting for tutor to accept your request.";
                    binding.tvBookingSummary.setText(summary);
                } else {
                    binding.tvBookingSummary.setText(getString(R.string.booking_success_msg));
                }
                viewModel.nextStep();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                showError(err);
            }
        });
    }

    /**
     * Updates the total cost display based on the tutor hourly rate and selected duration.
     *
     * @param tutor the loaded tutor profile
     */
    private void updateTotalCost(@NonNull TutorProfile tutor) {
        Integer duration = viewModel.getSelectedDuration().getValue();
        int minutes = duration != null ? duration : 60;
        double total = (tutor.getHourlyRate() * minutes) / 60.0;
        binding.tvTotalCost.setText(CurrencyUtils.formatCurrency(total));
    }

    /**
     * Displays a user-friendly error message via Snackbar.
     */
    private void showError(String message) {
        Snackbar.make(binding.getRoot(),
                message != null && !message.trim().isEmpty()
                        ? message : getString(R.string.error_generic),
                Snackbar.LENGTH_LONG).show();
    }

    /**
     * Displays a short informational message via Snackbar.
     *
     * @param message the message to show
     */
    private void showMessage(String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
    }

    /**
     * Safely navigates by checking for a current-destination action or graph destination.
     *
     * @param id action or destination resource ID
     * @param args optional navigation args
     */
    private void safeNavigate(int id, @Nullable Bundle args) {
        if (binding == null) return;
        NavController navController = Navigation.findNavController(binding.getRoot());
        if (navController.getCurrentDestination() == null) return;

        boolean hasAction = navController.getCurrentDestination().getAction(id) != null;
        boolean hasDestination = navController.getGraph().findNode(id) != null;
        if (hasAction || hasDestination) {
            if (args == null) {
                navController.navigate(id);
            } else {
                navController.navigate(id, args);
            }
        }
    }

    /**
     * Navigates back to the screen that launched this booking flow.
     */
    private void safeNavigateUp() {
        if (binding == null || !isAdded()) return;
        try {
            NavController navController = Navigation.findNavController(binding.getRoot());
            if (!navController.navigateUp()) {
                navController.popBackStack();
            }
        } catch (IllegalArgumentException | IllegalStateException ignored) {
        }
    }

    @Override
    /**
     * On destroy view.
     */
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ---- Inner RecyclerView Adapters ----

    /**
     * Adapter for the horizontal date selection strip showing the next 14 days.
     */
    private static class DateAdapter extends RecyclerView.Adapter<DateAdapter.DateVH> {

        /** Callback for date selection. */
        /**
         * Defines the on date click contract.
         */
        interface OnDateClick {
            /** Called when a date chip is tapped. */
            void onDate(Calendar date);
        }

        /**
         * Holds the dates value.
         */
        private final List<Calendar> dates;
        /**
         * Stores the listener instance.
         */
        private final OnDateClick listener;
        /**
         * Holds the selectedIndex value.
         */
        private int selectedIndex = -1;
        /**
         * Holds the DAY_FMT value.
         */
        private static final SimpleDateFormat DAY_FMT = new SimpleDateFormat("EEE", Locale.US);
        /**
         * Holds the NUM_FMT value.
         */
        private static final SimpleDateFormat NUM_FMT = new SimpleDateFormat("d", Locale.US);

        DateAdapter(List<Calendar> dates, OnDateClick listener) {
            this.dates = dates;
            this.listener = listener;
        }

        /**
         * Updates the selected chip and refreshes old and new positions.
         *
         * @param index adapter position of the newly selected date
         */
        void setSelectedIndex(int index) {
            int old = selectedIndex;
            selectedIndex = index;
            if (old >= 0) notifyItemChanged(old);
            notifyItemChanged(index);
        }

        @NonNull
        @Override
        /**
         * On create view holder and returns the result.
         *
         * @param parent the parent value
         * @param viewType the viewType value
         * @return the DateVH value
         */
        public DateVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LinearLayout ll = new LinearLayout(parent.getContext());
            ll.setOrientation(LinearLayout.VERTICAL);
            ll.setGravity(Gravity.CENTER);
            ll.setPadding(24, 16, 24, 16);
            ll.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            TextView tvDay = new TextView(parent.getContext());
            tvDay.setTextSize(10f);
            tvDay.setGravity(Gravity.CENTER);
            TextView tvNum = new TextView(parent.getContext());
            tvNum.setTextSize(18f);
            tvNum.setGravity(Gravity.CENTER);
            ll.addView(tvDay);
            ll.addView(tvNum);
            return new DateVH(ll, tvDay, tvNum);
        }

        @Override
        /**
         * On bind view holder.
         *
         * @param h the h value
         * @param position the position value
         */
        public void onBindViewHolder(@NonNull DateVH h, int position) {
            Calendar cal = dates.get(position);
            h.tvDay.setText(DAY_FMT.format(cal.getTime()));
            h.tvNum.setText(NUM_FMT.format(cal.getTime()));
            h.root.setAlpha(position == selectedIndex ? 1.0f : 0.6f);
            h.root.setOnClickListener(v -> listener.onDate(dates.get(h.getAdapterPosition())));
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

        /**
         * Represents the DateVH component.
         */
        static class DateVH extends RecyclerView.ViewHolder {
            final LinearLayout root;
            final TextView tvDay;
            final TextView tvNum;

            DateVH(LinearLayout root, TextView tvDay, TextView tvNum) {
                super(root);
                this.root = root;
                this.tvDay = tvDay;
                this.tvNum = tvNum;
            }
        }
    }

    /**
     * Adapter for the time slot grid allowing the user to pick a session start time.
     */
    private static class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.SlotVH> {

        /** Callback for time slot selection. */
        /**
         * Defines the on slot click contract.
         */
        interface OnSlotClick {
            /** Called when a time slot button is tapped. */
            void onSlot(String time);
        }

        /**
         * Holds the slots value.
         */
        private final List<String> slots = new ArrayList<>();
        /**
         * Stores the listener instance.
         */
        private final OnSlotClick listener;
        /**
         * Holds the selectedIndex value.
         */
        private int selectedIndex = -1;

        TimeSlotAdapter(OnSlotClick listener) {
            this.listener = listener;
        }

        void submitSlots(List<String> newSlots) {
            slots.clear();
            if (newSlots != null) {
                slots.addAll(newSlots);
            }
            selectedIndex = -1;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        /**
         * On create view holder and returns the result.
         *
         * @param parent the parent value
         * @param viewType the viewType value
         * @return the SlotVH value
         */
        public SlotVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            TextView tv = new TextView(parent.getContext());
            tv.setTextSize(13f);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(8, 24, 8, 24);
            tv.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            return new SlotVH(tv);
        }

        @Override
        /**
         * On bind view holder.
         *
         * @param h the h value
         * @param position the position value
         */
        public void onBindViewHolder(@NonNull SlotVH h, int position) {
            h.tv.setText(slots.get(position));
            h.tv.setAlpha(position == selectedIndex ? 1.0f : 0.6f);
            h.tv.setOnClickListener(v -> {
                int old = selectedIndex;
                selectedIndex = h.getAdapterPosition();
                if (old >= 0) notifyItemChanged(old);
                notifyItemChanged(selectedIndex);
                listener.onSlot(slots.get(h.getAdapterPosition()));
            });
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

        /**
         * Represents the SlotVH component.
         */
        static class SlotVH extends RecyclerView.ViewHolder {
            final TextView tv;

            SlotVH(TextView tv) {
                super(tv);
                this.tv = tv;
            }
        }
    }
}

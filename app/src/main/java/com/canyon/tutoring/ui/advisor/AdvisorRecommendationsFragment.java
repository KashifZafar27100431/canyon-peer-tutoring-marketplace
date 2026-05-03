package com.canyon.tutoring.ui.advisor;

import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.canyon.tutoring.model.TutorProfile;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.viewmodel.AdvisorViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class AdvisorRecommendationsFragment extends Fragment {
    private AdvisorViewModel viewModel;
    private LinearLayout studentContainer;
    private LinearLayout tutorContainer;
    private ProgressBar progressBar;
    private EditText subjectInput;
    private TextView selectedStudentText;
    private String studentId = "";
    private String studentName = "student";

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        if (getArguments() != null) {
            studentId = getArguments().getString("studentId", "");
            studentName = getArguments().getString("studentName", "student");
        }
        ScrollView scrollView = new ScrollView(requireContext());
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(24));
        scrollView.addView(root);

        root.addView(title("Recommend Tutors"));
        selectedStudentText = body("");
        root.addView(selectedStudentText);
        studentContainer = new LinearLayout(requireContext());
        studentContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(studentContainer);
        subjectInput = new EditText(requireContext());
        subjectInput.setHint("Subject focus");
        subjectInput.setSingleLine(true);
        subjectInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        subjectInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean searchAction = actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_DONE;
            boolean enterKey = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_UP;
            if (searchAction || enterKey) {
                findTutorsForSubject();
                finishSubjectInput();
                return true;
            }
            return false;
        });
        MaterialButton search = new MaterialButton(requireContext());
        search.setText("Find Tutors");
        search.setOnClickListener(v -> {
            findTutorsForSubject();
            finishSubjectInput();
        });
        progressBar = new ProgressBar(requireContext());
        tutorContainer = new LinearLayout(requireContext());
        tutorContainer.setOrientation(LinearLayout.VERTICAL);

        root.addView(subjectInput);
        root.addView(search);
        root.addView(progressBar);
        root.addView(tutorContainer);
        return scrollView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AdvisorViewModel.class);
        observe();
        if (studentId == null || studentId.trim().isEmpty()) {
            String advisorId = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
            selectedStudentText.setText("Select a student before recommending a tutor.");
            viewModel.loadAssignedStudents(advisorId);
        } else {
            selectedStudentText.setText("Choose a tutor to recommend to " + studentName + ".");
        }
        viewModel.loadTutors("");
    }

    private void observe() {
        viewModel.getStudents().observe(getViewLifecycleOwner(), this::renderStudents);
        viewModel.getTutors().observe(getViewLifecycleOwner(), this::renderTutors);
        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                progressBar.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getAction().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Snackbar.make(requireView(), msg, Snackbar.LENGTH_LONG).show();
        });
        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) Snackbar.make(requireView(), error, Snackbar.LENGTH_LONG).show();
        });
    }

    private void renderStudents(List<User> students) {
        studentContainer.removeAllViews();
        if (studentId != null && !studentId.trim().isEmpty()) {
            studentContainer.setVisibility(View.GONE);
            return;
        }
        studentContainer.setVisibility(View.VISIBLE);
        if (students == null || students.isEmpty()) {
            studentContainer.addView(body("No students are available for recommendations."));
            return;
        }
        for (User student : students) {
            MaterialCardView card = new MaterialCardView(requireContext());
            card.setRadius(dp(8));
            card.setUseCompatPadding(true);
            LinearLayout content = new LinearLayout(requireContext());
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(14), dp(12), dp(14), dp(12));
            content.addView(title(nonEmpty(student.getFullName(), "Student")));
            content.addView(body(nonEmpty(student.getEmail(), "")));
            MaterialButton select = new MaterialButton(requireContext());
            select.setText("Select Student");
            select.setOnClickListener(v -> {
                studentId = nonEmpty(student.getUid(), "");
                studentName = nonEmpty(student.getFullName(), "student");
                selectedStudentText.setText("Choose a tutor to recommend to " + studentName + ".");
                renderStudents(null);
            });
            content.addView(select);
            card.addView(content);
            studentContainer.addView(card);
        }
    }

    private void renderTutors(List<TutorProfile> tutors) {
        tutorContainer.removeAllViews();
        if (tutors == null || tutors.isEmpty()) {
            tutorContainer.addView(body("No tutors found for this subject."));
            return;
        }
        for (TutorProfile tutor : tutors) {
            MaterialCardView card = new MaterialCardView(requireContext());
            card.setRadius(dp(8));
            card.setUseCompatPadding(true);
            LinearLayout content = new LinearLayout(requireContext());
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(14), dp(12), dp(14), dp(12));
            content.addView(title(nonEmpty(tutor.getFullName(), "Tutor")));
            content.addView(body("Subjects: " + nonEmpty(tutor.getSubjectsString(), "General")
                    + "\nRating: " + String.format(java.util.Locale.US, "%.1f", tutor.getAverageRating())
                    + "\nRate: " + tutor.getFormattedRate()));
            MaterialButton recommend = new MaterialButton(requireContext());
            recommend.setText("Recommend");
            recommend.setOnClickListener(v -> {
                if (studentId == null || studentId.trim().isEmpty()) {
                    Snackbar.make(requireView(), "Select a student first.", Snackbar.LENGTH_LONG).show();
                    return;
                }
                String advisorId = FirebaseAuth.getInstance().getCurrentUser() != null
                        ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
                viewModel.recommendTutor(advisorId, studentId, tutor,
                        subjectInput.getText().toString(), "Recommended by academic advisor.");
            });
            content.addView(recommend);
            card.addView(content);
            tutorContainer.addView(card);
        }
    }

    private TextView title(String text) {
        TextView tv = new TextView(requireContext());
        tv.setText(text);
        tv.setTextSize(20);
        tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        tv.setTextColor(android.graphics.Color.rgb(33, 33, 33));
        tv.setPadding(0, dp(4), 0, dp(6));
        return tv;
    }

    private TextView body(String text) {
        TextView tv = new TextView(requireContext());
        tv.setText(text);
        tv.setTextSize(14);
        tv.setTextColor(android.graphics.Color.rgb(92, 92, 92));
        tv.setPadding(0, dp(2), 0, dp(10));
        return tv;
    }

    private String nonEmpty(String value, String fallback) {
        return value != null && !value.trim().isEmpty() ? value.trim() : fallback;
    }

    private void findTutorsForSubject() {
        if (viewModel != null && subjectInput != null) {
            viewModel.loadTutors(subjectInput.getText() != null
                    ? subjectInput.getText().toString().trim() : "");
        }
    }

    private void finishSubjectInput() {
        if (subjectInput == null) return;
        subjectInput.clearFocus();
        InputMethodManager imm = (InputMethodManager) requireContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(subjectInput.getWindowToken(), 0);
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}

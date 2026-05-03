package com.canyon.tutoring.ui.advisor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.canyon.tutoring.R;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.viewmodel.AdvisorViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class AdvisorHomeFragment extends Fragment {
    private AdvisorViewModel viewModel;
    private LinearLayout listContainer;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        ScrollView scrollView = new ScrollView(requireContext());
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(24));
        scrollView.addView(root);

        TextView title = title("Assigned Students");
        TextView subtitle = body("You can only view students who accepted your link request.");
        progressBar = new ProgressBar(requireContext());
        listContainer = new LinearLayout(requireContext());
        listContainer.setOrientation(LinearLayout.VERTICAL);

        root.addView(title);
        root.addView(subtitle);
        root.addView(progressBar);
        root.addView(listContainer);
        return scrollView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AdvisorViewModel.class);
        observe();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            viewModel.loadAssignedStudents(FirebaseAuth.getInstance().getCurrentUser().getUid());
        }
    }

    private void observe() {
        viewModel.getStudents().observe(getViewLifecycleOwner(), this::renderStudents);
        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                progressBar.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(requireView(), error, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void renderStudents(List<User> students) {
        listContainer.removeAllViews();
        if (students == null || students.isEmpty()) {
            listContainer.addView(body("No assigned students found."));
            return;
        }
        for (User student : students) {
            listContainer.addView(studentCard(student));
        }
    }

    private View studentCard(User student) {
        MaterialCardView card = new MaterialCardView(requireContext());
        card.setRadius(dp(8));
        card.setCardElevation(dp(2));
        card.setUseCompatPadding(true);

        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(14), dp(14), dp(14));

        content.addView(title(nonEmpty(student.getFullName(), "Student")));
        content.addView(body(nonEmpty(student.getEmail(), "")));

        MaterialButton button = new MaterialButton(requireContext());
        button.setText("View Activity");
        button.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("studentId", student.getUid());
            args.putString("studentName", nonEmpty(student.getFullName(), "Student"));
            Navigation.findNavController(requireView())
                    .navigate(R.id.action_advisor_home_to_student_detail, args);
        });
        content.addView(button);
        card.addView(content);
        return card;
    }

    private TextView title(String text) {
        TextView tv = new TextView(requireContext());
        tv.setText(text);
        tv.setTextSize(22);
        tv.setTextColor(android.graphics.Color.rgb(33, 33, 33));
        tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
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

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}

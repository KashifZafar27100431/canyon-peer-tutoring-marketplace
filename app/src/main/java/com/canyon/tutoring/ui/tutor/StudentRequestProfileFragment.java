package com.canyon.tutoring.ui.tutor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.DialogDeclineReasonBinding;
import com.canyon.tutoring.databinding.FragmentStudentRequestProfileBinding;
import com.canyon.tutoring.model.Session;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.UserRepository;
import com.canyon.tutoring.util.AvatarUtils;
import com.canyon.tutoring.util.SessionReminderScheduler;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class StudentRequestProfileFragment extends Fragment {
    private FragmentStudentRequestProfileBinding binding;
    private final SessionRepository sessionRepository = new SessionRepository();
    private final UserRepository userRepository = new UserRepository();
    private String sessionId = "";
    private String studentId = "";
    private Session currentSession;
    private boolean canAct = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentRequestProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getArguments() != null) {
            sessionId = getArguments().getString("sessionId", "");
            studentId = getArguments().getString("studentId", "");
        }
        binding.btnAccept.setOnClickListener(v -> acceptRequest());
        binding.btnDecline.setOnClickListener(v -> showDeclineDialog());
        loadData();
    }

    private void loadData() {
        if (sessionId.isEmpty()) {
            showError(getString(R.string.error_not_found));
            return;
        }
        setLoading(true);
        sessionRepository.getSessionById(sessionId,
                session -> {
                    currentSession = session;
                    if (session != null && (studentId == null || studentId.isEmpty())) {
                        studentId = session.getStudentId();
                    }
                    bindSession(session);
                    loadStudentProfile();
                    loadStudentActivity();
                },
                error -> {
                    setLoading(false);
                    showError(error);
                });
    }

    private void loadStudentProfile() {
        if (studentId == null || studentId.isEmpty()) {
            bindFallbackStudent();
            setLoading(false);
            return;
        }
        userRepository.getUserById(studentId,
                user -> {
                    bindUser(user);
                    setLoading(false);
                },
                error -> {
                    bindFallbackStudent();
                    setLoading(false);
                });
    }

    private void bindUser(User user) {
        String name = user != null ? user.getFullName() : "";
        if (name == null || name.trim().isEmpty()) {
            name = currentSession != null ? currentSession.getStudentDisplayName() : "Student";
        }
        binding.tvName.setText(name);
        String initials = user != null ? user.getInitials() : "";
        if (initials == null || initials.trim().isEmpty()) {
            initials = currentSession != null ? currentSession.getStudentInitials() : "S";
        }
        binding.tvInitials.setText(initials);
        int avatarColor = AvatarUtils.getAvatarColor(name);
        if (binding.tvInitials.getBackground() != null) {
            binding.tvInitials.getBackground().mutate().setTint(avatarColor);
        }
    }

    private void bindFallbackStudent() {
        String name = currentSession != null ? currentSession.getStudentDisplayName() : "Student";
        binding.tvName.setText(name);
        binding.tvInitials.setText(currentSession != null ? currentSession.getStudentInitials() : "S");
        if (binding.tvInitials.getBackground() != null) {
            binding.tvInitials.getBackground().mutate().setTint(
                    ContextCompat.getColor(requireContext(), R.color.colorPrimary));
        }
    }

    private void bindSession(Session session) {
        if (session == null) return;
        String tutorId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (!tutorId.isEmpty() && !tutorId.equals(session.getTutorId())) {
            canAct = false;
        }
        binding.tvRequestedSubject.setText(session.getSubject() != null
                ? session.getSubject() : getString(R.string.general_subject));
        binding.tvRequestedSchedule.setText(session.getFormattedDateTime()
                + " - " + session.getDurationLabel());
        String notes = session.getNotes();
        binding.tvRequestedNotes.setText(notes != null && !notes.trim().isEmpty()
                ? notes.trim() : getString(R.string.note_hint));
    }

    private void loadStudentActivity() {
        if (studentId == null || studentId.isEmpty()) {
            bindActivity(new ArrayList<>());
            return;
        }
        sessionRepository.getSessionsByStudent(studentId,
                sessions -> bindActivity(sessions != null ? sessions : new ArrayList<>()),
                error -> bindActivity(new ArrayList<>()));
    }

    private void bindActivity(List<Session> sessions) {
        int completed = 0;
        int cancelled = 0;
        Set<String> subjects = new LinkedHashSet<>();
        for (Session session : sessions) {
            if (session == null) continue;
            if (session.isCompleted()) completed++;
            if (session.isCancelled()) cancelled++;
            if (session.getSubject() != null && !session.getSubject().trim().isEmpty()) {
                subjects.add(session.getSubject().trim());
            }
        }
        binding.tvCompleted.setText(getString(R.string.completed_sessions_short, completed));
        binding.tvCancelled.setText(getString(R.string.cancelled_sessions_short, cancelled));
        String subjectText = subjects.isEmpty()
                ? getString(R.string.general_subject)
                : String.join(", ", subjects);
        binding.tvSubjects.setText(getString(R.string.subjects_requested, subjectText));
    }

    private void acceptRequest() {
        if (currentSession == null) return;
        setLoading(true);
        sessionRepository.acceptSession(currentSession.getSessionId())
                .addOnSuccessListener(v -> sessionRepository.getSessionById(currentSession.getSessionId(),
                        session -> {
                            if (binding == null || !isAdded()) return;
                            setLoading(false);
                            SessionReminderScheduler.schedule(requireContext(), session);
                            Snackbar.make(binding.getRoot(), R.string.request_accepted_tutor,
                                    Snackbar.LENGTH_LONG).show();
                            Navigation.findNavController(binding.getRoot()).popBackStack();
                        },
                        error -> {
                            if (binding == null) return;
                            setLoading(false);
                            Navigation.findNavController(binding.getRoot()).popBackStack();
                        }))
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showError(getString(R.string.error_generic));
                });
    }

    private void showDeclineDialog() {
        if (currentSession == null) return;
        DialogDeclineReasonBinding dialogBinding = DialogDeclineReasonBinding.inflate(
                LayoutInflater.from(requireContext()));
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.decline_request)
                .setMessage(getString(R.string.decline_request_message,
                        currentSession.getStudentDisplayName()))
                .setView(dialogBinding.getRoot())
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.decline, (dialog, which) -> {
                    String reason = dialogBinding.etDeclineReason.getText() != null
                            ? dialogBinding.etDeclineReason.getText().toString().trim() : "";
                    declineRequest(reason);
                })
                .show();
    }

    private void declineRequest(String reason) {
        setLoading(true);
        sessionRepository.declineSession(currentSession.getSessionId(), reason)
                .addOnSuccessListener(v -> {
                    if (binding == null || !isAdded()) return;
                    setLoading(false);
                    SessionReminderScheduler.cancel(requireContext(), currentSession.getSessionId());
                    Snackbar.make(binding.getRoot(), R.string.request_declined, Snackbar.LENGTH_LONG).show();
                    Navigation.findNavController(binding.getRoot()).popBackStack();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showError(getString(R.string.error_generic));
                });
    }

    private void setLoading(boolean loading) {
        if (binding == null) return;
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnAccept.setEnabled(!loading && canAct);
        binding.btnDecline.setEnabled(!loading && canAct);
    }

    private void showError(String message) {
        if (binding != null) {
            Snackbar.make(binding.getRoot(),
                    message != null ? message : getString(R.string.error_generic),
                    Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

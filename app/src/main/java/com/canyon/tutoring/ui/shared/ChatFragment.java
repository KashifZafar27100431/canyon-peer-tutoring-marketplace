/*
 * ChatFragment.java
 *
 * Purpose: Real-time chat screen for a conversation
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-35, US-36
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.shared;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentChatBinding;
import com.canyon.tutoring.model.Message;
import com.canyon.tutoring.model.Report;
import com.canyon.tutoring.repository.ReportRepository;
import com.canyon.tutoring.util.FirestoreConstants;
import com.canyon.tutoring.ui.adapter.MessageAdapter;
import com.canyon.tutoring.viewmodel.ChatViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import com.google.firebase.Timestamp;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fragment providing real-time chat messaging within a conversation.
 */
public class ChatFragment extends Fragment {

    private FragmentChatBinding binding;
    private ChatViewModel viewModel;
    private MessageAdapter adapter;
    private String chatId;
    private String initialChatIdArg = "";
    private String currentUserId;
    private String otherUserId;
    private String otherUserName;
    private final ReportRepository reportRepository = new ReportRepository();

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ChatViewModel.class);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        currentUserId = user.getUid();

        if (getArguments() != null) {
            String rawChatId = getArguments().getString("chatId");
            initialChatIdArg = rawChatId != null ? rawChatId : "";
            otherUserId = getArguments().getString("otherUserId");
            otherUserName = getArguments().getString("otherUserName");

            if (otherUserId == null || otherUserId.trim().isEmpty()) {
                chatId = rawChatId;
            }
        }

        setupRecyclerView();
        setupHeader();
        setupSendButton();
        observeViewModel();

        if (otherUserId != null && !otherUserId.trim().isEmpty()) {
            resolveOrCreateChatAndStart();
        } else if (chatId != null && !chatId.trim().isEmpty()) {
            startChatListening();
        }
    }

    /**
     * Ensures the conversation document exists in Firestore using merge so existing
     * data is preserved. Creates with participant IDs and display name if new.
     *
     * @param canonicalChatId the sorted participant ID string
     * @param otherUserId     the other participant's UID
     */
    private void resolveOrCreateChatAndStart() {
        FirebaseFirestore.getInstance()
                .collection(FirestoreConstants.CHATS)
                .whereArrayContains(FirestoreConstants.FIELD_PARTICIPANTS, currentUserId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Object value = doc.get(FirestoreConstants.FIELD_PARTICIPANTS);
                        if (value instanceof List) {
                            @SuppressWarnings("unchecked")
                            List<String> participants = (List<String>) value;
                            if (participants.contains(otherUserId)) {
                                chatId = doc.getId();
                                startChatListening();
                                return;
                            }
                        }
                    }

                    chatId = !initialChatIdArg.trim().isEmpty()
                            ? initialChatIdArg
                            : canonicalChatId(currentUserId, otherUserId);
                    ensureChatHeader(chatId);
                    startChatListening();
                })
                .addOnFailureListener(e -> {
                    chatId = !initialChatIdArg.trim().isEmpty()
                            ? initialChatIdArg
                            : canonicalChatId(currentUserId, otherUserId);
                    ensureChatHeader(chatId);
                    startChatListening();
                });
    }

    private String canonicalChatId(String userA, String userB) {
        String[] parts = {userA, userB};
        Arrays.sort(parts);
        return parts[0] + "_" + parts[1];
    }

    private void ensureChatHeader(String targetChatId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        final String currentName = (user != null && user.getDisplayName() != null)
                ? user.getDisplayName() : "";
        final String currentPhoto = (user != null && user.getPhotoUrl() != null)
                ? user.getPhotoUrl().toString() : "";

        FirebaseFirestore.getInstance()
                .collection(FirestoreConstants.CHATS)
                .document(targetChatId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("chatId", targetChatId);
                        updates.put(FirestoreConstants.FIELD_PARTICIPANTS, Arrays.asList(currentUserId, otherUserId));
                        updates.put("participantNames." + currentUserId, currentName);
                        updates.put("participantNames." + otherUserId,
                                otherUserName != null ? otherUserName : "");
                        updates.put("participantPhotos." + currentUserId, currentPhoto);
                        updates.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
                        FirebaseFirestore.getInstance()
                                .collection(FirestoreConstants.CHATS)
                                .document(targetChatId)
                                .set(updates, SetOptions.merge());
                        return;
                    }

                    Map<String, String> names = new HashMap<>();
                    names.put(currentUserId, currentName);
                    names.put(otherUserId, otherUserName != null ? otherUserName : "");

                    Map<String, String> photos = new HashMap<>();
                    photos.put(currentUserId, currentPhoto);
                    photos.put(otherUserId, "");

                    Map<String, Integer> unread = new HashMap<>();
                    unread.put(currentUserId, 0);
                    unread.put(otherUserId, 0);

                    Map<String, Object> data = new HashMap<>();
                    data.put("chatId", targetChatId);
                    data.put(FirestoreConstants.FIELD_PARTICIPANTS, Arrays.asList(currentUserId, otherUserId));
                    data.put("participantNames", names);
                    data.put("participantPhotos", photos);
                    data.put("lastMessage", "");
                    data.put("lastMessageBy", "");
                    data.put("unreadCount", unread);
                    data.put(FirestoreConstants.FIELD_CREATED_AT, Timestamp.now());
                    data.put(FirestoreConstants.FIELD_UPDATED_AT, Timestamp.now());
                    FirebaseFirestore.getInstance()
                            .collection(FirestoreConstants.CHATS)
                            .document(targetChatId)
                            .set(data, SetOptions.merge());
                });
    }

    private void startChatListening() {
        if (chatId == null || chatId.trim().isEmpty()) return;
        viewModel.loadMessages(chatId);
        viewModel.markAsRead(chatId, currentUserId);
    }

    /**
     * Configures the conversation header and back navigation.
     */
    private void setupHeader() {
        String title = otherUserName != null && !otherUserName.trim().isEmpty()
                ? otherUserName.trim() : getString(R.string.chat);
        binding.tvChatTitle.setText(title);
        binding.btnBack.setOnClickListener(v -> safeNavigateUp());
    }

    /**
     * Sets up the messages RecyclerView.
     */
    private void setupRecyclerView() {
        adapter = new MessageAdapter(currentUserId, this::showReportMessageDialog);
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setStackFromEnd(true);
        binding.rvMessages.setLayoutManager(layoutManager);
        binding.rvMessages.setAdapter(adapter);
    }

    private void showReportMessageDialog(@Nullable Message message) {
        if (message == null || binding == null) return;
        if (message.getSenderId() == null || message.getSenderId().trim().isEmpty()) return;
        if (currentUserId.equals(message.getSenderId())) return;

        final android.widget.EditText input = new android.widget.EditText(requireContext());
        input.setHint(R.string.report_reason_hint);
        input.setMinLines(3);
        input.setMaxLines(5);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.report_message)
                .setView(input)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.submit, (dialog, which) -> {
                    String reason = input.getText() != null
                            ? input.getText().toString().trim() : "";
                    if (reason.isEmpty()) {
                        Snackbar.make(binding.getRoot(),
                                getString(R.string.error_required_fields),
                                Snackbar.LENGTH_LONG).show();
                        return;
                    }

                    Report report = new Report();
                    report.setReporterUid(currentUserId);
                    report.setReportedUid(message.getSenderId());
                    report.setCategory(getString(R.string.report_category_inappropriate));
                    report.setDescription(reason);
                    report.setSourceType("message");
                    report.setChatId(chatId);
                    report.setMessageId(message.getMessageId());
                    report.setStatus("pending");
                    report.setCreatedAt(Timestamp.now());

                    reportRepository.submitReport(report,
                            v -> Snackbar.make(binding.getRoot(),
                                    getString(R.string.report_submitted),
                                    Snackbar.LENGTH_LONG).show(),
                            e -> Snackbar.make(binding.getRoot(),
                                    getString(R.string.report_failed),
                                    Snackbar.LENGTH_LONG).show());
                })
                .show();
    }

    /**
     * Configures the send button click listener.
     */
    private void setupSendButton() {
        binding.btnSend.setOnClickListener(v -> {
            String text = binding.etMessage.getText() != null
                    ? binding.etMessage.getText().toString().trim() : "";
            if (text.isEmpty() || chatId == null) return;

            Message message = new Message();
            message.setSenderId(currentUserId);
            message.setContent(text);
            message.setSentAt(Timestamp.now());
            message.setRead(false);

            viewModel.sendMessage(chatId, message);
            binding.etMessage.setText("");
        });
    }

    /**
     * Navigates to the previous screen when this conversation was opened from a list or detail view.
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

    /**
     * Observes ViewModel LiveData and updates the UI accordingly.
     */
    private void observeViewModel() {
        viewModel.getMessages().observe(getViewLifecycleOwner(), messages -> {
            if (messages != null) {
                adapter.submitList(messages);
                if (!messages.isEmpty()) {
                    binding.rvMessages.scrollToPosition(messages.size() - 1);
                }
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(),
                        getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (viewModel != null) {
            viewModel.stopListening();
        }
        binding = null;
    }
}

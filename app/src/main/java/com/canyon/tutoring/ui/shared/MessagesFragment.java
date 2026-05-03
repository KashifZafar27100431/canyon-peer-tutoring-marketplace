/*
 * MessagesFragment.java
 *
 * Purpose: Displays the list of conversations for the current user
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-33, US-34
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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentMessagesBinding;
import com.canyon.tutoring.ui.adapter.ConversationAdapter;
import com.canyon.tutoring.util.PrefsHelper;
import com.canyon.tutoring.viewmodel.MessagesViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Fragment displaying the list of conversations for the current user.
 */
public class MessagesFragment extends Fragment {

    private FragmentMessagesBinding binding;
    private MessagesViewModel viewModel;
    private ConversationAdapter adapter;
    private String currentUserId;

    /** {@inheritDoc} */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMessagesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MessagesViewModel.class);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        currentUserId = user.getUid();
        String role = PrefsHelper.getLastKnownRole(requireContext());
        binding.fabNewMessage.setVisibility("tutor".equals(role) ? View.GONE : View.VISIBLE);

        setupRecyclerView();
        observeViewModel();
        viewModel.loadConversations(currentUserId);
    }

    /**
     * Sets up the conversations RecyclerView with its adapter.
     */
    private void setupRecyclerView() {
        adapter = new ConversationAdapter(currentUserId, conversation -> {
            if (conversation != null && conversation.getChatId() != null) {
                Bundle args = new Bundle();
                args.putString("chatId", conversation.getChatId());
                String otherName = conversation.getOtherParticipantName(currentUserId);
                String otherUserId = conversation.getOtherParticipantId(currentUserId);
                args.putString("otherUserName", otherName != null ? otherName : "");
                args.putString("otherUserId", otherUserId != null ? otherUserId : "");
                try {
                    Navigation.findNavController(requireView())
                            .navigate(R.id.action_messages_to_chat, args);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    // Prevent crash on double-tap or stale navigation
                }
            }
        });
        binding.rvConversations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvConversations.setAdapter(adapter);
    }

    /**
     * Observes ViewModel LiveData and updates the UI accordingly.
     */
    private void observeViewModel() {
        viewModel.getConversations().observe(getViewLifecycleOwner(), conversations -> {
            boolean empty = conversations == null || conversations.isEmpty();
            binding.rvConversations.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (!empty) {
                adapter.submitList(conversations);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE));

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
        binding = null;
    }
}

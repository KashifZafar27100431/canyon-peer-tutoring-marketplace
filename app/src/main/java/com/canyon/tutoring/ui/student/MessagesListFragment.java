/*
 * MessagesListFragment.java
 *
 * Purpose: Displays student conversations list with loading and empty states
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-33, US-34
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.student;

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
import com.canyon.tutoring.databinding.FragmentMessagesListBinding;
import com.canyon.tutoring.ui.adapter.ConversationAdapter;
import com.canyon.tutoring.viewmodel.MessagesViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Student-facing messages list screen.
 */
public class MessagesListFragment extends Fragment {

    /** ViewBinding reference for this fragment layout. */
    /**
     * Holds the binding value.
     */
    private FragmentMessagesListBinding binding;
    /**
     * Holds the viewModel value.
     */
    private MessagesViewModel viewModel;
    /**
     * Stores the adapter instance.
     */
    private ConversationAdapter adapter;
    /**
     * Holds the currentUserId value.
     */
    private String currentUserId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMessagesListBinding.inflate(inflater, container, false);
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
        viewModel = new ViewModelProvider(this).get(MessagesViewModel.class);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            showSnackbar(getString(R.string.error_auth));
            return;
        }
        currentUserId = user.getUid();

        setupRecyclerView();
        setupRefresh();
        observeViewModel();
        viewModel.loadConversations(currentUserId);
    }

    /**
     * Sets up recycler view.
     */
    private void setupRecyclerView() {
        adapter = new ConversationAdapter(currentUserId, conversation -> {
            if (conversation == null || binding == null) return;
            Bundle args = new Bundle();
            args.putString("chatId", conversation.getChatId());
            args.putString("otherUserName", conversation.getOtherParticipantName(currentUserId));
            args.putString("otherUserId", conversation.getOtherParticipantId(currentUserId));
            safeNavigate(R.id.action_messages_to_chat, args);
        });
        binding.rvConversations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvConversations.setAdapter(adapter);
    }

    /**
     * Sets up refresh.
     */
    private void setupRefresh() {
        binding.swipeRefresh.setOnRefreshListener(() -> {
            viewModel.loadConversations(currentUserId);
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    /**
     * Performs observe view model.
     */
    private void observeViewModel() {
        viewModel.getConversations().observe(getViewLifecycleOwner(), conversations -> {
            if (binding == null) return;
            boolean empty = conversations == null || conversations.isEmpty();
            binding.rvConversations.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (!empty) {
                adapter.submitList(conversations);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding == null) return;
            boolean isLoading = loading != null && loading;
            binding.shimmerLayout.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.rvConversations.setVisibility(isLoading ? View.GONE : binding.rvConversations.getVisibility());
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && binding != null) {
                showSnackbar(getString(R.string.error_generic));
            }
        });
    }

    /**
     * Show snackbar.
     *
     * @param message the message value
     */
    private void showSnackbar(@NonNull String message) {
        if (binding != null) {
            Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
        }
    }

    /**
     * Navigates to chat only when action exists on the active destination.
     *
     * @param actionId navigation action resource ID
     * @param args navigation args
     */
    private void safeNavigate(int actionId, @NonNull Bundle args) {
        if (binding == null) return;
        NavController navController = Navigation.findNavController(binding.getRoot());
        if (navController.getCurrentDestination() != null
                && navController.getCurrentDestination().getAction(actionId) != null) {
            navController.navigate(actionId, args);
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
}

/*
 * UserManagementFragment.java
 *
 * Purpose: Display and manage platform users with search and suspend/activate actions
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-29, US-30
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.admin;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentUserManagementBinding;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.ui.adapter.UserAdminAdapter;
import com.canyon.tutoring.viewmodel.AdminUsersViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Fragment displaying a searchable list of platform users with options
 * to suspend or activate user accounts via a popup menu.
 */
public class UserManagementFragment extends Fragment {

    private FragmentUserManagementBinding binding;
    private AdminUsersViewModel viewModel;
    private UserAdminAdapter userAdapter;

    /**
     * Inflates the user management layout using ViewBinding.
     *
     * @param inflater           the layout inflater
     * @param container          the parent container
     * @param savedInstanceState the saved instance state
     * @return the root view of the fragment
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentUserManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    /**
     * Initializes the ViewModel, sets up the UI, observes LiveData,
     * and triggers the initial user list load.
     *
     * @param view               the fragment root view
     * @param savedInstanceState the saved instance state
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AdminUsersViewModel.class);
        setupUI();
        observeViewModel();
        viewModel.loadUsers();
    }

    /**
     * Initializes the search EditText with a TextWatcher and sets up
     * the RecyclerView with the UserAdminAdapter and popup menu actions.
     */
    private void setupUI() {
        userAdapter = new UserAdminAdapter((user, anchorView) -> showUserOptionsMenu(user, anchorView));

        binding.rvUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvUsers.setAdapter(userAdapter);

        binding.etSearch.setSingleLine(true);
        binding.etSearch.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            boolean searchAction = actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_DONE;
            boolean enterKey = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_UP;
            if (searchAction || enterKey) {
                viewModel.searchUsers(v.getText() != null ? v.getText().toString().trim() : "");
                finishSearchInput(v);
                return true;
            }
            return false;
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.searchUsers(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void finishSearchInput(@NonNull View source) {
        source.clearFocus();
        InputMethodManager imm = (InputMethodManager) requireContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(source.getWindowToken(), 0);
        }
    }

    /**
     * Shows a popup menu with suspend/activate options for the given user.
     *
     * @param user       the user to manage
     * @param anchorView the view to anchor the popup menu to
     */
    private void showUserOptionsMenu(User user, View anchorView) {
        PopupMenu popup = new PopupMenu(requireContext(), anchorView);
        if (user.isActive()) {
            popup.getMenu().add(getString(R.string.suspend));
        } else {
            popup.getMenu().add(getString(R.string.activate));
        }

        popup.setOnMenuItemClickListener(item -> {
            String title = item.getTitle() != null ? item.getTitle().toString() : "";
            if (title.equals(getString(R.string.suspend))) {
                viewModel.suspendUser(user.getUid());
            } else if (title.equals(getString(R.string.activate))) {
                viewModel.activateUser(user.getUid());
            }
            return true;
        });

        popup.show();
    }

    /**
     * Observes ViewModel LiveData for filtered users, loading state, and errors.
     */
    private void observeViewModel() {
        viewModel.getFilteredUsers().observe(getViewLifecycleOwner(), users -> {
            boolean empty = users == null || users.isEmpty();
            binding.rvUsers.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (!empty) {
                userAdapter.submitList(users);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading ->
                binding.shimmerLayout.setVisibility(loading ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                showError();
            }
        });
    }

    /**
     * Displays a user-friendly error message via Snackbar.
     */
    private void showError() {
        Snackbar.make(binding.getRoot(),
                getString(R.string.error_generic), Snackbar.LENGTH_LONG).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

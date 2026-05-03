package com.canyon.tutoring.ui.advisor;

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

import com.canyon.tutoring.R;
import com.canyon.tutoring.databinding.FragmentEditProfileBinding;
import com.canyon.tutoring.model.User;
import com.canyon.tutoring.viewmodel.ProfileViewModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AdvisorEditProfileFragment extends Fragment {

    private FragmentEditProfileBinding binding;
    private ProfileViewModel viewModel;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEditProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        setupUi();
        observeViewModel();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            viewModel.loadProfile(user.getUid());
        }
    }

    private void setupUi() {
        binding.btnSaveChanges.setOnClickListener(v -> saveChanges());
        binding.btnCancelChanges.setOnClickListener(v -> safePopBackStack(v));
    }

    private void observeViewModel() {
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            currentUser = user;
            if (binding == null || user == null) return;
            binding.etFirstName.setText(user.getFirstName() != null ? user.getFirstName() : "");
            binding.etLastName.setText(user.getLastName() != null ? user.getLastName() : "");
            binding.etPhone.setText(user.getPhone() != null ? user.getPhone() : "");
            binding.tvEmailValue.setText(user.getEmail() != null ? user.getEmail() : "");
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            if (binding == null) return;
            boolean isLoading = loading != null && loading;
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnSaveChanges.setEnabled(!isLoading);
        });

        viewModel.getSaveResult().observe(getViewLifecycleOwner(), success -> {
            if (binding == null || success == null) return;
            if (success) {
                Snackbar.make(binding.getRoot(), R.string.profile_saved, Snackbar.LENGTH_SHORT).show();
                safePopBackStack(binding.getRoot());
            } else {
                Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && binding != null) {
                Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void saveChanges() {
        if (binding == null || currentUser == null) return;

        String firstName = binding.etFirstName.getText() != null
                ? binding.etFirstName.getText().toString().trim() : "";
        String lastName = binding.etLastName.getText() != null
                ? binding.etLastName.getText().toString().trim() : "";
        String phone = binding.etPhone.getText() != null
                ? binding.etPhone.getText().toString().trim() : "";

        if (firstName.isEmpty() || lastName.isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.error_required_fields, Snackbar.LENGTH_LONG).show();
            return;
        }

        currentUser.setFirstName(firstName);
        currentUser.setLastName(lastName);
        currentUser.setPhone(phone);
        viewModel.saveProfile(currentUser);
    }

    private void safePopBackStack(@NonNull View source) {
        NavController navController = Navigation.findNavController(source);
        if (navController.getPreviousBackStackEntry() != null) {
            navController.popBackStack();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

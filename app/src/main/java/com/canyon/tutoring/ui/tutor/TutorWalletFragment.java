/*
 * TutorWalletFragment.java
 *
 * Purpose: Tutor wallet/earnings screen alias for tutor navigation flow
 * Layer:   Fragment
 * Pattern: MVVM
 *
 * User Stories: US-17
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.ui.tutor;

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
import com.canyon.tutoring.databinding.FragmentTutorWalletBinding;
import com.canyon.tutoring.model.Transaction;
import com.canyon.tutoring.model.TutorPayoutMethod;
import com.canyon.tutoring.repository.SessionRepository;
import com.canyon.tutoring.repository.TutorPayoutMethodRepository;
import com.canyon.tutoring.ui.adapter.PayoutRequestAdapter;
import com.canyon.tutoring.ui.adapter.TransactionAdapter;
import com.canyon.tutoring.util.CurrencyUtils;
import com.canyon.tutoring.viewmodel.TutorEarningsViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Tutor wallet fragment with payout simulation and transaction history.
 */
public class TutorWalletFragment extends Fragment {

	/** ViewBinding reference for this fragment layout. */
	/**
	 * Holds the binding value.
	 */
	private FragmentTutorWalletBinding binding;
	/**
	 * Holds the viewModel value.
	 */
	private TutorEarningsViewModel viewModel;
	/**
	 * Stores the sessionRepository instance.
	 */
	private final SessionRepository sessionRepository = new SessionRepository();
	private final TutorPayoutMethodRepository payoutMethodRepository = new TutorPayoutMethodRepository();
	/**
	 * Stores the adapter instance.
	 */
	private TransactionAdapter adapter;
	private PayoutRequestAdapter payoutAdapter;
	/**
	 * Holds the currentUserId value.
	 */
	private String currentUserId = "";
	/**
	 * Holds the currentBalance value.
	 */
	private double currentBalance = 0.0;
	private TutorPayoutMethod payoutMethod;

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater,
							 @Nullable ViewGroup container,
							 @Nullable Bundle savedInstanceState) {
		binding = FragmentTutorWalletBinding.inflate(inflater, container, false);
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
		viewModel = new ViewModelProvider(this).get(TutorEarningsViewModel.class);

		setupRecyclerView();
		setupClicks();
		observeViewModel();

		FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
		if (user != null) {
			currentUserId = user.getUid();
			viewModel.loadEarnings(currentUserId);
			viewModel.listenToBalance(currentUserId);
			loadPayoutMethod();
		}
	}

	/**
	 * Sets up recycler view.
	 */
	private void setupRecyclerView() {
		adapter = new TransactionAdapter(transaction -> {
			if (transaction == null || transaction.getTransactionId() == null || binding == null) return;
			Bundle args = new Bundle();
			args.putString("transactionId", transaction.getTransactionId());
			Navigation.findNavController(binding.getRoot())
					.navigate(R.id.receiptDetailFragment, args);
		});
		binding.rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
		binding.rvTransactions.setAdapter(adapter);
		payoutAdapter = new PayoutRequestAdapter();
		binding.rvPayouts.setLayoutManager(new LinearLayoutManager(requireContext()));
		binding.rvPayouts.setAdapter(payoutAdapter);
	}

	/**
	 * Sets up clicks.
	 */
	private void setupClicks() {
		binding.btnRequestPayout.setOnClickListener(v -> {
			if (payoutMethod == null || !payoutMethod.isComplete()) {
				Snackbar.make(binding.getRoot(), R.string.payout_method_required, Snackbar.LENGTH_LONG).show();
				showPayoutMethodDialog();
				return;
			}
			if (currentBalance <= 0) {
				Snackbar.make(binding.getRoot(), R.string.no_transactions, Snackbar.LENGTH_SHORT).show();
				return;
			}
			String amount = CurrencyUtils.formatCurrency(currentBalance);
			new MaterialAlertDialogBuilder(requireContext())
					.setTitle(R.string.payout_confirm_title)
					.setMessage(getString(R.string.payout_confirm_message, amount))
					.setNegativeButton(R.string.cancel, null)
					.setPositiveButton(R.string.request_payout, (dialog, which) -> requestPayout())
					.show();
		});
		binding.btnManagePayoutMethod.setOnClickListener(v -> showPayoutMethodDialog());
	}

	private void loadPayoutMethod() {
		payoutMethodRepository.getPayoutMethod(currentUserId,
				method -> {
					payoutMethod = method;
					if (binding == null) return;
					binding.tvPayoutMethod.setText(method != null && method.isComplete()
							? method.getDisplayLabel()
							: getString(R.string.no_payout_method));
				},
				error -> {
					if (binding != null) {
						binding.tvPayoutMethod.setText(R.string.no_payout_method);
					}
				});
	}

	private void showPayoutMethodDialog() {
		if (binding == null || currentUserId.isEmpty()) return;

		android.widget.LinearLayout form = new android.widget.LinearLayout(requireContext());
		form.setOrientation(android.widget.LinearLayout.VERTICAL);
		int padding = getResources().getDimensionPixelSize(R.dimen.spacing_md);
		form.setPadding(padding, 0, padding, 0);

		android.widget.EditText holder = input(getString(R.string.account_holder_name));
		android.widget.EditText institution = input(getString(R.string.institution_name));
		android.widget.EditText routing = input(getString(R.string.routing_last4));
		android.widget.EditText account = input(getString(R.string.account_last4));

		if (payoutMethod != null) {
			holder.setText(payoutMethod.getAccountHolderName());
			institution.setText(payoutMethod.getInstitutionName());
			routing.setText(payoutMethod.getRoutingLast4());
			account.setText(payoutMethod.getAccountLast4());
		}

		form.addView(holder);
		form.addView(institution);
		form.addView(routing);
		form.addView(account);

		new MaterialAlertDialogBuilder(requireContext())
				.setTitle(R.string.add_payout_method)
				.setView(form)
				.setNegativeButton(R.string.cancel, null)
				.setPositiveButton(R.string.save_payout_method, (dialog, which) -> {
					TutorPayoutMethod method = new TutorPayoutMethod();
					method.setTutorId(currentUserId);
					method.setMethodType("bank_account");
					method.setAccountHolderName(valueOf(holder));
					method.setInstitutionName(valueOf(institution));
					method.setRoutingLast4(lastFour(valueOf(routing)));
					method.setAccountLast4(lastFour(valueOf(account)));
					method.setProviderAccountId("SIM-" + currentUserId);
					method.setVerificationStatus("verified");
					savePayoutMethod(method);
				})
				.show();
	}

	private android.widget.EditText input(String hint) {
		android.widget.EditText editText = new android.widget.EditText(requireContext());
		editText.setHint(hint);
		editText.setSingleLine(true);
		return editText;
	}

	private String valueOf(android.widget.EditText editText) {
		return editText.getText() != null ? editText.getText().toString().trim() : "";
	}

	private String lastFour(String value) {
		String digits = value != null ? value.replaceAll("\\D", "") : "";
		if (digits.length() <= 4) return digits;
		return digits.substring(digits.length() - 4);
	}

	private void savePayoutMethod(TutorPayoutMethod method) {
		payoutMethodRepository.savePayoutMethod(method,
				v -> {
					payoutMethod = method;
					if (binding == null) return;
					binding.tvPayoutMethod.setText(method.getDisplayLabel());
					Snackbar.make(binding.getRoot(), R.string.payout_method_saved, Snackbar.LENGTH_LONG).show();
				},
				error -> {
					if (binding != null) {
						Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
					}
				});
	}

	/**
	 * Request payout.
	 */
	private void requestPayout() {
		binding.progressBar.setVisibility(View.VISIBLE);
		binding.btnRequestPayout.setEnabled(false);
		String methodLabel = payoutMethod != null ? payoutMethod.getDisplayLabel() : "Saved payout method";
		sessionRepository.requestPayout(currentUserId, currentBalance, methodLabel)
				.addOnSuccessListener(v -> {
					binding.progressBar.setVisibility(View.GONE);
					binding.btnRequestPayout.setEnabled(true);
					Snackbar.make(binding.getRoot(), R.string.payout_requested_success, Snackbar.LENGTH_LONG).show();
					viewModel.loadEarnings(currentUserId);
				})
				.addOnFailureListener(e -> {
					binding.progressBar.setVisibility(View.GONE);
					binding.btnRequestPayout.setEnabled(true);
					Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
				});
	}

	/**
	 * Performs observe view model.
	 */
	private void observeViewModel() {
		viewModel.getLiveWalletBalance().observe(getViewLifecycleOwner(), balance -> {
			currentBalance = balance != null ? balance : 0.0;
			binding.tvBalanceAmount.setText(CurrencyUtils.formatCurrency(currentBalance));
		});

		viewModel.getPendingEarnings().observe(getViewLifecycleOwner(), pending ->
				binding.tvPendingEarnings.setText(getString(R.string.pending_earnings_format,
						CurrencyUtils.formatCurrency(pending != null ? pending : 0.0))));

		viewModel.getTransactions().observe(getViewLifecycleOwner(), transactions -> {
			List<Transaction> list = transactions != null ? transactions : new ArrayList<>();
			adapter.submitList(list);
			boolean empty = list.isEmpty();
			binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
			binding.rvTransactions.setVisibility(empty ? View.GONE : View.VISIBLE);
			computeSummaries(list);
		});

		viewModel.getPayoutRequests().observe(getViewLifecycleOwner(), payouts -> {
			List<com.canyon.tutoring.model.PayoutRequest> list =
					payouts != null ? payouts : new ArrayList<>();
			payoutAdapter.submitList(list);
			binding.rvPayouts.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
			binding.tvNoPayouts.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
		});

		viewModel.getError().observe(getViewLifecycleOwner(), error -> {
			if (error != null && binding != null) {
				Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
			}
		});
	}

	/**
	 * Performs compute summaries.
	 * @param list the list value
	 */
	private void computeSummaries(List<Transaction> list) {
		Calendar now = Calendar.getInstance();
		int currentMonth = now.get(Calendar.MONTH);
		int currentYear = now.get(Calendar.YEAR);

		Calendar lastMonthCal = Calendar.getInstance();
		lastMonthCal.add(Calendar.MONTH, -1);
		int lastMonth = lastMonthCal.get(Calendar.MONTH);
		int lastMonthYear = lastMonthCal.get(Calendar.YEAR);

		double thisMonthTotal = 0.0;
		double lastMonthTotal = 0.0;
		double allTime = 0.0;

		for (Transaction transaction : list) {
			if (transaction == null || !transaction.isAvailableEarning() || transaction.getCreatedAt() == null) {
				continue;
			}
			double amount = transaction.getAmount();
			Calendar c = Calendar.getInstance();
			c.setTime(transaction.getCreatedAt().toDate());

			allTime += amount;
			if (c.get(Calendar.MONTH) == currentMonth && c.get(Calendar.YEAR) == currentYear) {
				thisMonthTotal += amount;
			}
			if (c.get(Calendar.MONTH) == lastMonth && c.get(Calendar.YEAR) == lastMonthYear) {
				lastMonthTotal += amount;
			}
		}

		binding.tvThisMonthValue.setText(CurrencyUtils.formatCurrency(thisMonthTotal));
		binding.tvLastMonthValue.setText(CurrencyUtils.formatCurrency(lastMonthTotal));
		binding.tvAllTimeValue.setText(CurrencyUtils.formatCurrency(allTime));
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

package com.aurafit.bmicalculator.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.aurafit.bmicalculator.LoginActivity;
import com.aurafit.bmicalculator.R;
import com.aurafit.bmicalculator.databinding.FragmentProfileBinding;
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.db.SessionManager;
import com.aurafit.bmicalculator.util.BodyMetrics;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());
        dbHelper = new DatabaseHelper(requireContext());

        binding.tvProfileName.setText(sessionManager.getUserName());
        binding.tvProfileEmail.setText(sessionManager.getUserEmail());
        showFitness();

        binding.btnEditFitness.setOnClickListener(v -> editFitness());
        binding.btnClearData.setOnClickListener(v -> confirmClearData());
        binding.btnClearWorkouts.setOnClickListener(v -> confirmClearWorkouts());
        binding.btnLogout.setOnClickListener(v -> performLogout());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sessionManager != null) showFitness();
    }

    private void showFitness() {
        String target = sessionManager.getTargetWeight() > 0
                ? String.format(Locale.US, "%.1f kg", sessionManager.getTargetWeight())
                : "not set";
        int checks = dbHelper.getRecordsCount();
        int sessions = dbHelper.getAllWorkouts().size();
        binding.tvFitnessSummary.setText(String.format(Locale.US,
                "Goal %s\nActivity %s\nTarget weight %s\n%d check-ins · %d workouts",
                sessionManager.getGoal(), sessionManager.getActivity(), target, checks, sessions));
    }

    private void editFitness() {
        View form = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_fitness_profile, null);
        Spinner activity = form.findViewById(R.id.spDialogActivity);
        Spinner goal = form.findViewById(R.id.spDialogGoal);
        EditText target = form.findViewById(R.id.etDialogTarget);

        ArrayAdapter<String> activityAdapter = new ArrayAdapter<>(requireContext(), R.layout.spinner_item, BodyMetrics.ACTIVITIES);
        activityAdapter.setDropDownViewResource(R.layout.spinner_item);
        activity.setAdapter(activityAdapter);
        ArrayAdapter<String> goalAdapter = new ArrayAdapter<>(requireContext(), R.layout.spinner_item, BodyMetrics.GOALS);
        goalAdapter.setDropDownViewResource(R.layout.spinner_item);
        goal.setAdapter(goalAdapter);
        activity.setSelection(indexOf(BodyMetrics.ACTIVITIES, sessionManager.getActivity()));
        goal.setSelection(indexOf(BodyMetrics.GOALS, sessionManager.getGoal()));
        if (sessionManager.getTargetWeight() > 0) {
            target.setText(String.format(Locale.US, "%.1f", sessionManager.getTargetWeight()));
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Fitness profile")
                .setView(form)
                .setPositiveButton("Save", (dialog, which) -> {
                    double targetWeight = 0;
                    String raw = target.getText() != null ? target.getText().toString().trim() : "";
                    if (!TextUtils.isEmpty(raw)) {
                        try {
                            targetWeight = Double.parseDouble(raw);
                        } catch (NumberFormatException e) {
                            Toast.makeText(requireContext(), "Target weight must be a number", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    sessionManager.saveFitnessProfile(
                            sessionManager.getGender(),
                            sessionManager.getAge(),
                            sessionManager.getHeight(),
                            activity.getSelectedItem().toString(),
                            goal.getSelectedItem().toString(),
                            targetWeight);
                    showFitness();
                    Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int indexOf(String[] values, String target) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(target)) return i;
        }
        return 0;
    }

    private void confirmClearData() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear check-ins")
                .setMessage("Delete every saved body check? This cannot be undone.")
                .setPositiveButton("Clear", (dialog, which) -> {
                    dbHelper.clearAllRecords();
                    showFitness();
                    Toast.makeText(requireContext(), "Check-ins cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmClearWorkouts() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear workouts")
                .setMessage("Delete every logged workout?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    dbHelper.clearWorkouts();
                    showFitness();
                    Toast.makeText(requireContext(), "Workouts cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Log out of AuraFit?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logoutUser();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

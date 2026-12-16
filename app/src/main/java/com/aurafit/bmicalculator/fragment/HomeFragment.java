package com.aurafit.bmicalculator.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.aurafit.bmicalculator.AddBmiRecordActivity;
import com.aurafit.bmicalculator.MainActivity;
import com.aurafit.bmicalculator.R;
import com.aurafit.bmicalculator.databinding.FragmentHomeBinding;
import com.bumptech.glide.Glide;
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.db.SessionManager;
import com.aurafit.bmicalculator.model.BmiRecord;
import com.aurafit.bmicalculator.util.BodyMetrics;

import java.util.Locale;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getContext() == null) return;
        dbHelper = new DatabaseHelper(requireContext());
        sessionManager = new SessionManager(requireContext());

        binding.tvWelcomeUser.setText(sessionManager.getUserName());
        binding.tvHomeSubtitle.setText(sessionManager.getGoal() + " · " + sessionManager.getActivity() + " activity");

        binding.btnQuickCalc.setOnClickListener(v -> openTab(R.id.nav_calculator));
        binding.btnOpenPlan.setOnClickListener(v -> openTab(R.id.nav_plan));
        binding.btnAddRecordHome.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddBmiRecordActivity.class)));
        loadOnlineBanner();
    }

    private void loadOnlineBanner() {
        try {
            Glide.with(this)
                    .load("https://images.unsplash.com/photo-1517836357463-d25dfeac3438?auto=format&fit=crop&w=1200&q=60")
                    .placeholder(R.drawable.ic_aurafit_logo)
                    .error(R.drawable.ic_aurafit_logo)
                    .centerCrop()
                    .into(binding.ivHomeBanner);
        } catch (Exception ignored) {
            binding.ivHomeBanner.setImageResource(R.drawable.ic_aurafit_logo);
        }
    }

    private void openTab(int id) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).selectBottomNavItem(id);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDashboardStats();
    }

    private void updateDashboardStats() {
        if (dbHelper == null || binding == null) return;
        binding.tvTotalRecords.setText(String.valueOf(dbHelper.getRecordsCount()));
        binding.tvHomeSubtitle.setText(sessionManager.getGoal() + " · " + sessionManager.getActivity() + " activity");

        BmiRecord latest = dbHelper.getLatestRecord();
        if (latest == null) {
            binding.tvLatestBmi.setText("—");
            binding.tvWeightDelta.setText("—");
            binding.tvCalorieTarget.setText("—");
            binding.tvInsight.setText("Run a body check to unlock BMI, calorie, protein, and water targets.");
            return;
        }

        binding.tvLatestBmi.setText(String.format(Locale.US, "%.1f", latest.getBmi()));
        BodyMetrics.Snapshot snap = BodyMetrics.analyze(
                latest.getAge(), latest.getGender(), latest.getHeight(), latest.getWeight(),
                latest.getWaist(), sessionManager.getActivity(), sessionManager.getGoal());
        binding.tvCalorieTarget.setText(String.format(Locale.US, "%d", snap.calories));

        BmiRecord previous = dbHelper.getPreviousRecord();
        if (previous == null) {
            binding.tvWeightDelta.setText(String.format(Locale.US, "%.1f kg", latest.getWeight()));
            binding.tvInsight.setText(String.format(Locale.US,
                    "%s. Daily target %d kcal and %d g protein. %s",
                    snap.category, snap.calories, snap.protein, snap.coaching));
        } else {
            double delta = latest.getWeight() - previous.getWeight();
            binding.tvWeightDelta.setText(String.format(Locale.US, "%+.1f kg", delta));
            String direction = delta < -0.05 ? "down" : delta > 0.05 ? "up" : "steady";
            binding.tvInsight.setText(String.format(Locale.US,
                    "Weight is %s (%+.1f kg) since the previous check-in. %s target is %d kcal. %s",
                    direction, delta, sessionManager.getGoal(), snap.calories, snap.coaching));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

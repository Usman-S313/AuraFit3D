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
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.db.SessionManager;
import com.aurafit.bmicalculator.model.BmiRecord;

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

        String userName = sessionManager.getUserName();
        binding.tvWelcomeUser.setText("Welcome, " + userName + "!");

        binding.btnQuickCalc.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectBottomNavItem(R.id.nav_calculator);
            }
        });

        binding.btnAddRecordHome.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), AddBmiRecordActivity.class));
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDashboardStats();
    }

    private void updateDashboardStats() {
        if (dbHelper == null) return;

        int totalCount = dbHelper.getRecordsCount();
        binding.tvTotalRecords.setText(String.valueOf(totalCount));

        BmiRecord latestRecord = dbHelper.getLatestRecord();
        if (latestRecord != null) {
            binding.tvLatestBmi.setText(String.format(Locale.US, "%.1f (%s)", latestRecord.getBmi(), latestRecord.getCategory()));
        } else {
            binding.tvLatestBmi.setText("N/A");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

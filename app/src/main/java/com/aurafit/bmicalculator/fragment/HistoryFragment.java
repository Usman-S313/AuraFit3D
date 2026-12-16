package com.aurafit.bmicalculator.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.aurafit.bmicalculator.AddBmiRecordActivity;
import com.aurafit.bmicalculator.BmiDetailActivity;
import com.aurafit.bmicalculator.adapter.BmiAdapter;
import com.aurafit.bmicalculator.databinding.FragmentHistoryBinding;
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.model.BmiRecord;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private FragmentHistoryBinding binding;
    private DatabaseHelper dbHelper;
    private BmiAdapter adapter;
    private List<BmiRecord> recordList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());

        binding.rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BmiAdapter(recordList, record -> {
            Intent intent = new Intent(requireContext(), BmiDetailActivity.class);
            intent.putExtra("RECORD_ID", record.getId());
            startActivity(intent);
        });
        binding.rvHistory.setAdapter(adapter);

        binding.fabAddRecord.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), AddBmiRecordActivity.class));
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistoryData();
    }

    private void loadHistoryData() {
        if (dbHelper == null) return;
        recordList = dbHelper.getAllRecords();

        if (recordList.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvHistory.setVisibility(View.GONE);
            Toast.makeText(requireContext(), "History list is currently empty", Toast.LENGTH_SHORT).show();
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvHistory.setVisibility(View.VISIBLE);
            adapter.updateList(recordList);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

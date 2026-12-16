package com.aurafit.bmicalculator.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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
    private List<BmiRecord> allRecords = new ArrayList<>();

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
            intent.putExtra("RECORD_NAME", record.getName() == null ? "Check-in" : record.getName());
            startActivity(intent);
        });
        binding.rvHistory.setAdapter(adapter);

        binding.fabAddRecord.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddBmiRecordActivity.class)));

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistoryData();
    }

    private void loadHistoryData() {
        if (dbHelper == null) return;
        allRecords = dbHelper.getAllRecords();
        String query = binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "";
        applyFilter(query);
    }

    private void applyFilter(String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(java.util.Locale.US);
        recordList = new ArrayList<>();
        for (BmiRecord record : allRecords) {
            String blob = ((record.getName() == null ? "" : record.getName()) + " "
                    + (record.getCategory() == null ? "" : record.getCategory()) + " "
                    + (record.getGoal() == null ? "" : record.getGoal())).toLowerCase(java.util.Locale.US);
            if (needle.isEmpty() || blob.contains(needle)) {
                recordList.add(record);
            }
        }
        boolean empty = recordList.isEmpty();
        binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rvHistory.setVisibility(empty ? View.GONE : View.VISIBLE);
        adapter.updateList(recordList);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

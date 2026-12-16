package com.aurafit.bmicalculator.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.aurafit.bmicalculator.R;
import com.aurafit.bmicalculator.databinding.FragmentBmiCalculatorBinding;
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.model.BmiRecord;
import com.aurafit.bmicalculator.util.BmiCalculator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BmiCalculatorFragment extends Fragment {

    private FragmentBmiCalculatorBinding binding;
    private DatabaseHelper dbHelper;

    private double calculatedBmi = 0.0;
    private String calculatedCategory = "";
    private double currentHeight = 0.0;
    private double currentWeight = 0.0;
    private int currentAge = 25;
    private String currentGender = "Male";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBmiCalculatorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());

        binding.btnCalculate.setOnClickListener(v -> calculateBmi());
        binding.btnSaveRecord.setOnClickListener(v -> saveBmiRecord());
    }

    private void calculateBmi() {
        String ageStr = binding.etAge.getText() != null ? binding.etAge.getText().toString().trim() : "";
        String heightStr = binding.etHeight.getText() != null ? binding.etHeight.getText().toString().trim() : "";
        String weightStr = binding.etWeight.getText() != null ? binding.etWeight.getText().toString().trim() : "";

        if (TextUtils.isEmpty(ageStr)) {
            binding.etAge.setError("Age is required");
            return;
        }

        if (TextUtils.isEmpty(heightStr)) {
            binding.etHeight.setError("Height is required");
            return;
        }

        if (TextUtils.isEmpty(weightStr)) {
            binding.etWeight.setError("Weight is required");
            return;
        }

        try {
            currentAge = Integer.parseInt(ageStr);
            currentHeight = Double.parseDouble(heightStr);
            currentWeight = Double.parseDouble(weightStr);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentHeight <= 0 || currentWeight <= 0 || currentAge <= 0) {
            Toast.makeText(requireContext(), "Height, weight, and age must be greater than zero", Toast.LENGTH_SHORT).show();
            return;
        }

        currentGender = binding.rbFemale.isChecked() ? "Female" : "Male";

        calculatedBmi = BmiCalculator.calculateBmi(currentHeight, currentWeight);
        calculatedCategory = BmiCalculator.getCategory(calculatedBmi);
        String healthyRange = BmiCalculator.getHealthyWeightRange(currentHeight);

        binding.tvBmiScore.setText(String.format(Locale.US, "%.1f", calculatedBmi));
        binding.tvBmiCategory.setText(calculatedCategory);
        binding.tvHealthyWeightRange.setText(healthyRange);

        int colorRes = R.color.bmi_normal;
        if ("Underweight".equalsIgnoreCase(calculatedCategory)) {
            colorRes = R.color.bmi_underweight;
        } else if ("Overweight".equalsIgnoreCase(calculatedCategory)) {
            colorRes = R.color.bmi_overweight;
        } else if ("Obese".equalsIgnoreCase(calculatedCategory)) {
            colorRes = R.color.bmi_obese;
        }

        binding.tvBmiCategory.setTextColor(ContextCompat.getColor(requireContext(), colorRes));
        binding.cardResult.setVisibility(View.VISIBLE);

        Toast.makeText(requireContext(), "BMI calculated: " + calculatedBmi + " (" + calculatedCategory + ")", Toast.LENGTH_SHORT).show();
    }

    private void saveBmiRecord() {
        if (calculatedBmi <= 0) {
            Toast.makeText(requireContext(), "Please calculate BMI first", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        String name = "Calculation on " + currentDate;

        BmiRecord record = new BmiRecord(0, name, currentDate, currentHeight, currentWeight, calculatedBmi, calculatedCategory, currentGender, currentAge);
        long id = dbHelper.insertRecord(record);

        if (id > 0) {
            Toast.makeText(requireContext(), "BMI Record saved to database successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), "Failed to save record", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

package com.aurafit.bmicalculator.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.aurafit.bmicalculator.R;
import com.aurafit.bmicalculator.databinding.FragmentBmiCalculatorBinding;
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.db.SessionManager;
import com.aurafit.bmicalculator.model.BmiRecord;
import com.aurafit.bmicalculator.util.BmiCalculator;
import com.aurafit.bmicalculator.util.BodyMetrics;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BmiCalculatorFragment extends Fragment {

    private FragmentBmiCalculatorBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager session;

    private double calculatedBmi = 0.0;
    private String calculatedCategory = "";
    private double currentHeight = 0.0;
    private double currentWeight = 0.0;
    private double currentWaist = 0.0;
    private int currentAge = 25;
    private String currentGender = "Male";
    private String currentActivity = "Moderate";
    private String currentGoal = "Maintain";
    private BodyMetrics.Snapshot snapshot;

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
        session = new SessionManager(requireContext());

        ArrayAdapter<String> activityAdapter = new ArrayAdapter<>(requireContext(), R.layout.spinner_item, BodyMetrics.ACTIVITIES);
        activityAdapter.setDropDownViewResource(R.layout.spinner_item);
        binding.spActivity.setAdapter(activityAdapter);

        ArrayAdapter<String> goalAdapter = new ArrayAdapter<>(requireContext(), R.layout.spinner_item, BodyMetrics.GOALS);
        goalAdapter.setDropDownViewResource(R.layout.spinner_item);
        binding.spGoal.setAdapter(goalAdapter);

        prefill();

        binding.btnCalculate.setOnClickListener(v -> calculateBmi());
        binding.btnSaveRecord.setOnClickListener(v -> saveBmiRecord());
    }

    private void prefill() {
        if (session.getAge() > 0) binding.etAge.setText(String.valueOf(session.getAge()));
        if (session.getHeight() > 0) {
            binding.etHeight.setText(String.format(Locale.US, "%.0f", session.getHeight()));
        }
        if ("Female".equalsIgnoreCase(session.getGender())) binding.rbFemale.setChecked(true);
        binding.spActivity.setSelection(indexOf(BodyMetrics.ACTIVITIES, session.getActivity()));
        binding.spGoal.setSelection(indexOf(BodyMetrics.GOALS, session.getGoal()));
        BmiRecord latest = dbHelper.getLatestRecord();
        if (latest != null && binding.etWeight.getText() != null && binding.etWeight.getText().toString().equals("70")) {
            binding.etWeight.setText(String.format(Locale.US, "%.1f", latest.getWeight()));
        }
    }

    private int indexOf(String[] values, String target) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(target)) return i;
        }
        return 0;
    }

    private void calculateBmi() {
        String ageStr = textOf(binding.etAge);
        String heightStr = textOf(binding.etHeight);
        String weightStr = textOf(binding.etWeight);
        String waistStr = textOf(binding.etWaist);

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
            currentWaist = TextUtils.isEmpty(waistStr) ? 0 : Double.parseDouble(waistStr);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentHeight < 80 || currentHeight > 250 || currentWeight < 20 || currentWeight > 350 || currentAge < 10 || currentAge > 100) {
            Toast.makeText(requireContext(), "Check age (10–100), height (80–250 cm), and weight (20–350 kg)", Toast.LENGTH_LONG).show();
            return;
        }

        currentGender = binding.rbFemale.isChecked() ? "Female" : "Male";
        currentActivity = binding.spActivity.getSelectedItem().toString();
        currentGoal = binding.spGoal.getSelectedItem().toString();

        calculatedBmi = BmiCalculator.calculateBmi(currentHeight, currentWeight);
        calculatedCategory = BmiCalculator.getCategory(calculatedBmi);
        snapshot = BodyMetrics.analyze(currentAge, currentGender, currentHeight, currentWeight, currentWaist, currentActivity, currentGoal);

        binding.tvBmiScore.setText(String.format(Locale.US, "%.1f", calculatedBmi));
        binding.tvBmiCategory.setText(calculatedCategory);
        binding.tvHealthyWeightRange.setText(String.format(Locale.US,
                "Healthy range %.1f–%.1f kg · ideal %.1f kg",
                snapshot.minHealthy, snapshot.maxHealthy, snapshot.idealWeight));
        binding.tvPlanDetails.setText(snapshot.summary());

        int colorRes = R.color.bmi_normal;
        if ("Underweight".equalsIgnoreCase(calculatedCategory)) colorRes = R.color.bmi_underweight;
        else if ("Overweight".equalsIgnoreCase(calculatedCategory)) colorRes = R.color.bmi_overweight;
        else if ("Obese".equalsIgnoreCase(calculatedCategory)) colorRes = R.color.bmi_obese;
        binding.tvBmiCategory.setTextColor(ContextCompat.getColor(requireContext(), colorRes));
        binding.cardResult.setVisibility(View.VISIBLE);

        session.saveFitnessProfile(currentGender, currentAge, currentHeight, currentActivity, currentGoal, session.getTargetWeight());
    }

    private void saveBmiRecord() {
        if (calculatedBmi <= 0 || snapshot == null) {
            Toast.makeText(requireContext(), "Run a body check first", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        String name = currentGoal + " check · " + currentDate;
        BmiRecord record = new BmiRecord(0, name, currentDate, currentHeight, currentWeight, calculatedBmi, calculatedCategory, currentGender, currentAge);
        BodyMetrics.attach(record, currentActivity, currentGoal, currentWaist);
        long id = dbHelper.insertRecord(record);
        if (id > 0) {
            Toast.makeText(requireContext(), "Check-in saved", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), "Failed to save record", Toast.LENGTH_SHORT).show();
        }
    }

    private String textOf(android.widget.EditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

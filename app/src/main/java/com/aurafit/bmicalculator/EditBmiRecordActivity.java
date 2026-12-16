package com.aurafit.bmicalculator;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aurafit.bmicalculator.databinding.ActivityEditBmiBinding;
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.model.BmiRecord;
import com.aurafit.bmicalculator.util.BmiCalculator;
import com.aurafit.bmicalculator.util.BodyMetrics;

import java.util.Locale;

public class EditBmiRecordActivity extends AppCompatActivity {

    private ActivityEditBmiBinding binding;
    private DatabaseHelper dbHelper;
    private long recordId = -1;
    private BmiRecord currentRecord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditBmiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        recordId = getIntent().getLongExtra("RECORD_ID", -1);
        if (recordId == -1) {
            Toast.makeText(this, "Error loading record", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadExistingRecord();

        binding.btnUpdate.setOnClickListener(v -> updateRecord());
    }

    private void loadExistingRecord() {
        currentRecord = dbHelper.getRecordById(recordId);
        if (currentRecord == null) {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.etRecordName.setText(currentRecord.getName());
        binding.etHeight.setText(String.format(Locale.US, "%.1f", currentRecord.getHeight()));
        binding.etWeight.setText(String.format(Locale.US, "%.1f", currentRecord.getWeight()));
        binding.etAge.setText(String.valueOf(currentRecord.getAge()));
        if (currentRecord.getWaist() > 0) {
            binding.etWaist.setText(String.format(Locale.US, "%.1f", currentRecord.getWaist()));
        }

        if ("Female".equalsIgnoreCase(currentRecord.getGender())) {
            binding.rbFemale.setChecked(true);
        } else {
            binding.rbMale.setChecked(true);
        }
    }

    private void updateRecord() {
        String name = binding.etRecordName.getText() != null ? binding.etRecordName.getText().toString().trim() : "";
        String heightStr = binding.etHeight.getText() != null ? binding.etHeight.getText().toString().trim() : "";
        String weightStr = binding.etWeight.getText() != null ? binding.etWeight.getText().toString().trim() : "";
        String ageStr = binding.etAge.getText() != null ? binding.etAge.getText().toString().trim() : "";
        String waistStr = binding.etWaist.getText() != null ? binding.etWaist.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            name = "Check-in";
        }

        if (TextUtils.isEmpty(heightStr)) {
            binding.etHeight.setError("Height is required");
            binding.etHeight.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(weightStr)) {
            binding.etWeight.setError("Weight is required");
            binding.etWeight.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(ageStr)) {
            binding.etAge.setError("Age is required");
            binding.etAge.requestFocus();
            return;
        }

        double height;
        double weight;
        double waist = 0;
        int age;

        try {
            height = Double.parseDouble(heightStr);
            weight = Double.parseDouble(weightStr);
            age = Integer.parseInt(ageStr);
            if (!TextUtils.isEmpty(waistStr)) waist = Double.parseDouble(waistStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid numeric values entered", Toast.LENGTH_SHORT).show();
            return;
        }

        if (height <= 0 || weight <= 0 || age <= 0) {
            Toast.makeText(this, "Height, weight, and age must be greater than zero", Toast.LENGTH_SHORT).show();
            return;
        }

        String gender = binding.rbFemale.isChecked() ? "Female" : "Male";
        double bmi = BmiCalculator.calculateBmi(height, weight);
        String category = BmiCalculator.getCategory(bmi);

        currentRecord.setName(name);
        currentRecord.setHeight(height);
        currentRecord.setWeight(weight);
        currentRecord.setAge(age);
        currentRecord.setGender(gender);
        currentRecord.setBmi(bmi);
        currentRecord.setCategory(category);
        BodyMetrics.attach(currentRecord, currentRecord.getActivity(), currentRecord.getGoal(), waist);

        int rowsAffected = dbHelper.updateRecord(currentRecord);

        if (rowsAffected > 0) {
            Toast.makeText(this, "Record updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error: Could not update record", Toast.LENGTH_SHORT).show();
        }
    }
}

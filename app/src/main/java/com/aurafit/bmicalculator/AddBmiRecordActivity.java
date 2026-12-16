package com.aurafit.bmicalculator;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aurafit.bmicalculator.databinding.ActivityAddBmiBinding;
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.model.BmiRecord;
import com.aurafit.bmicalculator.db.SessionManager;
import com.aurafit.bmicalculator.util.BmiCalculator;
import com.aurafit.bmicalculator.util.BodyMetrics;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddBmiRecordActivity extends AppCompatActivity {

    private ActivityAddBmiBinding binding;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddBmiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        binding.btnSave.setOnClickListener(v -> saveRecord());
    }

    private void saveRecord() {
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
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        BmiRecord record = new BmiRecord(0, name, date, height, weight, bmi, category, gender, age);
        SessionManager session = new SessionManager(this);
        BodyMetrics.attach(record, session.getActivity(), session.getGoal(), waist);
        session.saveFitnessProfile(gender, age, height, session.getActivity(), session.getGoal(), session.getTargetWeight());
        long id = dbHelper.insertRecord(record);

        if (id > 0) {
            Toast.makeText(this, "Record saved successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error: Could not save record", Toast.LENGTH_SHORT).show();
        }
    }
}

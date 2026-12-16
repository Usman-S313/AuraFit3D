package com.aurafit.bmicalculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.aurafit.bmicalculator.databinding.ActivityBmiDetailBinding;
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.model.BmiRecord;
import com.aurafit.bmicalculator.util.BodyMetrics;

import java.util.Locale;

public class BmiDetailActivity extends AppCompatActivity {

    private ActivityBmiDetailBinding binding;
    private DatabaseHelper dbHelper;
    private long recordId = -1;
    private BmiRecord currentRecord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBmiDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        recordId = getIntent().getLongExtra("RECORD_ID", -1);
        String passedName = getIntent().getStringExtra("RECORD_NAME");
        if (passedName != null && !passedName.isEmpty()) {
            binding.tvDetailTitle.setText(passedName);
        }
        if (recordId == -1) {
            Toast.makeText(this, "Error loading record details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(BmiDetailActivity.this, EditBmiRecordActivity.class);
            intent.putExtra("RECORD_ID", recordId);
            intent.putExtra("RECORD_NAME", currentRecord != null && currentRecord.getName() != null
                    ? currentRecord.getName() : binding.tvDetailTitle.getText().toString());
            startActivity(intent);
        });

        binding.btnDelete.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecordDetails();
    }

    private void loadRecordDetails() {
        currentRecord = dbHelper.getRecordById(recordId);
        if (currentRecord == null) {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.tvDetailTitle.setText(currentRecord.getName());
        binding.tvDetailDate.setText("Recorded on: " + currentRecord.getDate());
        binding.tvDetailScore.setText(String.format(Locale.US, "%.1f", currentRecord.getBmi()));
        binding.tvDetailCategory.setText(currentRecord.getCategory());
        binding.tvDetailHeight.setText(String.format(Locale.US, "Height: %.1f cm", currentRecord.getHeight()));
        binding.tvDetailWeight.setText(String.format(Locale.US, "Weight: %.1f kg", currentRecord.getWeight()));
        binding.tvDetailAgeGender.setText(String.format(Locale.US, "Age: %d | Gender: %s | %s · %s",
                currentRecord.getAge(), currentRecord.getGender(), currentRecord.getGoal(), currentRecord.getActivity()));
        BodyMetrics.Snapshot snap = BodyMetrics.analyze(
                currentRecord.getAge(), currentRecord.getGender(), currentRecord.getHeight(),
                currentRecord.getWeight(), currentRecord.getWaist(),
                currentRecord.getActivity(), currentRecord.getGoal());
        binding.tvDetailPlan.setText(snap.summary());

        int colorRes = R.color.bmi_normal;
        if ("Underweight".equalsIgnoreCase(currentRecord.getCategory())) {
            colorRes = R.color.bmi_underweight;
        } else if ("Overweight".equalsIgnoreCase(currentRecord.getCategory())) {
            colorRes = R.color.bmi_overweight;
        } else if ("Obese".equalsIgnoreCase(currentRecord.getCategory())) {
            colorRes = R.color.bmi_obese;
        }

        binding.tvDetailCategory.setTextColor(ContextCompat.getColor(this, colorRes));
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteRecord(recordId);
                    if (deleted) {
                        Toast.makeText(BmiDetailActivity.this, "Record deleted successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(BmiDetailActivity.this, "Failed to delete record", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.aurafit.bmicalculator.R;
import com.aurafit.bmicalculator.adapter.WorkoutAdapter;
import com.aurafit.bmicalculator.databinding.FragmentPlanBinding;
import com.aurafit.bmicalculator.db.DatabaseHelper;
import com.aurafit.bmicalculator.db.SessionManager;
import com.aurafit.bmicalculator.model.BmiRecord;
import com.aurafit.bmicalculator.model.WorkoutLog;
import com.aurafit.bmicalculator.util.BodyMetrics;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PlanFragment extends Fragment {

    private FragmentPlanBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private WorkoutAdapter adapter;
    private int waterGoalGlasses = 8;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPlanBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = new DatabaseHelper(requireContext());
        session = new SessionManager(requireContext());

        ArrayAdapter<String> intensityAdapter = new ArrayAdapter<>(requireContext(),
                R.layout.spinner_item, BodyMetrics.INTENSITIES);
        intensityAdapter.setDropDownViewResource(R.layout.spinner_item);
        binding.spIntensity.setAdapter(intensityAdapter);
        binding.spIntensity.setSelection(1);

        adapter = new WorkoutAdapter(new ArrayList<>(), log ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Remove workout")
                        .setMessage("Delete \"" + log.getTitle() + "\"?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            dbHelper.deleteWorkout(log.getId());
                            loadWorkouts();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
        binding.rvWorkouts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvWorkouts.setAdapter(adapter);

        binding.btnWaterPlus.setOnClickListener(v -> changeWater(1));
        binding.btnWaterMinus.setOnClickListener(v -> changeWater(-1));
        binding.btnLogWorkout.setOnClickListener(v -> saveWorkout());
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshPlan();
        loadWorkouts();
    }

    private void refreshPlan() {
        BmiRecord latest = dbHelper.getLatestRecord();
        String goal = session.getGoal();
        Calendar calendar = Calendar.getInstance();
        binding.tvSuggestedWorkout.setText(BodyMetrics.workoutOfDay(goal, calendar.get(Calendar.DAY_OF_WEEK)));

        if (latest == null) {
            binding.tvTargets.setText("Save a body check first. AuraFit will turn height, weight, age, and your goal into calories, protein, and water.");
            waterGoalGlasses = 8;
        } else {
            BodyMetrics.Snapshot snap = BodyMetrics.analyze(
                    latest.getAge(), latest.getGender(), latest.getHeight(), latest.getWeight(),
                    latest.getWaist(), session.getActivity(), goal);
            waterGoalGlasses = Math.max(1, (int) Math.round(snap.waterMl / 250.0));
            String targetLine = "";
            if (session.getTargetWeight() > 0) {
                double gap = latest.getWeight() - session.getTargetWeight();
                int dailyDelta = snap.calories - (int) Math.round(snap.tdee);
                int weeks = BodyMetrics.weeksToTarget(latest.getWeight(), session.getTargetWeight(), dailyDelta);
                String eta = weeks > 0
                        ? String.format(Locale.US, " · about %d weeks", weeks)
                        : " · on target";
                targetLine = String.format(Locale.US, "\nTarget %.1f kg (%+.1f kg%s)",
                        session.getTargetWeight(), -gap, eta);
            }
            binding.tvTargets.setText(String.format(Locale.US,
                    "%s plan · %s\n%d kcal\nProtein %d g · Carbs %d g · Fat %d g\nWater %.1f L · BMR %d · TDEE %d · fat ~%.0f%%%s",
                    goal, snap.category, snap.calories, snap.protein, snap.carbs, snap.fat,
                    snap.waterMl / 1000.0, Math.round(snap.bmr), Math.round(snap.tdee), snap.bodyFat, targetLine));
            binding.tvPlanSubtitle.setText(snap.coaching);
        }
        showWater();
    }

    private void showWater() {
        int glasses = dbHelper.getGlasses(today());
        binding.tvWaterCount.setText(String.format(Locale.US, "%d / %d glasses", glasses, waterGoalGlasses));
    }

    private void changeWater(int delta) {
        int next = dbHelper.getGlasses(today()) + delta;
        dbHelper.setGlasses(today(), next);
        showWater();
    }

    private void saveWorkout() {
        String title = binding.etWorkoutTitle.getText() != null
                ? binding.etWorkoutTitle.getText().toString().trim() : "";
        String minutesStr = binding.etMinutes.getText() != null
                ? binding.etMinutes.getText().toString().trim() : "";
        if (TextUtils.isEmpty(title)) {
            binding.etWorkoutTitle.setError("Name the session");
            return;
        }
        int minutes;
        try {
            minutes = Integer.parseInt(minutesStr);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Enter minutes as a number", Toast.LENGTH_SHORT).show();
            return;
        }
        if (minutes <= 0 || minutes > 300) {
            Toast.makeText(requireContext(), "Use a duration between 1 and 300 minutes", Toast.LENGTH_SHORT).show();
            return;
        }
        String intensity = binding.spIntensity.getSelectedItem().toString();
        BmiRecord latest = dbHelper.getLatestRecord();
        double weight = latest != null ? latest.getWeight() : 70;
        int calories = BodyMetrics.workoutCalories(intensity, minutes, weight);
        String notes = binding.etWorkoutNotes.getText() != null
                ? binding.etWorkoutNotes.getText().toString().trim() : "";
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        WorkoutLog log = new WorkoutLog(0, title, date, minutes, intensity, calories, notes);
        long id = dbHelper.insertWorkout(log);
        if (id > 0) {
            binding.etWorkoutTitle.setText("");
            binding.etWorkoutNotes.setText("");
            Toast.makeText(requireContext(), "Workout saved · about " + calories + " kcal", Toast.LENGTH_SHORT).show();
            loadWorkouts();
        }
    }

    private void loadWorkouts() {
        List<WorkoutLog> logs = dbHelper.getAllWorkouts();
        adapter.update(logs);
        binding.tvNoWorkouts.setVisibility(logs.isEmpty() ? View.VISIBLE : View.GONE);

        long weekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        int minutes = 0;
        int calories = 0;
        int count = 0;
        for (WorkoutLog log : logs) {
            try {
                Date date = format.parse(log.getDate());
                if (date != null && date.getTime() >= weekAgo) {
                    count++;
                    minutes += log.getMinutes();
                    calories += log.getCalories();
                }
            } catch (ParseException ignored) {
            }
        }
        binding.tvWeekSummary.setText(String.format(Locale.US,
                "This week: %d sessions · %d min · ~%d kcal", count, minutes, calories));
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

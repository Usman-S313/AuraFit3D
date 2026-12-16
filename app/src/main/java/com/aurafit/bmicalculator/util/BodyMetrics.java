package com.aurafit.bmicalculator.util;

import com.aurafit.bmicalculator.model.BmiRecord;

import java.util.Locale;

/**
 * Body composition, energy, and daily targets used across AuraFit.
 * Formulas: BMI, Mifflin–St Jeor BMR, activity TDEE, Deurenberg body fat, Devine ideal weight.
 */
public class BodyMetrics {

    public static final String[] ACTIVITIES = {
            "Sedentary", "Light", "Moderate", "Active", "Athlete"
    };
    public static final String[] GOALS = {"Lose", "Maintain", "Gain"};
    public static final String[] INTENSITIES = {"Light", "Moderate", "Hard"};

    public static class Snapshot {
        public double bmi;
        public double bmr;
        public double tdee;
        public double bodyFat;
        public double idealWeight;
        public double minHealthy;
        public double maxHealthy;
        public int calories;
        public int protein;
        public int carbs;
        public int fat;
        public int waterMl;
        public String category;
        public String coaching;

        public String summary() {
            return String.format(Locale.US,
                    "BMR %d kcal  ·  TDEE %d kcal\nDaily target %d kcal\nProtein %d g  ·  Carbs %d g  ·  Fat %d g\nWater %.1f L\nBody fat ~%.0f%%  ·  Ideal %.1f kg\n\n%s",
                    Math.round(bmr), Math.round(tdee), calories, protein, carbs, fat, waterMl / 1000.0,
                    bodyFat, idealWeight, coaching);
        }
    }

    public static Snapshot analyze(int age, String gender, double heightCm, double weightKg,
                                   double waistCm, String activity, String goal) {
        Snapshot s = new Snapshot();
        s.bmi = BmiCalculator.calculateBmi(heightCm, weightKg);
        s.category = BmiCalculator.getCategory(s.bmi);

        boolean female = gender != null && gender.toLowerCase(Locale.US).contains("female");
        double bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * Math.max(age, 1));
        bmr += female ? -161.0 : 5.0;
        s.bmr = Math.max(bmr, 800);

        s.tdee = s.bmr * activityFactor(activity);

        int delta = 0;
        if ("Lose".equalsIgnoreCase(goal)) delta = -450;
        else if ("Gain".equalsIgnoreCase(goal)) delta = 300;
        int floor = female ? 1400 : 1600;
        s.calories = (int) Math.max(floor, Math.round(s.tdee + delta));

        double proteinPerKg = "Maintain".equalsIgnoreCase(goal) ? 1.6 : 1.8;
        s.protein = (int) Math.round(weightKg * proteinPerKg);
        double fatShare = "Lose".equalsIgnoreCase(goal) ? 0.30 : "Gain".equalsIgnoreCase(goal) ? 0.25 : 0.28;
        s.fat = Math.max(35, (int) Math.round((s.calories * fatShare) / 9.0));
        int remaining = s.calories - (s.protein * 4) - (s.fat * 9);
        s.carbs = Math.max(0, remaining / 4);

        int water = (int) Math.round(weightKg * 35.0);
        s.waterMl = Math.max(2000, Math.min(4000, water));

        double sex = female ? 0.0 : 1.0;
        s.bodyFat = Math.max(3.0, (1.20 * s.bmi) + (0.23 * age) - (10.8 * sex) - 5.4);

        s.idealWeight = devineIdeal(heightCm, female);
        double meters = heightCm / 100.0;
        s.minHealthy = 18.5 * meters * meters;
        s.maxHealthy = 24.9 * meters * meters;
        s.coaching = coach(s.category, goal, waistCm, heightCm);
        return s;
    }

    public static void attach(BmiRecord record, String activity, String goal, double waistCm) {
        if (activity == null || activity.isEmpty()) activity = "Moderate";
        if (goal == null || goal.isEmpty()) goal = "Maintain";
        Snapshot s = analyze(record.getAge(), record.getGender(), record.getHeight(),
                record.getWeight(), waistCm, activity, goal);
        record.setActivity(activity);
        record.setGoal(goal);
        record.setWaist(waistCm);
        record.setBmr(round1(s.bmr));
        record.setTdee(round1(s.tdee));
        record.setCalorieTarget(s.calories);
        record.setBodyFat(round1(s.bodyFat));
        record.setWaterMl(s.waterMl);
        record.setProteinG(s.protein);
        record.setIdealWeight(round1(s.idealWeight));
    }

    public static int weeksToTarget(double currentKg, double targetKg, int dailyCalorieDelta) {
        if (targetKg <= 0) return 0;
        double gap = Math.abs(currentKg - targetKg);
        if (gap < 0.2) return 0;
        int daily = Math.abs(dailyCalorieDelta);
        if (daily < 100) daily = 250;
        double weeks = (gap * 7700.0) / (daily * 7.0);
        return (int) Math.max(1, Math.ceil(weeks));
    }

    public static int workoutCalories(String intensity, int minutes, double weightKg) {
        if (minutes <= 0) return 0;
        double kg = weightKg > 0 ? weightKg : 70;
        double met = 6.0;
        if ("Light".equalsIgnoreCase(intensity)) met = 3.5;
        else if ("Hard".equalsIgnoreCase(intensity)) met = 8.5;
        return (int) Math.round(met * kg * (minutes / 60.0));
    }

    public static String workoutOfDay(String goal, int dayOfWeek) {
        boolean lose = "Lose".equalsIgnoreCase(goal);
        boolean gain = "Gain".equalsIgnoreCase(goal);
        switch (dayOfWeek) {
            case 1:
                return gain
                        ? "Upper strength — push-ups, rows, shoulder press, 40 min"
                        : "Brisk walk or cycle, 35 min, easy pace";
            case 2:
                return lose
                        ? "Intervals — 8 rounds of 1 min fast / 1 min easy"
                        : "Full-body circuit, 3 rounds, controlled tempo";
            case 3:
                return "Mobility and core — 20 min, then a 15 min walk";
            case 4:
                return gain
                        ? "Lower strength — squats, hinges, lunges, 40 min"
                        : "Steady cardio, 30–40 min, conversational pace";
            case 5:
                return lose
                        ? "Strength + finisher — 25 min weights, 10 min cardio"
                        : "Pull and push strength, leave 2 reps in reserve";
            case 6:
                return "Longer easy session — walk, swim, or sport for 45 min";
            default:
                return "Rest or a slow 20 min walk. Sleep is part of the plan.";
        }
    }

    private static double activityFactor(String activity) {
        if (activity == null) return 1.55;
        switch (activity) {
            case "Sedentary":
                return 1.2;
            case "Light":
                return 1.375;
            case "Active":
                return 1.725;
            case "Athlete":
                return 1.9;
            default:
                return 1.55;
        }
    }

    private static double devineIdeal(double heightCm, boolean female) {
        double inches = heightCm / 2.54;
        double over = Math.max(0, inches - 60);
        double base = female ? 45.5 : 50.0;
        return base + (2.3 * over);
    }

    private static String coach(String category, String goal, double waistCm, double heightCm) {
        StringBuilder note = new StringBuilder();
        if ("Underweight".equalsIgnoreCase(category) && "Lose".equalsIgnoreCase(goal)) {
            note.append("You are already under the healthy range. Switch the goal to Gain or Maintain.");
        } else if ("Underweight".equalsIgnoreCase(category)) {
            note.append("Add a calorie surplus and strength work so the gain is mostly muscle.");
        } else if ("Obese".equalsIgnoreCase(category) || "Overweight".equalsIgnoreCase(category)) {
            note.append("A steady deficit and daily walking beat aggressive cuts. Keep protein high.");
        } else if ("Gain".equalsIgnoreCase(goal)) {
            note.append("You are in a healthy range. Surplus calories should come with lifting.");
        } else if ("Lose".equalsIgnoreCase(goal)) {
            note.append("Stay in a modest deficit, keep protein high, and walk most days.");
        } else {
            note.append("You are in a healthy range. Hold calories near maintenance and train most days.");
        }
        if (waistCm > 0 && heightCm > 0) {
            double ratio = waistCm / heightCm;
            if (ratio >= 0.5) {
                note.append(" Waist-to-height is elevated — favor walking and a smaller evening meal.");
            }
        }
        return note.toString();
    }

    private static double round1(double value) {
        return Double.parseDouble(String.format(Locale.US, "%.1f", value));
    }
}

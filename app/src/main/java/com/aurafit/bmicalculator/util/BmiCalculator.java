package com.aurafit.bmicalculator.util;

import java.util.Locale;

public class BmiCalculator {

    public static double calculateBmi(double heightCm, double weightKg) {
        if (heightCm <= 0 || weightKg <= 0) return 0.0;
        double heightM = heightCm / 100.0;
        double bmi = weightKg / (heightM * heightM);
        return Double.parseDouble(String.format(Locale.US, "%.1f", bmi));
    }

    public static String getCategory(double bmi) {
        if (bmi < 18.5) {
            return "Underweight";
        } else if (bmi >= 18.5 && bmi < 25.0) {
            return "Normal Weight";
        } else if (bmi >= 25.0 && bmi < 30.0) {
            return "Overweight";
        } else {
            return "Obese";
        }
    }

    public static String getHealthyWeightRange(double heightCm) {
        if (heightCm <= 0) return "N/A";
        double heightM = heightCm / 100.0;
        double minWeight = 18.5 * heightM * heightM;
        double maxWeight = 24.9 * heightM * heightM;
        return String.format(Locale.US, "Healthy weight range: %.1f kg - %.1f kg", minWeight, maxWeight);
    }
}

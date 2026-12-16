package com.aurafit.bmicalculator.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BodyMetricsTest {

    @Test
    public void bmiUsesMetricHeightAndWeight() {
        assertEquals(22.9, BmiCalculator.calculateBmi(175, 70), 0.05);
        assertEquals("Normal Weight", BmiCalculator.getCategory(22.9));
    }

    @Test
    public void losePlanSetsDeficitAndMacros() {
        BodyMetrics.Snapshot snap = BodyMetrics.analyze(28, "Male", 175, 82, 90, "Moderate", "Lose");
        assertTrue(snap.calories < snap.tdee);
        assertTrue(snap.calories >= 1600);
        assertTrue(snap.protein > 100);
        assertTrue(snap.carbs > 0);
        assertTrue(snap.fat >= 35);
        assertTrue(snap.waterMl >= 2000);
        assertTrue(snap.bodyFat > 3);
    }

    @Test
    public void weeksEstimateUsesCalorieGap() {
        assertEquals(0, BodyMetrics.weeksToTarget(70, 70, -450));
        assertTrue(BodyMetrics.weeksToTarget(82, 75, -450) >= 1);
    }

    @Test
    public void workoutCaloriesScaleWithIntensity() {
        int light = BodyMetrics.workoutCalories("Light", 30, 80);
        int hard = BodyMetrics.workoutCalories("Hard", 30, 80);
        assertTrue(hard > light);
        assertEquals(0, BodyMetrics.workoutCalories("Hard", 0, 80));
    }
}

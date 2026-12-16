package com.aurafit.bmicalculator.model;

public class WorkoutLog {
    private long id;
    private String title;
    private String date;
    private int minutes;
    private String intensity;
    private int calories;
    private String notes;

    public WorkoutLog() {
    }

    public WorkoutLog(long id, String title, String date, int minutes, String intensity, int calories, String notes) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.minutes = minutes;
        this.intensity = intensity;
        this.calories = calories;
        this.notes = notes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public String getIntensity() {
        return intensity;
    }

    public void setIntensity(String intensity) {
        this.intensity = intensity;
    }

    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

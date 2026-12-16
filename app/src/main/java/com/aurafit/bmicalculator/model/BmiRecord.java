package com.aurafit.bmicalculator.model;

import java.io.Serializable;

public class BmiRecord implements Serializable {
    private long id;
    private String name;
    private String date;
    private double height;
    private double weight;
    private double bmi;
    private String category;
    private String gender;
    private int age;
    private String activity = "Moderate";
    private String goal = "Maintain";
    private double waist;
    private double bmr;
    private double tdee;
    private int calorieTarget;
    private double bodyFat;
    private int waterMl;
    private int proteinG;
    private double idealWeight;

    public BmiRecord() {
    }

    public BmiRecord(long id, String name, String date, double height, double weight, double bmi, String category, String gender, int age) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.height = height;
        this.weight = weight;
        this.bmi = bmi;
        this.category = category;
        this.gender = gender;
        this.age = age;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getBmi() {
        return bmi;
    }

    public void setBmi(double bmi) {
        this.bmi = bmi;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getActivity() {
        return activity;
    }

    public void setActivity(String activity) {
        this.activity = activity;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public double getWaist() {
        return waist;
    }

    public void setWaist(double waist) {
        this.waist = waist;
    }

    public double getBmr() {
        return bmr;
    }

    public void setBmr(double bmr) {
        this.bmr = bmr;
    }

    public double getTdee() {
        return tdee;
    }

    public void setTdee(double tdee) {
        this.tdee = tdee;
    }

    public int getCalorieTarget() {
        return calorieTarget;
    }

    public void setCalorieTarget(int calorieTarget) {
        this.calorieTarget = calorieTarget;
    }

    public double getBodyFat() {
        return bodyFat;
    }

    public void setBodyFat(double bodyFat) {
        this.bodyFat = bodyFat;
    }

    public int getWaterMl() {
        return waterMl;
    }

    public void setWaterMl(int waterMl) {
        this.waterMl = waterMl;
    }

    public int getProteinG() {
        return proteinG;
    }

    public void setProteinG(int proteinG) {
        this.proteinG = proteinG;
    }

    public double getIdealWeight() {
        return idealWeight;
    }

    public void setIdealWeight(double idealWeight) {
        this.idealWeight = idealWeight;
    }
}

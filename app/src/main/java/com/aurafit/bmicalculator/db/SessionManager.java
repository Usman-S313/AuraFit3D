package com.aurafit.bmicalculator.db;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "AuraFitSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_ACCOUNT_NAME = "accountName";
    private static final String KEY_ACCOUNT_EMAIL = "accountEmail";
    private static final String KEY_ACCOUNT_PASSWORD = "accountPassword";
    private static final String KEY_ACTIVITY = "activity";
    private static final String KEY_GOAL = "goal";
    private static final String KEY_TARGET = "targetWeight";
    private static final String KEY_HEIGHT = "height";
    private static final String KEY_AGE = "age";
    private static final String KEY_GENDER = "gender";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(String name, String email) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    public boolean hasAccount() {
        String email = pref.getString(KEY_ACCOUNT_EMAIL, "");
        String password = pref.getString(KEY_ACCOUNT_PASSWORD, "");
        return email != null && !email.isEmpty() && password != null && !password.isEmpty();
    }

    public void registerAccount(String name, String email, String password) {
        editor.putString(KEY_ACCOUNT_NAME, name);
        editor.putString(KEY_ACCOUNT_EMAIL, email);
        editor.putString(KEY_ACCOUNT_PASSWORD, password);
        editor.apply();
        createLoginSession(name, email);
    }

    /**
     * @return null when the email and password match, otherwise a short error message
     */
    public String login(String email, String password) {
        if (!hasAccount()) {
            return "Create an account first";
        }
        String savedEmail = pref.getString(KEY_ACCOUNT_EMAIL, "");
        String savedPassword = pref.getString(KEY_ACCOUNT_PASSWORD, "");
        if (savedEmail == null || !savedEmail.equalsIgnoreCase(email)) {
            return "No account for that email";
        }
        if (savedPassword == null || !savedPassword.equals(password)) {
            return "Incorrect password";
        }
        String name = pref.getString(KEY_ACCOUNT_NAME, email.split("@")[0]);
        createLoginSession(name, savedEmail);
        return null;
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getUserName() {
        return pref.getString(KEY_USER_NAME, "User");
    }

    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, "user@aurafit.com");
    }

    public void saveFitnessProfile(String gender, int age, double height, String activity, String goal, double targetWeight) {
        editor.putString(KEY_GENDER, gender);
        editor.putInt(KEY_AGE, age);
        editor.putFloat(KEY_HEIGHT, (float) height);
        editor.putString(KEY_ACTIVITY, activity);
        editor.putString(KEY_GOAL, goal);
        editor.putFloat(KEY_TARGET, (float) targetWeight);
        editor.apply();
    }

    public String getActivity() {
        return pref.getString(KEY_ACTIVITY, "Moderate");
    }

    public String getGoal() {
        return pref.getString(KEY_GOAL, "Maintain");
    }

    public double getTargetWeight() {
        return pref.getFloat(KEY_TARGET, 0f);
    }

    public double getHeight() {
        return pref.getFloat(KEY_HEIGHT, 0f);
    }

    public int getAge() {
        return pref.getInt(KEY_AGE, 0);
    }

    public String getGender() {
        return pref.getString(KEY_GENDER, "Male");
    }

    public void logoutUser() {
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
    }
}

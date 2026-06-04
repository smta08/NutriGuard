package com.taha.nutriguard.repository;

import android.content.Context;
import android.content.SharedPreferences;

public class LocalPreferences {

    private static final String PREF_NAME       = "nutriguard_prefs";
    private static final String KEY_WATER_COUNT  = "water_count";
    private static final String KEY_WATER_DATE   = "water_date";
    private static final String KEY_BUDGET        = "weekly_budget";

    private final SharedPreferences prefs;

    public LocalPreferences(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Water count resets daily
    public int getWaterCount() {
        String savedDate = prefs.getString(KEY_WATER_DATE, "");
        String today     = java.time.LocalDate.now().toString();
        if (!savedDate.equals(today)) {
            resetWaterCount();
            return 0;
        }
        return prefs.getInt(KEY_WATER_COUNT, 0);
    }

    public void incrementWater() {
        String today = java.time.LocalDate.now().toString();
        prefs.edit()
                .putInt(KEY_WATER_COUNT, getWaterCount() + 1)
                .putString(KEY_WATER_DATE, today)
                .apply();
    }

    public void resetWaterCount() {
        prefs.edit()
                .putInt(KEY_WATER_COUNT, 0)
                .putString(KEY_WATER_DATE, java.time.LocalDate.now().toString())
                .apply();
    }

    public void saveBudget(double budget) {
        prefs.edit().putFloat(KEY_BUDGET, (float) budget).apply();
    }

    public double getBudget() {
        return prefs.getFloat(KEY_BUDGET, 60.0f);
    }

    private static final String KEY_LAST_SLEEP   = "last_sleep_hours";
    private static final String KEY_SLEEP_WEEK   = "sleep_week_total";
    private static final String KEY_SLEEP_COUNT  = "sleep_week_count";

    public void saveLastSleepHours(double hours) {
        float weekTotal = prefs.getFloat(KEY_SLEEP_WEEK, 0f);
        int   weekCount = prefs.getInt(KEY_SLEEP_COUNT, 0);
        prefs.edit()
                .putFloat(KEY_LAST_SLEEP,  (float) hours)
                .putFloat(KEY_SLEEP_WEEK,  weekTotal + (float) hours)
                .putInt(KEY_SLEEP_COUNT,   weekCount + 1)
                .apply();
    }

    public double getLastSleepHours() {
        return prefs.getFloat(KEY_LAST_SLEEP, 0f);
    }

    public double getWeeklySleepAverage() {
        float total = prefs.getFloat(KEY_SLEEP_WEEK, 0f);
        int   count = prefs.getInt(KEY_SLEEP_COUNT, 0);
        return count > 0 ? total / count : 0;
    }

    private static final String KEY_LAST_MOOD   = "last_mood";
    private static final String KEY_LAST_STRESS = "last_stress";

    public void saveMoodEntry(int mood, int stress) {
        prefs.edit()
                .putInt(KEY_LAST_MOOD,   mood)
                .putInt(KEY_LAST_STRESS, stress)
                .apply();
    }

    public int getLastMood()   { return prefs.getInt(KEY_LAST_MOOD, 0); }
    public int getLastStress() { return prefs.getInt(KEY_LAST_STRESS, 0); }
}
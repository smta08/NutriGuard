package com.taha.nutriguard.ui.fragments;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.taha.nutriguard.R;
import com.taha.nutriguard.repository.LocalPreferences;
import java.util.Locale;

public class SleepFragment extends Fragment {

    private int bedHour = 22, bedMinute = 0;
    private int wakeHour = 6, wakeMinute = 0;
    private boolean bedtimeSet = false, waketimeSet = false;
    private TextView sleepHoursDisplay, sleepAvgDisplay, sleepTipText;
    private MaterialButton bedtimeBtn, waketimeBtn;
    private LocalPreferences localPrefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sleep, container, false);

        localPrefs        = new LocalPreferences(requireContext());
        sleepHoursDisplay = view.findViewById(R.id.sleep_hours_display);
        sleepAvgDisplay   = view.findViewById(R.id.sleep_avg_display);
        sleepTipText      = view.findViewById(R.id.sleep_tip_text);
        bedtimeBtn        = view.findViewById(R.id.bedtime_picker_btn);
        waketimeBtn       = view.findViewById(R.id.waketime_picker_btn);
        MaterialButton saveBtn = view.findViewById(R.id.save_sleep_btn);

        // Restore state
        if (savedInstanceState != null) {
            bedHour     = savedInstanceState.getInt("bed_hour", 22);
            bedMinute   = savedInstanceState.getInt("bed_minute", 0);
            wakeHour    = savedInstanceState.getInt("wake_hour", 6);
            wakeMinute  = savedInstanceState.getInt("wake_minute", 0);
            bedtimeSet  = savedInstanceState.getBoolean("bedtime_set", false);
            waketimeSet = savedInstanceState.getBoolean("waketime_set", false);
            updateButtonLabels();
        }

        updateSleepDisplay();

        // Bedtime picker
        bedtimeBtn.setOnClickListener(v -> {
            new TimePickerDialog(getContext(), (tp, hour, minute) -> {
                bedHour   = hour;
                bedMinute = minute;
                bedtimeSet = true;
                bedtimeBtn.setText(String.format(Locale.getDefault(),
                        "Bedtime: %02d:%02d", hour, minute));
            }, bedHour, bedMinute, true).show();
        });

        // Wake time picker
        waketimeBtn.setOnClickListener(v -> {
            new TimePickerDialog(getContext(), (tp, hour, minute) -> {
                wakeHour   = hour;
                wakeMinute = minute;
                waketimeSet = true;
                waketimeBtn.setText(String.format(Locale.getDefault(),
                        "Wake Time: %02d:%02d", hour, minute));
            }, wakeHour, wakeMinute, true).show();
        });

        // Save sleep entry
        saveBtn.setOnClickListener(v -> {
            if (!bedtimeSet || !waketimeSet) {
                Snackbar.make(view, "Please set both bedtime and wake time",
                        Snackbar.LENGTH_SHORT).show();
                return;
            }
            double hours = calculateSleepHours();
            localPrefs.saveLastSleepHours(hours);
            updateSleepDisplay();
            Snackbar.make(view, String.format(Locale.getDefault(),
                            "Sleep logged: %.1f hours ✓", hours),
                    Snackbar.LENGTH_SHORT).show();
        });

        return view;
    }

    private double calculateSleepHours() {
        int bedTotal  = bedHour * 60 + bedMinute;
        int wakeTotal = wakeHour * 60 + wakeMinute;
        if (wakeTotal < bedTotal) wakeTotal += 24 * 60; // overnight
        return (wakeTotal - bedTotal) / 60.0;
    }

    private void updateSleepDisplay() {
        double lastSleep = localPrefs.getLastSleepHours();
        if (lastSleep > 0) {
            sleepHoursDisplay.setText(String.format(Locale.getDefault(),
                    "%.1f", lastSleep));
            updateSleepTip(lastSleep);
        }
        double avg = localPrefs.getWeeklySleepAverage();
        if (avg > 0) {
            sleepAvgDisplay.setText(String.format(Locale.getDefault(),
                    "%.1f", avg));
        }
    }

    private void updateSleepTip(double hours) {
        if (hours < 6) {
            sleepTipText.setText("⚠️ You slept under 6 hours. Sleep debt is accumulating — try to sleep earlier tonight.");
        } else if (hours < 7) {
            sleepTipText.setText("You're slightly under the recommended 7–9 hours. Try to add 30 minutes tonight.");
        } else if (hours <= 9) {
            sleepTipText.setText("✅ Great sleep! You're within the healthy 7–9 hour range.");
        } else {
            sleepTipText.setText("You slept over 9 hours. Oversleeping can sometimes signal fatigue — check your stress levels.");
        }
    }

    private void updateButtonLabels() {
        if (bedtimeSet) bedtimeBtn.setText(String.format(Locale.getDefault(),
                "Bedtime: %02d:%02d", bedHour, bedMinute));
        if (waketimeSet) waketimeBtn.setText(String.format(Locale.getDefault(),
                "Wake Time: %02d:%02d", wakeHour, wakeMinute));
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("bed_hour",    bedHour);
        outState.putInt("bed_minute",  bedMinute);
        outState.putInt("wake_hour",   wakeHour);
        outState.putInt("wake_minute", wakeMinute);
        outState.putBoolean("bedtime_set",  bedtimeSet);
        outState.putBoolean("waketime_set", waketimeSet);
    }
}
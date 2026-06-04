package com.taha.nutriguard.ui.fragments;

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

public class HydrationFragment extends Fragment {

    private LocalPreferences localPrefs;
    private TextView waterCountDisplay, waterEmojiRow, waterGoalLabel;
    private int dailyGoal = 8;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_hydration, container, false);

        localPrefs       = new LocalPreferences(requireContext());
        waterCountDisplay = view.findViewById(R.id.water_count_display);
        waterEmojiRow    = view.findViewById(R.id.water_emoji_row);
        waterGoalLabel   = view.findViewById(R.id.water_goal_label);

        // Restore saved state on rotation
        if (savedInstanceState != null) {
            dailyGoal = savedInstanceState.getInt("daily_goal", 8);
        }

        updateDisplay();

        MaterialButton addBtn   = view.findViewById(R.id.add_water_button);
        MaterialButton resetBtn = view.findViewById(R.id.reset_water_button);

        addBtn.setOnClickListener(v -> {
            int current = localPrefs.getWaterCount();
            if (current >= dailyGoal) {
                Snackbar.make(view, "🎉 Daily goal reached!",
                        Snackbar.LENGTH_SHORT).show();
                return;
            }
            localPrefs.incrementWater();
            updateDisplay();
            Snackbar.make(view, "Glass added ✓", Snackbar.LENGTH_SHORT).show();
        });

        resetBtn.setOnClickListener(v -> {
            localPrefs.resetWaterCount();
            updateDisplay();
            Snackbar.make(view, "Reset done", Snackbar.LENGTH_SHORT).show();
        });

        return view;
    }

    private void updateDisplay() {
        int count = localPrefs.getWaterCount();
        waterCountDisplay.setText(String.valueOf(count));
        waterGoalLabel.setText("/ " + dailyGoal + " glasses today");

        // Build emoji row — filled vs empty
        StringBuilder emojis = new StringBuilder();
        for (int i = 0; i < dailyGoal; i++) {
            emojis.append(i < count ? "💧" : "🥤");
        }
        waterEmojiRow.setText(emojis.toString());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("daily_goal", dailyGoal);
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDisplay(); // Refresh when returning to screen
    }
}
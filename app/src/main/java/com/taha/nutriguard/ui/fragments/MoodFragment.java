package com.taha.nutriguard.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.taha.nutriguard.R;
import com.taha.nutriguard.repository.LocalPreferences;

public class MoodFragment extends Fragment {

    private int selectedMood = 0;
    private TextView moodLabel, stressLabel;
    private LocalPreferences localPrefs;
    private final String[] stressLabels = {
            "Very Calm", "Calm", "Moderate", "Stressed", "Very Stressed"
    };
    private final String[] moodLabels = {
            "", "Very Low 😞", "Low 😕", "Neutral 😐", "Good 🙂", "Great 😄"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mood, container, false);

        localPrefs  = new LocalPreferences(requireContext());
        moodLabel   = view.findViewById(R.id.mood_label);
        stressLabel = view.findViewById(R.id.stress_label);

        // Mood emoji click listeners
        int[] moodIds = {R.id.mood_1, R.id.mood_2, R.id.mood_3,
                R.id.mood_4, R.id.mood_5};
        for (int i = 0; i < moodIds.length; i++) {
            final int moodValue = i + 1;
            view.findViewById(moodIds[i]).setOnClickListener(v -> {
                selectedMood = moodValue;
                moodLabel.setText(moodLabels[moodValue]);
                // Highlight selected
                for (int id : moodIds) {
                    view.findViewById(id).setAlpha(0.4f);
                }
                v.setAlpha(1.0f);
            });
        }

        // Stress seekbar
        SeekBar seekBar = view.findViewById(R.id.stress_seekbar);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                stressLabel.setText(stressLabels[progress]);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        // Save button
        MaterialButton saveBtn = view.findViewById(R.id.save_mood_btn);
        saveBtn.setOnClickListener(v -> {
            if (selectedMood == 0) {
                Snackbar.make(view, "Please select a mood first",
                        Snackbar.LENGTH_SHORT).show();
                return;
            }
            int stressLevel = seekBar.getProgress() + 1;
            localPrefs.saveMoodEntry(selectedMood, stressLevel);
            Snackbar.make(view, "Check-in saved ✓", Snackbar.LENGTH_SHORT).show();
        });

        return view;
    }
}
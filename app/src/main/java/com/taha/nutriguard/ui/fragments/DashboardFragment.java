package com.taha.nutriguard.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.taha.nutriguard.R;
import com.taha.nutriguard.repository.LocalPreferences;
import java.util.Calendar;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        TextView greetingText   = view.findViewById(R.id.greeting_text);
        TextView subGreeting    = view.findViewById(R.id.sub_greeting);
        TextView hydrationSummary = view.findViewById(R.id.hydration_summary);
        TextView sleepSummary   = view.findViewById(R.id.sleep_summary);
        TextView moodSummary    = view.findViewById(R.id.mood_summary);
        Button logoutBtn        = view.findViewById(R.id.logout_button);

        // Time-based greeting
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String timeGreeting;
        if (hour < 12)      timeGreeting = "Good morning";
        else if (hour < 17) timeGreeting = "Good afternoon";
        else                timeGreeting = "Good evening";

        // Firebase username
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getEmail() != null) {
            String username = user.getEmail().split("@")[0];
            greetingText.setText(timeGreeting + ", " + username + " 👋");
        } else {
            greetingText.setText(timeGreeting + " 👋");
        }

        subGreeting.setText("Here's your health summary for today");

        // Load local data
        LocalPreferences prefs = new LocalPreferences(requireContext());

        // Hydration
        int waterCount = prefs.getWaterCount();
        hydrationSummary.setText(waterCount + " / 8 glasses today");

        // Sleep
        double lastSleep = prefs.getLastSleepHours();
        if (lastSleep > 0) {
            sleepSummary.setText(String.format(
                    Locale.getDefault(), "Last night: %.1f hours", lastSleep));
        }

        // Mood
        int lastMood = prefs.getLastMood();
        if (lastMood > 0) {
            String[] moodLabels = {"", "Very Low 😞", "Low 😕",
                    "Neutral 😐", "Good 🙂", "Great 😄"};
            moodSummary.setText("Today: " + moodLabels[lastMood]);
        }

        // Logout
        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getActivity(),
                    com.taha.nutriguard.ui.auth.LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Data refreshes automatically when user returns to dashboard
    }
}
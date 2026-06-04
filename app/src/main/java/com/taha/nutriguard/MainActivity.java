package com.taha.nutriguard;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.taha.nutriguard.repository.LocalPreferences;
import com.taha.nutriguard.ui.fragments.DashboardFragment;
import com.taha.nutriguard.ui.fragments.HydrationFragment;
import com.taha.nutriguard.ui.fragments.MealsFragment;
import com.taha.nutriguard.ui.fragments.MoodFragment;
import com.taha.nutriguard.ui.fragments.SleepFragment;

public class MainActivity extends AppCompatActivity {

    private FloatingActionButton fab;
    private int currentNavId = R.id.nav_dashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        fab = findViewById(R.id.fab);

        loadFragment(new DashboardFragment());

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            currentNavId = id;

            if (id == R.id.nav_dashboard) {
                selected = new DashboardFragment();
            } else if (id == R.id.nav_meals) {
                selected = new MealsFragment();
            } else if (id == R.id.nav_hydration) {
                selected = new HydrationFragment();
            } else if (id == R.id.nav_sleep) {
                selected = new SleepFragment();
            } else if (id == R.id.nav_mood) {
                selected = new MoodFragment();
            }

            return loadFragment(selected);
        });

        // FAB — quick log water from anywhere
        fab.setOnClickListener(v -> {
            LocalPreferences prefs = new LocalPreferences(this);
            int before = prefs.getWaterCount();
            prefs.incrementWater();
            int after = prefs.getWaterCount();

            Snackbar.make(fab, "💧 Glass logged! " + after + " today",
                            Snackbar.LENGTH_LONG)
                    .setAction("Undo", undoView -> {
                        prefs.resetWaterCount();
                        for (int i = 0; i < before; i++) prefs.incrementWater();
                        Snackbar.make(fab, "Undone ✓",
                                Snackbar.LENGTH_SHORT).show();
                    })
                    .show();
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}
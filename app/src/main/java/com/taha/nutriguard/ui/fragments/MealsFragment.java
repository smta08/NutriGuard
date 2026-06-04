package com.taha.nutriguard.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.taha.nutriguard.R;
import com.taha.nutriguard.viewmodel.MealsViewModel;
import java.util.ArrayList;

public class MealsFragment extends Fragment {

    private MealsViewModel viewModel;
    private MealAdapter adapter;
    private TextInputEditText searchInput;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_meals, container, false);

        // Setup ViewModel
        viewModel = new ViewModelProvider(this).get(MealsViewModel.class);

        // Setup RecyclerView
        RecyclerView recyclerView = view.findViewById(R.id.meals_recycler_view);
        adapter = new MealAdapter(new ArrayList<>());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        android.widget.ProgressBar progressBar = view.findViewById(R.id.progress_bar);
        searchInput = view.findViewById(R.id.search_input);
        MaterialButton searchButton = view.findViewById(R.id.search_button);

        // Search button click
        searchButton.setOnClickListener(v -> performSearch());

        // Keyboard search action
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });

        // Restore search query after rotation
        if (savedInstanceState != null) {
            String lastQuery = savedInstanceState.getString("last_query", "");
            if (!lastQuery.isEmpty()) {
                searchInput.setText(lastQuery);
                viewModel.searchMeals(lastQuery);
            }
        }

        // Observe results
        viewModel.getMeals().observe(getViewLifecycleOwner(),
                meals -> adapter.updateMeals(meals));

        viewModel.getLoading().observe(getViewLifecycleOwner(),
                isLoading -> progressBar.setVisibility(
                        isLoading ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(),
                error -> Snackbar.make(view, error, Snackbar.LENGTH_LONG).show());

        // Chip filter
        com.google.android.material.chip.Chip chipHalal =
                view.findViewById(R.id.chip_halal);
        if (chipHalal != null) {
            chipHalal.setOnCheckedChangeListener((buttonView, isChecked) ->
                    viewModel.setHalalOnly(isChecked));
        }

        return view;
    }

    private void performSearch() {
        if (searchInput.getText() != null) {
            String query = searchInput.getText().toString().trim();
            if (!query.isEmpty()) viewModel.searchMeals(query);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (searchInput != null && searchInput.getText() != null) {
            outState.putString("last_query", searchInput.getText().toString());
        }
    }
}
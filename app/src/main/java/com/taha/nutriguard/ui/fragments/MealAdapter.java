package com.taha.nutriguard.ui.fragments;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.taha.nutriguard.R;
import com.taha.nutriguard.model.Meal;
import java.util.List;

public class MealAdapter extends RecyclerView.Adapter<MealAdapter.MealViewHolder> {

    private List<Meal> meals;

    public MealAdapter(List<Meal> meals) { this.meals = meals; }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_meal, parent, false);
        return new MealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        Meal meal = meals.get(position);
        holder.mealName.setText(meal.getName());
        holder.mealCalories.setText(String.format("%.0f kcal", meal.getCalories()));
        holder.mealMacros.setText(String.format("P: %.1fg  C: %.1fg  F: %.1fg",
                meal.getProtein(), meal.getCarbs(), meal.getFat()));
        holder.halalBadge.setVisibility(meal.isHalal() ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() { return meals.size(); }

    public void updateMeals(List<Meal> newMeals) {
        this.meals = newMeals;
        notifyDataSetChanged();
    }

    static class MealViewHolder extends RecyclerView.ViewHolder {
        TextView mealName, mealCalories, mealMacros, halalBadge;

        MealViewHolder(@NonNull View itemView) {
            super(itemView);
            mealName     = itemView.findViewById(R.id.meal_name);
            mealCalories = itemView.findViewById(R.id.meal_calories);
            mealMacros   = itemView.findViewById(R.id.meal_macros);
            halalBadge   = itemView.findViewById(R.id.halal_badge);
        }
    }
}
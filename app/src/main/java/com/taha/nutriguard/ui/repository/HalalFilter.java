package com.taha.nutriguard.repository;

import com.taha.nutriguard.model.Meal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HalalFilter {

    private static final List<String> NON_HALAL_KEYWORDS = Arrays.asList(
            "pork", "bacon", "ham", "lard", "pepperoni",
            "salami", "prosciutto", "chorizo", "wine", "beer",
            "alcohol", "gelatin", "carnitas", "sausage"
    );

    public static void applyHalalFilter(List<Meal> meals) {
        for (Meal meal : meals) {
            String nameLower = meal.getName().toLowerCase();
            boolean isHalal  = true;
            for (String keyword : NON_HALAL_KEYWORDS) {
                if (nameLower.contains(keyword)) {
                    isHalal = false;
                    break;
                }
            }
            meal.setHalal(isHalal);
        }
    }

    public static List<Meal> filterHalalOnly(List<Meal> meals) {
        List<Meal> filtered = new ArrayList<>();
        for (Meal meal : meals) {
            if (meal.isHalal()) filtered.add(meal);
        }
        return filtered;
    }
}
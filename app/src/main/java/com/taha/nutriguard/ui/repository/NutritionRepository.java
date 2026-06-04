package com.taha.nutriguard.repository;

import android.content.Context;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.taha.nutriguard.model.Meal;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class NutritionRepository {

    private static final String BASE_URL =
            "https://world.openfoodfacts.org/cgi/search.pl?search_terms=";

    // Timeout: 10 seconds, retry 2 times
    private static final int TIMEOUT_MS    = 10000;
    private static final int MAX_RETRIES   = 2;
    private static final float RETRY_BACKOFF = 1.0f;

    private final RequestQueue queue;

    public NutritionRepository(Context context) {
        queue = Volley.newRequestQueue(context);
    }

    public interface MealCallback {
        void onSuccess(List<Meal> meals);
        void onError(String message);
    }

    public void searchMeals(String query, MealCallback callback) {
        String url = BASE_URL + query.replace(" ", "+")
                + "&search_simple=1&action=process&json=1&page_size=20";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    List<Meal> meals = new ArrayList<>();
                    try {
                        JSONArray products = response.getJSONArray("products");
                        for (int i = 0; i < products.length(); i++) {
                            JSONObject product = products.getJSONObject(i);
                            String name = product.optString("product_name", "").trim();
                            if (name.isEmpty()) continue;

                            JSONObject nutriments = product.optJSONObject("nutriments");
                            double calories = 0, protein = 0, carbs = 0, fat = 0;
                            if (nutriments != null) {
                                calories = nutriments.optDouble("energy-kcal_100g", 0);
                                protein  = nutriments.optDouble("proteins_100g", 0);
                                carbs    = nutriments.optDouble("carbohydrates_100g", 0);
                                fat      = nutriments.optDouble("fat_100g", 0);
                            }
                            meals.add(new Meal(name, calories, protein, carbs, fat));
                        }

                        if (meals.isEmpty()) {
                            callback.onError("No results found for \"" + query + "\"");
                        } else {
                            HalalFilter.applyHalalFilter(meals);
                            callback.onSuccess(meals);
                        }
                    } catch (Exception e) {
                        callback.onError("Failed to parse response");
                    }
                },
                error -> {
                    // Give a friendlier message based on error type
                    String msg = "Slow connection — please try again";
                    if (error.networkResponse != null) {
                        msg = "Server error " + error.networkResponse.statusCode;
                    }
                    callback.onError(msg);
                }
        );

        // Set retry policy — this is the key fix
        request.setRetryPolicy(new DefaultRetryPolicy(
                TIMEOUT_MS,
                MAX_RETRIES,
                RETRY_BACKOFF
        ));

        queue.add(request);
    }
}
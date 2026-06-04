package com.taha.nutriguard.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.taha.nutriguard.model.Meal;
import com.taha.nutriguard.repository.HalalFilter;
import com.taha.nutriguard.repository.NutritionRepository;
import java.util.ArrayList;
import java.util.List;

public class MealsViewModel extends AndroidViewModel {

    private final NutritionRepository repository;
    private final MutableLiveData<List<Meal>> mealsLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData     = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData  = new MutableLiveData<>();
    private List<Meal> allMeals  = new ArrayList<>();
    private boolean halalOnly    = false;

    public MealsViewModel(@NonNull Application application) {
        super(application);
        repository = new NutritionRepository(application);
    }

    public LiveData<List<Meal>> getMeals()  { return mealsLiveData; }
    public LiveData<String> getError()      { return errorLiveData; }
    public LiveData<Boolean> getLoading()   { return loadingLiveData; }

    public void searchMeals(String query) {
        loadingLiveData.setValue(true);
        repository.searchMeals(query, new NutritionRepository.MealCallback() {
            @Override
            public void onSuccess(List<Meal> meals) {
                loadingLiveData.setValue(false);
                allMeals = meals;
                if (halalOnly) {
                    mealsLiveData.setValue(HalalFilter.filterHalalOnly(meals));
                } else {
                    mealsLiveData.setValue(meals);
                }
            }
            @Override
            public void onError(String message) {
                loadingLiveData.setValue(false);
                errorLiveData.setValue(message);
            }
        });
    }

    public void setHalalOnly(boolean halalOnly) {
        this.halalOnly = halalOnly;
        if (halalOnly) {
            mealsLiveData.setValue(HalalFilter.filterHalalOnly(allMeals));
        } else {
            mealsLiveData.setValue(allMeals);
        }
    }
}
package com.taha.nutriguard.model;

public class Meal {
    private String name;
    private double calories;
    private double protein;
    private double carbs;
    private double fat;
    private boolean isHalal;

    public Meal(String name, double calories, double protein,
                double carbs, double fat) {
        this.name     = name;
        this.calories = calories;
        this.protein  = protein;
        this.carbs    = carbs;
        this.fat      = fat;
        this.isHalal  = true;
    }

    public String getName()     { return name; }
    public double getCalories() { return calories; }
    public double getProtein()  { return protein; }
    public double getCarbs()    { return carbs; }
    public double getFat()      { return fat; }
    public boolean isHalal()    { return isHalal; }
    public void setHalal(boolean halal) { isHalal = halal; }
}
package com.example.u_taste.model;

public class RecipeNutrition {

    public double calories;
    public double carbs;
    public double fat;
    public double proteins;
    public double salt;
    public double fibers;

    public RecipeNutrition(double calories, double carbs, double fat,
                           double proteins, double salt, double fibers) {
        this.calories = calories;
        this.carbs = carbs;
        this.fat = fat;
        this.proteins = proteins;
        this.salt = salt;
        this.fibers = fibers;
    }
}

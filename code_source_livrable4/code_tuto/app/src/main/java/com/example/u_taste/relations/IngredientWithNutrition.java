package com.example.u_taste.relations;

import com.example.u_taste.model.Ingredient;
import com.example.u_taste.model.NutritionFact;
import com.example.u_taste.model.RecipeIngredient;

import java.util.ArrayList;
import java.util.List;

/**
 * Clean data structure combining:
 * - Ingredient (product)
 * - RecipeIngredient (usage)
 * - List of NutritionFacts
 */
public class IngredientWithNutrition {

    public Ingredient ingredient;
    public RecipeIngredient recipeIngredient;
    public List<NutritionFact> nutritionFacts = new ArrayList<>();

    public double getGramsUsed() {
        return recipeIngredient != null ? recipeIngredient.getGramsUsed() : 0;
    }

    public double getPercentUsed() {
        return recipeIngredient != null ? recipeIngredient.getPercentUsed() : 0;
    }

    /** Returns nutrient value scaled to gramsUsed */
    public double computeScaled(double per100gValue) {
        return per100gValue * (getGramsUsed() / 100.0);
    }
}

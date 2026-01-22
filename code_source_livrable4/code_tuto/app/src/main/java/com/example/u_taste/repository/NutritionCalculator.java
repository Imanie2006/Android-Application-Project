package com.example.u_taste.repository;

import com.example.u_taste.dao.RecipeIngredientDao;
import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.model.Ingredient;
import com.example.u_taste.model.NutritionFact;
import com.example.u_taste.model.RecipeIngredient;
import com.example.u_taste.dao.NutritionFactDao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for computing total nutrition of a recipe
 * using the NEW architecture:
 *
 * Ingredient = PRODUCT
 * RecipeIngredient = usage (gramsUsed, percentUsed)
 * NutritionFact = per-100g facts
 */
public class NutritionCalculator {

    private final IngredientDao ingredientDao;
    private final RecipeIngredientDao recipeIngredientDao;
    private final NutritionFactDao nutritionFactDao;

    public NutritionCalculator(IngredientDao ingredientDao,
                               RecipeIngredientDao recipeIngredientDao,
                               NutritionFactDao nutritionFactDao) {
        this.ingredientDao = ingredientDao;
        this.recipeIngredientDao = recipeIngredientDao;
        this.nutritionFactDao = nutritionFactDao;
    }

    /** Nutrition totals for a recipe */
    public static class Totals {
        public double energyKcal;
        public double carbohydrates;
        public double fats;
        public double proteins;
        public double fibers;
        public double salt;

        @Override
        public String toString() {
            return "Calories: " + round(energyKcal) + " kcal\n" +
                    "Glucides: " + round(carbohydrates) + " g\n" +
                    "Lipides: " + round(fats) + " g\n" +
                    "Protéines: " + round(proteins) + " g\n" +
                    "Fibres: " + round(fibers) + " g\n" +
                    "Sel: " + round(salt) + " g";
        }

        private String round(double v) {
            return String.format("%.2f", v);
        }
    }

    /**
     * Compute total nutrients for a recipe:
     * - Get all RecipeIngredient rows
     * - For each: use gramsUsed
     * - Scale per-100g facts accordingly
     */
    public Totals computeForRecipe(long recipeId) {

        Totals totals = new Totals();

        List<RecipeIngredient> recipeIngredients =
                recipeIngredientDao.getByRecipeId(recipeId);

        if (recipeIngredients == null || recipeIngredients.isEmpty())
            return totals;

        for (RecipeIngredient ri : recipeIngredients) {

            // Load the ingredient PRODUCT
            Ingredient ingredient = ingredientDao.getById(ri.getIngredientId());
            if (ingredient == null) continue;


            double gramsUsed = ri.getGramsUsed();
            if (gramsUsed <= 0) continue;

            // Load per-100g nutrition
            List<NutritionFact> facts =
                    nutritionFactDao.getByIngredientId(ingredient.getId());

            Map<String, Double> map = factsToMap(facts);

            double scale = gramsUsed / 100.0;

            totals.energyKcal    += get(map, "energy_kcal_100g")    * scale;
            totals.carbohydrates += get(map, "carbohydrates_100g")  * scale;
            totals.fats          += get(map, "fat_100g")            * scale;
            totals.proteins      += get(map, "proteins_100g")       * scale;
            totals.fibers        += get(map, "fiber_100g")          * scale;
            totals.salt          += get(map, "salt_100g")           * scale;
        }

        return totals;
    }

    private Map<String, Double> factsToMap(List<NutritionFact> facts) {
        Map<String, Double> map = new HashMap<>();
        if (facts == null) return map;
        for (NutritionFact f : facts) {
            map.put(f.name, f.value);
        }
        return map;
    }

    private double get(Map<String, Double> map, String key) {
        return map.getOrDefault(key, 0.0);
    }
}

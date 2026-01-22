package com.example.u_taste.repository;

import android.content.Context;

import com.example.u_taste.AppDatabase;
import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.dao.RecipeIngredientDao;
import com.example.u_taste.model.Ingredient;
import com.example.u_taste.model.NutritionFact;
import com.example.u_taste.model.RecipeIngredient;
import com.example.u_taste.relations.IngredientWithNutrition;
import com.example.u_taste.model.RecipeNutrition;
import com.example.u_taste.dao.NutritionFactDao;


import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsible for:
 * - fetching all ingredient usages in a recipe
 * - rebuilding IngredientWithNutrition objects
 * - computing total nutrition for a recipe
 */
public class RecipeRepository {

    private final IngredientDao ingredientDao;
    private final NutritionFactDao nutritionFactDao;
    private final RecipeIngredientDao recipeIngredientDao;

    public RecipeRepository(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        ingredientDao = db.ingredientDao();
        nutritionFactDao = db.nutritionFactDao();
        recipeIngredientDao = db.recipeIngredientDao();
    }

    /**
     * Loads a list of IngredientWithNutrition for a given recipe.
     */
    public List<IngredientWithNutrition> getIngredientsWithNutrition(long recipeId) {

        List<RecipeIngredient> usages = recipeIngredientDao.getByRecipeId(recipeId);
        List<IngredientWithNutrition> result = new ArrayList<>();

        for (RecipeIngredient usage : usages) {

            Ingredient ingredient = ingredientDao.getById(usage.getIngredientId());
            if (ingredient == null) continue;

            List<NutritionFact> facts = nutritionFactDao.getByIngredientId(ingredient.getId());

            IngredientWithNutrition full = new IngredientWithNutrition();
            full.ingredient = ingredient;
            full.recipeIngredient = usage;
            full.nutritionFacts = facts;

            result.add(full);
        }

        return result;
    }

    /**
     * Computes the total nutrition of a recipe.
     */
    public RecipeNutrition computeRecipeNutrition(long recipeId) {

        List<IngredientWithNutrition> list = getIngredientsWithNutrition(recipeId);

        double totalCalories = 0;
        double totalCarbs = 0;
        double totalFat = 0;
        double totalProteins = 0;
        double totalSalt = 0;
        double totalFibers = 0;

        for (IngredientWithNutrition ing : list) {
            double gramsUsed = ing.getGramsUsed();
            double scale = gramsUsed / 100.0;

            for (NutritionFact nf : ing.nutritionFacts) {

                if (nf.getName() == null) continue;

                switch (nf.getName()) {

                    case "energy-kcal_100g":
                        totalCalories += nf.getValue() * scale;
                        break;

                    case "carbohydrates_100g":
                        totalCarbs += nf.getValue() * scale;
                        break;

                    case "fat_100g":
                        totalFat += nf.getValue() * scale;
                        break;

                    case "proteins_100g":
                        totalProteins += nf.getValue() * scale;
                        break;

                    case "salt_100g":
                        totalSalt += nf.getValue() * scale;
                        break;

                    case "fiber_100g":
                        totalFibers += nf.getValue() * scale;
                        break;
                }
            }
        }

        return new RecipeNutrition(
                totalCalories,
                totalCarbs,
                totalFat,
                totalProteins,
                totalSalt,
                totalFibers
        );
    }
}

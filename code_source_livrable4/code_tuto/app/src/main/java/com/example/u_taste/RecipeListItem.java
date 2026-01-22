package com.example.u_taste;

import android.content.Context;

import com.example.u_taste.model.Recipe;
import com.example.u_taste.repository.NutritionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecipeListItem {

    public long id;
    public String name;
    public String description;
    public double calories;
    public double averageRating;

    public RecipeListItem(long id, String name, String description, double calories, double rating) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.calories = calories;
        this.averageRating = rating;
    }

    /** Build a list of RecipeListItem objects from DB recipes. */
    public static List<RecipeListItem> from(
            List<Recipe> recipes,
            NutritionRepository repo,
            Context context
    ) {
        List<RecipeListItem> list = new ArrayList<>();
        AppDatabase db = AppDatabase.getDatabase(context);

        for (Recipe r : recipes) {

            // ⭐ CALORIES
            double calories = 0.0;
            try {
                Map<String, Double> totals = repo.getTotalNutritionForRecipe(r.getId());
                if (totals != null) {
                    if (totals.containsKey("calories")) {
                        calories = totals.get("calories");
                    } else if (totals.containsKey("energy_kcal_100g")) {
                        calories = totals.get("energy_kcal_100g");
                    }
                }
            } catch (Exception ignored) {}

            // ⭐ AVERAGE RATING
            Float avg = null;
            try {
                avg = db.saleDao().getAverageRating(r.getId());
            } catch (Exception ignored) {}

            // ⭐ CREATE LIST ITEM WITH DESCRIPTION
            list.add(new RecipeListItem(
                    r.getId(),
                    r.getName(),
                    r.getDescription(),   // <── description added
                    calories,
                    avg == null ? 0.0 : avg
            ));
        }

        return list;
    }
}

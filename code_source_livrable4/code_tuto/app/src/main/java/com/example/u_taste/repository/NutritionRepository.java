package com.example.u_taste.repository;

import android.content.Context;
import android.util.Log;

import androidx.annotation.WorkerThread;

import com.example.u_taste.AppDatabase;
import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.dao.NutritionFactDao;
import com.example.u_taste.dao.RecipeIngredientDao;
import com.example.u_taste.model.NutritionFact;
import com.example.u_taste.model.RecipeIngredient;
import com.example.u_taste.network.RetrofitClient;
import com.example.u_taste.network.model.OffNutriments;
import com.example.u_taste.network.model.OffProduct;
import com.example.u_taste.network.model.OffProductResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Response;

/**
 * Loads nutrition from OpenFoodFacts and computes totals for a recipe.
 */
public class NutritionRepository {

    private final IngredientDao ingredientDao;
    private final NutritionFactDao nutritionFactDao;
    private final RecipeIngredientDao recipeIngredientDao;

    public NutritionRepository(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        this.ingredientDao = db.ingredientDao();
        this.nutritionFactDao = db.nutritionFactDao();
        this.recipeIngredientDao = db.recipeIngredientDao();
    }

    /** Holds OFF product nutrition + name */
    public static class ProductNutrition {
        public String productName;
        public OffNutriments nutriments;
    }

    @WorkerThread
    public ProductNutrition fetchProductNutrition(String barcode) {
        try {
            Call<OffProductResponse> call =
                    RetrofitClient.getInstance().getService().getProduct(barcode);

            Response<OffProductResponse> response = call.execute();
            if (!response.isSuccessful() || response.body() == null) return null;

            OffProduct product = response.body().product;
            if (product == null || product.nutriments == null) return null;

            ProductNutrition pn = new ProductNutrition();
            pn.productName = product.product_name != null ? product.product_name : "Unknown";
            pn.nutriments = product.nutriments;

            return pn;

        } catch (IOException e) {
            return null;
        }
    }

    /** Save nutrition for an ingredient */
    public void saveFactsForIngredient(long ingredientId, OffNutriments n) {
        if (n == null) return;

        List<NutritionFact> list = new ArrayList<>();

        addFact(list, ingredientId, "energy_kcal_100g",
                n.energy_kcal_100g != null ? n.energy_kcal_100g : 0.0, "kcal");

        addFact(list, ingredientId, "fat_100g", n.fat_100g != null ? n.fat_100g : 0.0, "g");
        addFact(list, ingredientId, "carbohydrates_100g", n.carbohydrates_100g != null ? n.carbohydrates_100g : 0.0, "g");
        addFact(list, ingredientId, "sugars_100g", n.sugars_100g != null ? n.sugars_100g : 0.0, "g");
        addFact(list, ingredientId, "proteins_100g", n.proteins_100g != null ? n.proteins_100g : 0.0, "g");
        addFact(list, ingredientId, "fiber_100g", n.fiber_100g != null ? n.fiber_100g : 0.0, "g");
        addFact(list, ingredientId, "salt_100g", n.salt_100g != null ? n.salt_100g : 0.0, "g");

        nutritionFactDao.deleteByIngredientId(ingredientId);
        nutritionFactDao.upsertAll(list);
    }

    private void addFact(List<NutritionFact> list, long ingId, String name, Double value, String unit) {
        NutritionFact f = new NutritionFact();
        f.ingredientId = ingId;
        f.name = name;
        f.value = value != null ? value : 0.0;
        f.unit = unit;
        list.add(f);
    }

    /** Compute total nutrition for a recipe */
    @WorkerThread
    public Map<String, Double> getTotalNutritionForRecipe(long recipeId) {
        List<RecipeIngredient> usageList = recipeIngredientDao.getByRecipeId(recipeId);
        Map<String, Double> totals = new HashMap<>();

        for (RecipeIngredient ri : usageList) {

            double scale = ri.getGramsUsed() / 100.0;
            if (scale <= 0) continue;

            List<NutritionFact> facts =
                    nutritionFactDao.getByIngredientId(ri.getIngredientId());

            if (facts == null) continue;

            for (NutritionFact f : facts) {
                double scaled = f.value * scale;
                totals.put(f.name, totals.getOrDefault(f.name, 0.0) + scaled);
            }
        }

        return totals;
    }

    /** Build summary text */
    @WorkerThread
    public List<String> getReadableNutritionSummary(long recipeId) {

        Map<String, Double> totals = getTotalNutritionForRecipe(recipeId);
        List<String> lines = new ArrayList<>();

        if (totals.isEmpty()) {
            lines.add("No nutrition data available");
            return lines;
        }

        // ================================================
        // 🟩 1) MERGE BOTH CALORIE KEYS INTO ONE (CORRECT ONE)
        // ================================================
        Double kcal_correct = totals.get("energy-kcal_100g");   // correct value from older DB
        Double kcal_standard = totals.get("energy_kcal_100g");  // may be 0.0

        Double kcal;

        if (kcal_correct != null && kcal_correct > 0) {
            kcal = kcal_correct;     // use the correct one
        } else if (kcal_standard != null) {
            kcal = kcal_standard;    // fallback
        } else {
            kcal = 0.0;
        }

        // Always show only ONE energy line
        lines.add("Energy: " + String.format("%.1f kcal", kcal));

        // ================================================
        // 🟦 2) SHOW FIXED ORDER MACROS
        // ================================================
        addFixed(lines, totals, "fat_100g", "Fat");
        addFixed(lines, totals, "carbohydrates_100g", "Carbohydrates");
        addFixed(lines, totals, "fiber_100g", "Fiber");
        addFixed(lines, totals, "proteins_100g", "Proteins");
        addFixed(lines, totals, "salt_100g", "Salt");

        // ================================================
        // 🟧 3) ADD OTHER NUTRIENTS (SKIP CALORIES + SUGARS)
        // ================================================
        for (Map.Entry<String, Double> e : totals.entrySet()) {

            String key = e.getKey();
            if (key == null) continue;

            // Skip ALL calorie keys
            if (key.equals("energy_kcal_100g")) continue;
            if (key.equals("energy-kcal_100g")) continue;

            // Skip already shown nutrients
            if (key.equals("fat_100g")) continue;
            if (key.equals("carbohydrates_100g")) continue;
            if (key.equals("fiber_100g")) continue;
            if (key.equals("proteins_100g")) continue;
            if (key.equals("salt_100g")) continue;

            // Skip sugars
            if (key.toLowerCase().contains("sugar")) continue;

            lines.add(formatLabel(key) + ": " + String.format("%.1f g", e.getValue()));
        }

        return lines;
    }

    private void addFixed(List<String> lines, Map<String, Double> totals, String key, String label) {
        Double v = totals.get(key);
        if (v == null) v = 0.0;
        lines.add(label + ": " + String.format("%.1f g", v));
    }

    private String detectUnitFromName(String name) {
        if (name == null) return "g";
        String lower = name.toLowerCase();
        if (lower.contains("kcal")) return "kcal";
        if (lower.contains("mg")) return "mg";
        return "g";
    }

    private String formatLabel(String key) {
        String cleaned = key.replace("_100g", "").replace("_", " ");
        return Character.toUpperCase(cleaned.charAt(0)) + cleaned.substring(1);
    }
}
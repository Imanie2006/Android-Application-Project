package com.example.u_taste.api;

import android.util.Log;

import com.example.u_taste.model.NutritionFact;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Fetches nutrition information from OpenFoodFacts using the scanned barcode.
 * Produces a list of NutritionFact objects following the Room model.
 */
public class OpenFoodFactsApi {

    public interface Callback {
        void onSuccess(List<NutritionFact> facts, String productName);
        void onError(String errorMessage);
    }

    private static final String TAG = "OpenFoodFactsApi";

    /**
     * Fetches JSON product info based on barcode.
     */
    public static void fetchProduct(String barcode, Callback callback) {
        new Thread(() -> {
            try {
                URL url = new URL("https://world.openfoodfacts.org/api/v0/product/" + barcode + ".json");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );

                StringBuilder json = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    json.append(line);
                }

                reader.close();

                JSONObject root = new JSONObject(json.toString());

                if (root.optInt("status") != 1) {
                    callback.onError("Product not found on OpenFoodFacts.");
                    return;
                }

                JSONObject product = root.getJSONObject("product");
                JSONObject nutriments = product.optJSONObject("nutriments");

                if (nutriments == null) {
                    callback.onError("No nutrition data available.");
                    return;
                }

                String productName = product.optString("product_name", "Unknown product");

                List<NutritionFact> facts = extractNutritionFacts(nutriments, productName);

                callback.onSuccess(facts, productName);

            } catch (Exception e) {
                Log.e(TAG, "Error fetching nutrition data", e);
                callback.onError("API error: " + e.getMessage());
            }
        }).start();
    }

    /**
     * Extracts nutrition facts that the project requires (Deliverable 3).
     */
    private static List<NutritionFact> extractNutritionFacts(JSONObject nutriments, String productName) {
        List<NutritionFact> list = new ArrayList<>();

        try {
            addFact(list, nutriments, "energy-kcal_100g", "kcal", productName);
            addFact(list, nutriments, "carbohydrates_100g", "g", productName);
            addFact(list, nutriments, "fat_100g", "g", productName);
            addFact(list, nutriments, "proteins_100g", "g", productName);
            addFact(list, nutriments, "salt_100g", "g", productName);
            addFact(list, nutriments, "fiber_100g", "g", productName);

        } catch (Exception ignored) {}

        return list;
    }

    /**
     * Helper to build NutritionFact objects safely.
     */
    private static void addFact(List<NutritionFact> list,
                                JSONObject nutriments,
                                String key,
                                String defaultUnit,
                                String productName) throws JSONException {

        if (!nutriments.has(key)) return;

        NutritionFact fact = new NutritionFact();
        fact.name = key;
        fact.value = nutriments.optDouble(key, 0);
        fact.unit = defaultUnit;
        fact.productName = productName;


        switch (key) {
            case "energy-kcal_100g":
                fact.energyKcal = fact.value;
                break;
            case "fat_100g":
                fact.fat = fact.value;
                break;
            case "carbohydrates_100g":
                fact.carbohydrates = fact.value;
                break;
            case "proteins_100g":
                fact.proteins = fact.value;
                break;
            case "salt_100g":

                break;
            case "fiber_100g":

                break;
        }

        list.add(fact);
    }
}

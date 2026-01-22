package com.example.u_taste;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ListView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import com.example.u_taste.adapters.WaiterRecipeListAdapter;
import com.example.u_taste.dao.RecipeDao;
import com.example.u_taste.model.Recipe;
import com.example.u_taste.repository.NutritionRepository;

import java.util.List;
import java.util.concurrent.Executors;

public class WaiterRecipeListActivity extends BaseActivity {

    private ListView lvRecipes;
    private EditText etSearch;

    private RecipeDao recipeDao;
    private NutritionRepository nutritionRepo;

    // ⭐ NEW: Activity Result launcher to handle refresh after recording sale
    private ActivityResultLauncher<Intent> saleLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waiter_recipe_list);

        lvRecipes = findViewById(R.id.lvRecipes);
        etSearch = findViewById(R.id.etSearch);

        recipeDao = AppDatabase.getDatabase(this).recipeDao();
        nutritionRepo = new NutritionRepository(this);

        // -----------------------------
        // ⭐ LISTENS FOR SALE RESULT
        // -----------------------------
        saleLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK &&
                            result.getData() != null &&
                            result.getData().getBooleanExtra("updated", false)) {

                        // ⭐ REFRESH LIST INSTANTLY
                        loadRecipes(etSearch.getText().toString());
                    }
                }
        );

        // Initial load
        loadRecipes("");

        // Live search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadRecipes(s.toString());
            }
        });

        // Clicks on recipes
        lvRecipes.setOnItemClickListener((parent, view, position, id) -> {
            RecipeListItem item = (RecipeListItem) parent.getItemAtPosition(position);
            showRecipeOptions(item);
        });
    }

    /** Show options dialog */
    private void showRecipeOptions(RecipeListItem item) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(item.name);

        String[] options = {
                "See Recipe Details",
                "Record a Sale"
        };

        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                openRecipeDetails(item.id);
            } else if (which == 1) {
                openRecordSale(item);
            }
        });

        builder.show();
    }

    /** Open read-only recipe details */
    private void openRecipeDetails(long recipeId) {
        Intent i = new Intent(this, RecipeDetailActivity.class);
        i.putExtra("recipe_id", recipeId);
        i.putExtra("readonly", true);   // waiter cannot edit
        startActivity(i);
    }

    /** Open the sale screen */
    private void openRecordSale(RecipeListItem item) {
        Intent i = new Intent(this, WaiterAddSaleActivity.class);
        i.putExtra("recipeId", item.id);
        i.putExtra("recipeName", item.name);

        // ⭐ IMPORTANT: USE THE LAUNCHER
        saleLauncher.launch(i);
    }

    /** Load recipes & enrich calories + avg rating */
    private void loadRecipes(String search) {
        Executors.newSingleThreadExecutor().execute(() -> {

            List<Recipe> results =
                    (search == null || search.isEmpty())
                            ? recipeDao.getAll()
                            : recipeDao.search(search);

            List<RecipeListItem> enriched =
                    RecipeListItem.from(results, nutritionRepo, this);

            runOnUiThread(() -> {
                WaiterRecipeListAdapter adapter =
                        new WaiterRecipeListAdapter(this, enriched);
                lvRecipes.setAdapter(adapter);
            });
        });
    }
}

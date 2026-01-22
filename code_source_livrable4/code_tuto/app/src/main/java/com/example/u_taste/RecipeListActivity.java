package com.example.u_taste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.example.u_taste.adapters.RecipeListAdapter;
import com.example.u_taste.model.Recipe;
import com.example.u_taste.repository.NutritionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class RecipeListActivity extends BaseActivity {

    private AppDatabase db;
    private ListView lvRecipes;
    private Button btnAddRecipe;

    // determines if editing is allowed
    private boolean isReadOnly = false;

    private List<RecipeListItem> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list);

        db = AppDatabase.getDatabase(this);
        lvRecipes = findViewById(R.id.lvRecipes);
        btnAddRecipe = findViewById(R.id.btnAddRecipe);

        isReadOnly = getIntent().getBooleanExtra("readonly", false);

        if (isReadOnly) {
            btnAddRecipe.setVisibility(Button.GONE);
        } else {
            btnAddRecipe.setOnClickListener(v -> {
                Intent intent = new Intent(this, AddRecipeActivity.class);
                startActivity(intent);
            });
        }

        lvRecipes.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= items.size()) {
                Toast.makeText(this, "No recipe selected", Toast.LENGTH_SHORT).show();
                return;
            }

            RecipeListItem selected = items.get(position);

            Intent intent = new Intent(this, RecipeDetailActivity.class);
            intent.putExtra("recipe_id", selected.id);
            intent.putExtra("readonly", isReadOnly);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecipes();
    }

    private void loadRecipes() {
        Executors.newSingleThreadExecutor().execute(() -> {

            List<Recipe> recipes = db.recipeDao().getAllRecipes();
            items.clear();

            if (recipes != null) {
                NutritionRepository repo = new NutritionRepository(this);
                items.addAll(RecipeListItem.from(recipes, repo, this));
            }

            runOnUiThread(() -> {
                if (items.isEmpty()) {
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            new String[]{"No recipes yet."}
                    );
                    lvRecipes.setAdapter(adapter);
                    return;
                }

                // ⭐ Use your custom adapter that shows NAME + RATING
                RecipeListAdapter adapter = new RecipeListAdapter(this, items);
                lvRecipes.setAdapter(adapter);
            });
        });
    }
}

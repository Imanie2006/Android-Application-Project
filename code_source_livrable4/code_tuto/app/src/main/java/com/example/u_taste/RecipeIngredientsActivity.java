package com.example.u_taste;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.u_taste.model.Ingredient;
import com.example.u_taste.model.RecipeIngredient;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class RecipeIngredientsActivity extends BaseActivity {

    private AppDatabase db;
    private ListView lvRecipeIngredients;
    private TextView tvNoIngredient;
    private Button btnAddIngredient;
    private long recipeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_ingredients);

        db = AppDatabase.getDatabase(this);

        lvRecipeIngredients = findViewById(R.id.lvRecipeIngredients);
        tvNoIngredient = findViewById(R.id.tvNoIngredient);
        btnAddIngredient = findViewById(R.id.btnAddIngredient);

        // Get recipe ID
        recipeId = getIntent().getLongExtra("recipe_id", -1);
        if (recipeId == -1) {
            Toast.makeText(this, "Recipe not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnAddIngredient.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddIngredientActivity.class);
            intent.putExtra("recipe_id", recipeId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecipeIngredients();
    }

    private void loadRecipeIngredients() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<RecipeIngredient> recipeIngredients = db.recipeIngredientDao().getByRecipeId(recipeId);

            runOnUiThread(() -> {
                if (recipeIngredients == null || recipeIngredients.isEmpty()) {
                    tvNoIngredient.setVisibility(View.VISIBLE);
                    lvRecipeIngredients.setVisibility(View.GONE);
                    return;
                }

                tvNoIngredient.setVisibility(View.GONE);
                lvRecipeIngredients.setVisibility(View.VISIBLE);

                List<String> rows = new ArrayList<>();

                for (RecipeIngredient ri : recipeIngredients) {
                    Ingredient ingredient = db.ingredientDao().getById(ri.getIngredientId());
                    if (ingredient != null) {
                        rows.add(ingredient.getName() + " - " + ri.getPercentUsed() + "%");
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        rows
                );
                lvRecipeIngredients.setAdapter(adapter);

                lvRecipeIngredients.setOnItemLongClickListener((parent, view, position, id) -> {
                    RecipeIngredient selected = recipeIngredients.get(position);
                    showDeleteDialog(selected);
                    return true;
                });
            });
        });
    }

    /** Deletes an ingredient from the recipe */
    private void showDeleteDialog(RecipeIngredient recipeIngredient) {
        new AlertDialog.Builder(this)
                .setTitle("Remove ingredient")
                .setMessage("Do you really want to remove this ingredient from the recipe?")
                .setPositiveButton("Yes", (dialog, which) -> Executors.newSingleThreadExecutor().execute(() -> {
                    db.recipeIngredientDao().delete(recipeIngredient);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Ingredient removed", Toast.LENGTH_SHORT).show();
                        loadRecipeIngredients();
                    });
                }))
                .setNegativeButton("No", null)
                .show();
    }
}

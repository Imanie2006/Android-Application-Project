package com.example.u_taste;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.dao.RecipeIngredientDao;
import com.example.u_taste.model.Ingredient;
import com.example.u_taste.model.Recipe;
import com.example.u_taste.model.RecipeIngredient;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.ArrayList;

public class EditRecipeActivity extends BaseActivity {

    private AppDatabase db;
    private IngredientDao ingredientDao;
    private RecipeIngredientDao recipeIngredientDao;

    private EditText etName, etDescription;
    private ListView lvIngredients;
    private Button btnSave, btnDeleteRecipe;

    private long recipeId;
    private Recipe recipe;

    private List<RecipeIngredient> recipeIngredients = new ArrayList<>();
    private List<Ingredient> ingredientObjects = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_recipe);

        db = AppDatabase.getDatabase(this);
        ingredientDao = db.ingredientDao();
        recipeIngredientDao = db.recipeIngredientDao();

        etName = findViewById(R.id.etRecipeName);
        etDescription = findViewById(R.id.etRecipeDescription);
        lvIngredients = findViewById(R.id.lvIngredients);
        btnSave = findViewById(R.id.btnSaveRecipe);
        btnDeleteRecipe = findViewById(R.id.btnDeleteRecipe);

        recipeId = getIntent().getLongExtra("recipe_id", -1);
        if (recipeId <= 0) {
            Toast.makeText(this, "Recipe not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadRecipeAndIngredients();

        btnSave.setOnClickListener(v -> saveRecipe());
        btnDeleteRecipe.setOnClickListener(v -> deleteRecipe());
    }

    private void loadRecipeAndIngredients() {
        Executors.newSingleThreadExecutor().execute(() -> {

            recipe = db.recipeDao().getRecipeById(recipeId);

            recipeIngredients = recipeIngredientDao.getByRecipeId(recipeId);

            ingredientObjects.clear();
            for (RecipeIngredient ri : recipeIngredients) {
                Ingredient ing = ingredientDao.getById(ri.getIngredientId());
                if (ing != null) {
                    ingredientObjects.add(ing);
                }
            }

            runOnUiThread(() -> {

                if (recipe != null) {
                    etName.setText(recipe.getName());
                    etDescription.setText(recipe.getDescription());
                }

                List<String> list = new ArrayList<>();
                for (int i = 0; i < recipeIngredients.size(); i++) {

                    Ingredient ing = ingredientObjects.get(i);
                    RecipeIngredient ri = recipeIngredients.get(i);

                    list.add(
                            ing.getName() + " – " +
                                    ri.getPercentUsed() + "% – " +
                                    ri.getGramsUsed() + " g"
                    );
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        list
                );

                lvIngredients.setAdapter(adapter);

                lvIngredients.setOnItemClickListener((parent, view, pos, id) ->
                        editIngredientUsage(recipeIngredients.get(pos), ingredientObjects.get(pos)));

                lvIngredients.setOnItemLongClickListener((p, v, pos, id) -> {
                    deleteRecipeIngredient(recipeIngredients.get(pos));
                    return true;
                });
            });
        });
    }

    private void editIngredientUsage(RecipeIngredient ri, Ingredient ing) {

        EditText etPercent = new EditText(this);
        etPercent.setHint("Percent used");
        etPercent.setText(String.valueOf(ri.getPercentUsed()));

        EditText etGrams = new EditText(this);
        etGrams.setHint("Grams used");
        etGrams.setText(String.valueOf(ri.getGramsUsed()));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);
        layout.addView(etPercent);
        layout.addView(etGrams);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Edit " + ing.getName())
                .setView(layout)
                .setPositiveButton("Save", (d, w) ->
                        Executors.newSingleThreadExecutor().execute(() -> {

                            ri.setPercentUsed(Double.parseDouble(etPercent.getText().toString()));
                            ri.setGramsUsed(Double.parseDouble(etGrams.getText().toString()));

                            recipeIngredientDao.update(ri);

                            runOnUiThread(() -> {
                                Toast.makeText(this, "Ingredient updated", Toast.LENGTH_SHORT).show();
                                loadRecipeAndIngredients();
                            });
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteRecipeIngredient(RecipeIngredient ri) {
        Executors.newSingleThreadExecutor().execute(() -> {
            recipeIngredientDao.delete(ri);
            runOnUiThread(() -> {
                Toast.makeText(this, "Ingredient removed from recipe", Toast.LENGTH_SHORT).show();
                loadRecipeAndIngredients();
            });
        });
    }

    private void saveRecipe() {
        Executors.newSingleThreadExecutor().execute(() -> {

            recipe.setName(etName.getText().toString().trim());
            recipe.setDescription(etDescription.getText().toString().trim());

            db.recipeDao().update(recipe);

            runOnUiThread(() -> {
                Toast.makeText(this, "Recipe updated", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private void deleteRecipe() {
        Executors.newSingleThreadExecutor().execute(() -> {

            db.recipeDao().delete(recipe);

            runOnUiThread(() -> {
                Toast.makeText(this, "Recipe deleted", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}

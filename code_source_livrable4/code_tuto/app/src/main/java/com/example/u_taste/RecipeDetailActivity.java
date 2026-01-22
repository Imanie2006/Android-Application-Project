package com.example.u_taste;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.dao.RecipeIngredientDao;
import com.example.u_taste.model.Ingredient;
import com.example.u_taste.model.Recipe;
import com.example.u_taste.model.RecipeIngredient;
import com.example.u_taste.repository.NutritionRepository;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class RecipeDetailActivity extends BaseActivity {

    private AppDatabase db;
    private NutritionRepository nutritionRepo;

    private IngredientDao ingredientDao;
    private RecipeIngredientDao recipeIngredientDao;

    private TextView tvRecipeTitle, tvNoIngredient, tvNoPicture, tvNutritionData;
    private LinearLayout layoutIngredientsContainer;
    private Button btnAddIngredient, btnDeleteRecipe, btnEditRecipe, btnManageImage;
    private ImageView imgRecipe;

    private long recipeId;
    private Recipe recipe;

    private List<RecipeIngredient> recipeIngredients = new ArrayList<>();
    private List<Ingredient> products = new ArrayList<>();

    private boolean isReadOnly = false;

    private ActivityResultLauncher<String> galleryPicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        db = AppDatabase.getDatabase(this);
        nutritionRepo = new NutritionRepository(this);

        ingredientDao = db.ingredientDao();
        recipeIngredientDao = db.recipeIngredientDao();

        tvRecipeTitle = findViewById(R.id.tvRecipeTitle);
        tvNoIngredient = findViewById(R.id.tvNoIngredient);
        tvNoPicture = findViewById(R.id.tvNoPicture);
        tvNutritionData = findViewById(R.id.tvNutritionData);

        layoutIngredientsContainer = findViewById(R.id.layoutIngredientsContainer);

        btnAddIngredient = findViewById(R.id.btnAddIngredient);
        btnEditRecipe = findViewById(R.id.btnEditRecipe);
        btnDeleteRecipe = findViewById(R.id.btnDeleteRecipe);
        btnManageImage = findViewById(R.id.btnManageImage);

        imgRecipe = findViewById(R.id.imgRecipe);

        isReadOnly = getIntent().getBooleanExtra("readonly", false);

        galleryPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && !isReadOnly) {
                        saveImageToInternalStorage(uri);
                    }
                }
        );

        recipeId = getIntent().getLongExtra("recipe_id", -1);
        if (recipeId <= 0) {
            Toast.makeText(this, "Error: No recipe selected.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            recipe = db.recipeDao().getRecipeById(recipeId);

            runOnUiThread(() -> {
                tvRecipeTitle.setText(recipe.getName());
                showRecipeImage();

                if (isReadOnly) {
                    btnAddIngredient.setVisibility(View.GONE);
                    btnEditRecipe.setVisibility(View.GONE);
                    btnDeleteRecipe.setVisibility(View.GONE);
                    btnManageImage.setVisibility(View.GONE);
                } else {
                    btnAddIngredient.setOnClickListener(v -> addIngredient());
                    btnEditRecipe.setOnClickListener(v -> openEditRecipeDialog());
                    btnDeleteRecipe.setOnClickListener(v -> deleteRecipe());
                    btnManageImage.setOnClickListener(v -> chooseImage());
                }

                loadIngredients();
                loadTotalNutrition();
            });
        });
    }

    // ================= IMAGE HANDLING =================

    private void chooseImage() {
        if (!isReadOnly) galleryPicker.launch("image/*");
    }

    private void saveImageToInternalStorage(Uri uri) {
        try {
            InputStream input = getContentResolver().openInputStream(uri);
            if (input == null) return;

            File dir = new File(getFilesDir(), "recipe_images");
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, "recipe_" + recipeId + ".png");

            FileOutputStream output = new FileOutputStream(file);
            byte[] buffer = new byte[4096];
            int bytes;
            while ((bytes = input.read(buffer)) > 0) {
                output.write(buffer, 0, bytes);
            }

            output.close();
            input.close();

            recipe.setImageUri(file.getAbsolutePath());
            Executors.newSingleThreadExecutor().execute(() -> db.recipeDao().update(recipe));

            showRecipeImage();
            Toast.makeText(this, "Image saved", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRecipeImage() {
        if (recipe == null) return;

        String path = recipe.getImageUri();
        if (path == null || path.isEmpty()) {
            imgRecipe.setVisibility(View.GONE);
            tvNoPicture.setVisibility(View.VISIBLE);
            return;
        }

        File file = new File(path);
        if (!file.exists()) {
            imgRecipe.setVisibility(View.GONE);
            tvNoPicture.setVisibility(View.VISIBLE);
            return;
        }

        Bitmap bitmap = BitmapFactory.decodeFile(path);

        if (bitmap != null) {
            imgRecipe.setVisibility(View.VISIBLE);
            tvNoPicture.setVisibility(View.GONE);
            imgRecipe.setImageBitmap(bitmap);
        } else {
            imgRecipe.setVisibility(View.GONE);
            tvNoPicture.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadIngredients();
        loadTotalNutrition();
        showRecipeImage();
    }

    // ================= INGREDIENT LIST (CLICKABLE, EXPANDING) =================

    private void loadIngredients() {
        Executors.newSingleThreadExecutor().execute(() -> {

            List<RecipeIngredient> dbIngredients = recipeIngredientDao.getByRecipeId(recipeId);

            List<RecipeIngredient> cleanedRecipeIngredients = new ArrayList<>();
            List<Ingredient> cleanedProducts = new ArrayList<>();

            for (RecipeIngredient ri : dbIngredients) {
                Ingredient ing = ingredientDao.getById(ri.getIngredientId());
                if (ing != null) {
                    cleanedRecipeIngredients.add(ri);
                    cleanedProducts.add(ing);
                }
            }

            recipeIngredients = cleanedRecipeIngredients;
            products = cleanedProducts;

            runOnUiThread(() -> {

                layoutIngredientsContainer.removeAllViews();

                if (recipeIngredients.isEmpty()) {
                    tvNoIngredient.setVisibility(View.VISIBLE);
                    return;
                }

                tvNoIngredient.setVisibility(View.GONE);

                for (int i = 0; i < recipeIngredients.size(); i++) {

                    Ingredient ing = products.get(i);
                    RecipeIngredient ri = recipeIngredients.get(i);

                    double grams = ri.getGramsUsed();
                    double percent = ri.getPercentUsed();

                    // Create a clickable ingredient row
                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.VERTICAL);
                    row.setPadding(8, 12, 8, 12);

                    TextView tv = new TextView(this);
                    tv.setTextColor(getColor(R.color.red_background));
                    tv.setTextSize(16);

                    // Build string
                    StringBuilder txt = new StringBuilder();
                    txt.append("• ").append(ing.getName()).append("\n");
                    txt.append("   ").append(String.format("%.1f g", grams));
                    if (percent > 0) txt.append(" • ").append(String.format("%.1f%%", percent));

                    tv.setText(txt.toString());

                    row.addView(tv);
                    layoutIngredientsContainer.addView(row);

                    int index = i;
                    if (!isReadOnly) {
                        row.setOnClickListener(v -> showIngredientOptions(
                                recipeIngredients.get(index),
                                products.get(index)
                        ));
                    }
                }
            });
        });
    }

    // ================= INGREDIENT ACTIONS =================

    private void showIngredientOptions(RecipeIngredient ri, Ingredient prod) {
        if (isReadOnly) return;

        String[] options = {"Edit", "Remove"};
        new AlertDialog.Builder(this)
                .setTitle(prod.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) editIngredientUsage(ri, prod);
                    else removeIngredientFromRecipe(ri);
                })
                .show();
    }

    private void editIngredientUsage(RecipeIngredient ri, Ingredient ing) {

        EditText etPercent = new EditText(this);
        etPercent.setHint("Percent used");
        etPercent.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etPercent.setText(String.valueOf(ri.getPercentUsed()));

        EditText etGrams = new EditText(this);
        etGrams.setHint("Grams used");
        etGrams.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etGrams.setText(String.valueOf(ri.getGramsUsed()));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);
        layout.addView(etPercent);
        layout.addView(etGrams);

        new AlertDialog.Builder(this)
                .setTitle("Edit " + ing.getName())
                .setView(layout)
                .setPositiveButton("Save", (d, w) ->
                        Executors.newSingleThreadExecutor().execute(() -> {

                            ri.setPercentUsed(
                                    Double.parseDouble(etPercent.getText().toString())
                            );

                            ri.setGramsUsed(
                                    Double.parseDouble(etGrams.getText().toString())
                            );

                            recipeIngredientDao.update(ri);

                            runOnUiThread(() -> {
                                Toast.makeText(this, "Ingredient updated", Toast.LENGTH_SHORT).show();
                                loadIngredients();
                                loadTotalNutrition();
                            });
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void removeIngredientFromRecipe(RecipeIngredient ri) {
        Executors.newSingleThreadExecutor().execute(() -> {

            recipeIngredientDao.delete(ri);

            runOnUiThread(() -> {
                Toast.makeText(this, "Ingredient removed", Toast.LENGTH_SHORT).show();
                loadIngredients();
                loadTotalNutrition();
            });
        });
    }

    // ================= NUTRITION =================

    private void loadTotalNutrition() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<String> summary = nutritionRepo.getReadableNutritionSummary(recipeId);

            runOnUiThread(() -> {
                if (summary == null || summary.isEmpty()) {
                    tvNutritionData.setText("No nutrition data available.");
                    return;
                }

                StringBuilder b = new StringBuilder();
                b.append("Nutrition Summary:\n\n");

                for (String line : summary) {
                    b.append("• ").append(line).append("\n");
                }

                tvNutritionData.setText(b.toString());
            });
        });
    }

    // ================= MISC =================

    private void deleteRecipe() {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.recipeDao().delete(recipe);
            runOnUiThread(this::finish);
        });
    }

    private void addIngredient() {
        Intent i = new Intent(this, AddIngredientActivity.class);
        i.putExtra("recipeId", recipeId);
        startActivity(i);
    }

    private void openEditRecipeDialog() {
        EditText etName = new EditText(this);
        etName.setText(recipe.getName());

        EditText etDesc = new EditText(this);
        etDesc.setText(recipe.getDescription());

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);
        layout.addView(etName);
        layout.addView(etDesc);

        new AlertDialog.Builder(this)
                .setTitle("Edit Recipe")
                .setView(layout)
                .setPositiveButton("Save", (d, w) ->
                        Executors.newSingleThreadExecutor().execute(() -> {

                            recipe.setName(etName.getText().toString());
                            recipe.setDescription(etDesc.getText().toString());

                            db.recipeDao().update(recipe);

                            runOnUiThread(() ->
                                    tvRecipeTitle.setText(recipe.getName())
                            );
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }
}

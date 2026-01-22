package com.example.u_taste;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.u_taste.api.OpenFoodFactsApi;
import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.dao.NutritionFactDao;
import com.example.u_taste.dao.RecipeIngredientDao;
import com.example.u_taste.model.Ingredient;
import com.example.u_taste.model.NutritionFact;
import com.example.u_taste.model.RecipeIngredient;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Allows the chef to add ingredients to a recipe:
 * - Scan barcode (portrait scanner)
 * - Fetch nutrition from OpenFoodFacts
 * - Save Ingredient + NutritionFact + RecipeIngredient in DB
 */
public class AddIngredientActivity extends BaseActivity {

    private static final int CAMERA_PERMISSION_REQUEST = 2001;
    private static final int REQUEST_CODE_SCAN = 3001;

    private EditText etIngredientName;
    private EditText etQuantityPercent;
    private EditText etQuantityGrams;

    private Button btnScanIngredient;
    private Button btnAddIngredient;
    private Button btnDone;

    private IngredientDao ingredientDao;
    private NutritionFactDao nutritionFactDao;
    private RecipeIngredientDao recipeIngredientDao;

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();

    // Current recipe
    private long recipeId = -1;

    // Info from last scan
    private String lastScannedBarcode = null;
    private List<NutritionFact> lastScannedFacts = null;
    private String lastProductName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_ingredient);

        recipeId = getIntent().getLongExtra("recipeId", -1);
        if (recipeId == -1) {
            Toast.makeText(this, "Missing recipeId", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        etIngredientName = findViewById(R.id.etIngredientName);
        etQuantityPercent = findViewById(R.id.etQuantityPercent);
        etQuantityGrams = findViewById(R.id.etQuantityGrams);

        btnScanIngredient = findViewById(R.id.btnScanIngredient);
        btnAddIngredient = findViewById(R.id.btnAddIngredient);
        btnDone = findViewById(R.id.btnDone);

        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
        ingredientDao = db.ingredientDao();
        nutritionFactDao = db.nutritionFactDao();
        recipeIngredientDao = db.recipeIngredientDao();

        // Camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST
            );
        }

        btnScanIngredient.setOnClickListener(v -> startBarcodeScanner());
        btnAddIngredient.setOnClickListener(v -> saveIngredientToDatabase());
        btnDone.setOnClickListener(v -> finish());
    }


    // BARCODE SCAN (using our custom CaptureActivityPortrait)
    private void startBarcodeScanner() {
        Intent intent = new Intent(this, CaptureActivityPortrait.class);
        startActivityForResult(intent, REQUEST_CODE_SCAN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_SCAN) {
            if (resultCode == RESULT_OK && data != null) {
                String scannedBarcode = data.getStringExtra("barcode");

                if (scannedBarcode != null && !scannedBarcode.isEmpty()) {
                    lastScannedBarcode = scannedBarcode;
                    Toast.makeText(this, "Barcode: " + scannedBarcode, Toast.LENGTH_SHORT).show();
                    fetchNutritionFromBarcode(scannedBarcode);
                } else {
                    Toast.makeText(this, "No barcode detected", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void fetchNutritionFromBarcode(String barcode) {
        OpenFoodFactsApi.fetchProduct(barcode, new OpenFoodFactsApi.Callback() {
            @Override
            public void onSuccess(List<NutritionFact> facts, String productName) {
                lastScannedFacts = facts;
                lastProductName = productName;

                runOnUiThread(() -> {
                    if (productName != null && !productName.trim().isEmpty()) {
                        etIngredientName.setText(productName);
                    } else {
                        etIngredientName.setText("");
                        Toast.makeText(
                                AddIngredientActivity.this,
                                "Product found but no readable name",
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    if (facts == null || facts.isEmpty()) {
                        Toast.makeText(
                                AddIngredientActivity.this,
                                "No nutrition facts available for this product",
                                Toast.LENGTH_LONG
                        ).show();
                    } else {
                        Toast.makeText(
                                AddIngredientActivity.this,
                                "Nutrition facts loaded from OpenFoodFacts",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() ->
                        Toast.makeText(
                                AddIngredientActivity.this,
                                "OpenFoodFacts: " + errorMessage,
                                Toast.LENGTH_LONG
                        ).show()
                );
            }
        });
    }

    // ----------------------------------------------------
    // SAVE INGREDIENT + NUTRITION + LINK TO RECIPE
    // ----------------------------------------------------
    private void saveIngredientToDatabase() {
        String name = etIngredientName.getText().toString().trim();
        String gramsStr = etQuantityGrams.getText().toString().trim();
        String percentStr = etQuantityPercent.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etIngredientName.setError("Name required");
            etIngredientName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(gramsStr)) {
            etQuantityGrams.setError("Grams required");
            etQuantityGrams.requestFocus();
            return;
        }

        double gramsUsed;
        try {
            gramsUsed = Double.parseDouble(gramsStr);
        } catch (NumberFormatException e) {
            etQuantityGrams.setError("Invalid number");
            etQuantityGrams.requestFocus();
            return;
        }

        double percentUsed = 0.0;
        if (!TextUtils.isEmpty(percentStr)) {
            try {
                percentUsed = Double.parseDouble(percentStr);
            } catch (NumberFormatException e) {
                etQuantityPercent.setError("Invalid percent");
                etQuantityPercent.requestFocus();
                return;
            }
        }

        final double gramsUsedFinal = gramsUsed;
        final double percentUsedFinal = percentUsed;
        final String nameFinal = name;
        final String barcodeFinal = lastScannedBarcode; // can be null

        dbExecutor.execute(() -> {

            // 1) Find or create Ingredient PRODUCT
            Ingredient ingredient = null;

            if (barcodeFinal != null) {
                ingredient = ingredientDao.getByBarcode(barcodeFinal);
            }

            if (ingredient == null) {
                ingredient = new Ingredient();
                ingredient.setName(nameFinal);
                ingredient.setBarcode(barcodeFinal);
                ingredient.setGramsPerPackage(gramsUsedFinal);

                long newId = ingredientDao.insert(ingredient);
                ingredient.setId(newId);
            }

            // 2) Save nutrition facts (if we got some from OpenFoodFacts)
            if (lastScannedFacts != null && !lastScannedFacts.isEmpty()) {
                // Make sure the ingredient ID is set on each fact
                for (NutritionFact nf : lastScannedFacts) {
                    nf.ingredientId = ingredient.getId();
                }

                // Clear existing and upsert all new ones
                nutritionFactDao.deleteByIngredientId(ingredient.getId());
                nutritionFactDao.upsertAll(lastScannedFacts);
            }

            // 3) Link to recipe via RecipeIngredient
            RecipeIngredient ri = new RecipeIngredient(
                    recipeId,
                    ingredient.getId(),
                    gramsUsedFinal,
                    percentUsedFinal
            );

            recipeIngredientDao.insert(ri);

            // 4) Notify UI
            runOnUiThread(() -> {
                Toast.makeText(
                        AddIngredientActivity.this,
                        "Ingredient added to recipe",
                        Toast.LENGTH_SHORT
                ).show();

                etIngredientName.setText("");
                etQuantityGrams.setText("");
                etQuantityPercent.setText("");
            });
        });
    }

    // ----------------------------------------------------
    // PERMISSIONS
    // ----------------------------------------------------
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show();

            } else {
                Toast.makeText(
                        this,
                        "Camera permission is required to scan barcodes",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }
}

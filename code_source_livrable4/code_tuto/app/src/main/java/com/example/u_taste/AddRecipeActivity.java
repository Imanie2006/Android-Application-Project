package com.example.u_taste;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.u_taste.model.Recipe;

import java.util.concurrent.Executors;

public class AddRecipeActivity extends BaseActivity {

    private EditText etRecipeName, etRecipeDescription;
    private Button btnSaveRecipe, btnCancel;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        db = AppDatabase.getDatabase(this);

        etRecipeName = findViewById(R.id.etRecipeName);
        etRecipeDescription = findViewById(R.id.etRecipeDescription);
        btnSaveRecipe = findViewById(R.id.btnSaveRecipe);
        btnCancel = findViewById(R.id.btnCancel);

        //  Save recipe to database
        btnSaveRecipe.setOnClickListener(v -> {
            String name = etRecipeName.getText().toString().trim();
            String desc = etRecipeDescription.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter a recipe name", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                Recipe recipe = new Recipe(name, desc);
                db.recipeDao().insert(recipe);

                // UI feedback on the main thread
                runOnUiThread(() -> {
                    Toast.makeText(this, "Recipe added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });


        btnCancel.setOnClickListener(v -> finish());
    }
}

package com.example.u_taste;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.u_taste.model.RecipeNutrition;
import com.example.u_taste.repository.RecipeRepository;

public class RecipeNutritionSummaryActivity extends BaseActivity {

    private TextView tvCalories, tvCarbs, tvFat, tvProteins, tvSalt, tvFibers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_nutrition);

        long recipeId = getIntent().getLongExtra("recipeId", -1);

        tvCalories = findViewById(R.id.tvCalories);
        tvCarbs = findViewById(R.id.tvCarbs);
        tvFat = findViewById(R.id.tvFat);
        tvProteins = findViewById(R.id.tvProteins);
        tvSalt = findViewById(R.id.tvSalt);
        tvFibers = findViewById(R.id.tvFibers);

        // Compute totals
        RecipeRepository repo = new RecipeRepository(this);
        RecipeNutrition nutrition = repo.computeRecipeNutrition(recipeId);

        tvCalories.setText("Calories: " + nutrition.calories + " kcal");
        tvCarbs.setText("Carbs: " + nutrition.carbs + " g");
        tvFat.setText("Fat: " + nutrition.fat + " g");
        tvProteins.setText("Proteins: " + nutrition.proteins + " g");
        tvSalt.setText("Salt: " + nutrition.salt + " g");
        tvFibers.setText("Fibers: " + nutrition.fibers + " g");
    }
}

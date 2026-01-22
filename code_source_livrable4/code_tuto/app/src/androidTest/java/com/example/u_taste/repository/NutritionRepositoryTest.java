package com.example.u_taste.repository;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.u_taste.AppDatabase;
import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.dao.NutritionFactDao;
import com.example.u_taste.dao.RecipeIngredientDao;
import com.example.u_taste.model.Ingredient;
import com.example.u_taste.model.NutritionFact;
import com.example.u_taste.model.RecipeIngredient;
import com.example.u_taste.network.model.OffNutriments;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * FULL WORKING TEST for NutritionRepository.
 * This test verifies:
 *  - saving nutrition facts for an ingredient
 *  - computing totals for a recipe (gramsUsed / 100 scaling)
 *  - readable summary generation
 */
@RunWith(AndroidJUnit4.class)
public class NutritionRepositoryTest {

    private AppDatabase db;
    private NutritionRepository repo;
    private IngredientDao ingredientDao;
    private NutritionFactDao nutritionFactDao;
    private RecipeIngredientDao recipeIngredientDao;

    @Before
    public void setup() {
        Context context = ApplicationProvider.getApplicationContext();

        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();

        repo = new NutritionRepository(context);
        ingredientDao = db.ingredientDao();
        nutritionFactDao = db.nutritionFactDao();
        recipeIngredientDao = db.recipeIngredientDao();
    }

    @After
    public void tearDown() throws IOException {
        db.close();
    }

    @Test
    public void saveFactsForIngredient_savesCorrectly() {
        // Create ingredient
        Ingredient ing = new Ingredient("TestProd", "1234", 200);
        long ingId = ingredientDao.insert(ing);


        OffNutriments n = new OffNutriments();
        n.energy_kcal_100g = 500.0;
        n.fat_100g = 20.0;

        // Save
        repo.saveFactsForIngredient(ingId, n);

        List<NutritionFact> facts = nutritionFactDao.getByIngredientId(ingId);

        assertThat(facts.size(), is(2));
        assertThat(facts.get(0).name, anyOf(is("energy_kcal_100g"), is("fat_100g")));
    }

    @Test
    public void getTotalNutritionForRecipe_computesScaledCorrectly() {
        // Create product
        Ingredient ing = new Ingredient("Prod", "111", 500);
        long ingId = ingredientDao.insert(ing);

        // Add nutrition facts (100g basis)
        NutritionFact f1 = new NutritionFact();
        f1.ingredientId = ingId;
        f1.name = "energy_kcal_100g";
        f1.value = 400;
        f1.unit = "kcal";

        nutritionFactDao.upsert(f1);

        // Create recipe usage: 50g of this ingredient
        RecipeIngredient ri = new RecipeIngredient(
                1L,        // recipeId
                ingId,      // ingredientId
                50.0,       // gramsUsed
                0.0
        );
        recipeIngredientDao.insert(ri);

        Map<String, Double> totals = repo.getTotalNutritionForRecipe(1L);


        assertThat(totals.get("energy_kcal_100g"), is(200.0));
    }

    @Test
    public void getReadableNutritionSummary_returnsHumanText() {
        // Create product
        Ingredient ing = new Ingredient("Prod", "xyz", 500);
        long ingId = ingredientDao.insert(ing);

        // Add NutritionFact
        NutritionFact f = new NutritionFact();
        f.ingredientId = ingId;
        f.name = "fat_100g";
        f.value = 10;
        f.unit = "g";
        nutritionFactDao.upsert(f);


        recipeIngredientDao.insert(
                new RecipeIngredient(1, ingId, 100.0, 0)
        );

        List<String> lines = repo.getReadableNutritionSummary(1);

        assertThat(lines.get(0), containsString("Fat"));
        assertThat(lines.get(0), containsString("10.0"));
    }
}

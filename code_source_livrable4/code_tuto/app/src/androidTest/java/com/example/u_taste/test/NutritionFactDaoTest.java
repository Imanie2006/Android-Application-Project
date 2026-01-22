package com.example.u_taste.test;

import static org.junit.Assert.*;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.example.u_taste.AppDatabase;
import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.dao.NutritionFactDao;
import com.example.u_taste.model.Ingredient;
import com.example.u_taste.network.model.NutritionFact;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

public class NutritionFactDaoTest {

    private AppDatabase db;
    private NutritionFactDao factDao;
    private IngredientDao ingredientDao;
    private long ingredientId;

    @Before
    public void createDb() {
        db = Room.inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                AppDatabase.class
        ).allowMainThreadQueries().build();

        factDao = db.nutritionFactDao();
        ingredientDao = db.ingredientDao();

        // Insert ingredient first (because of foreign key constraint)
        Ingredient ing = new Ingredient("Test Ingredient", "12345", 100);
        ingredientId = ingredientDao.insert(ing);
    }

    @After
    public void closeDb() throws IOException {
        db.close();
    }

    @Test
    public void insertNutritionFact_success() {
        NutritionFact f = new NutritionFact();
        f.ingredientId = ingredientId;
        f.name = "energy_kcal_100g";
        f.value = 250.0;
        f.unit = "kcal";

        factDao.upsert(f);

        List<NutritionFact> list = factDao.getByIngredientId(ingredientId);
        assertEquals(1, list.size());
        assertEquals(250.0, list.get(0).value, 0.001);
    }

    @Test
    public void insertMultipleFacts_success() {
        NutritionFact f1 = new NutritionFact();
        f1.ingredientId = ingredientId;
        f1.name = "fat_100g";
        f1.value = 10;
        f1.unit = "g";

        NutritionFact f2 = new NutritionFact();
        f2.ingredientId = ingredientId;
        f2.name = "carbohydrates_100g";
        f2.value = 30;
        f2.unit = "g";

        factDao.upsertAll(List.of(f1, f2));

        List<NutritionFact> list = factDao.getByIngredientId(ingredientId);
        assertEquals(2, list.size());
    }

    @Test
    public void replaceExistingFact_updatesValue() {
        NutritionFact f = new NutritionFact();
        f.ingredientId = ingredientId;
        f.name = "fat_100g";
        f.value = 10;
        f.unit = "g";

        factDao.upsert(f);

        // Replace with new value
        f.value = 20;
        factDao.upsert(f);

        List<NutritionFact> list = factDao.getByIngredientId(ingredientId);
        assertEquals(1, list.size());
        assertEquals(20, list.get(0).value, 0.001);
    }

    @Test
    public void deleteAllFactsForIngredient_success() {
        NutritionFact f = new NutritionFact();
        f.ingredientId = ingredientId;
        f.name = "fiber_100g";
        f.value = 5;
        f.unit = "g";

        factDao.upsert(f);

        factDao.deleteByIngredientId(ingredientId);

        List<NutritionFact> list = factDao.getByIngredientId(ingredientId);
        assertTrue(list.isEmpty());
    }
}

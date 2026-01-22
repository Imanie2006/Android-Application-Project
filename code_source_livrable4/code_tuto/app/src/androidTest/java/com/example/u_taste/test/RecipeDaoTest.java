package com.example.u_taste.test;

import static org.junit.Assert.*;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.example.u_taste.AppDatabase;
import com.example.u_taste.dao.RecipeDao;
import com.example.u_taste.model.Recipe;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

/**
 * JUnit tests for RecipeDao.
 * Works with in-memory Room database.
 */
public class RecipeDaoTest {

    private AppDatabase db;
    private RecipeDao recipeDao;

    @Before
    public void setup() {
        db = Room.inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                AppDatabase.class
        ).allowMainThreadQueries().build();

        recipeDao = db.recipeDao();
    }

    @After
    public void cleanup() throws IOException {
        db.close();
    }

    @Test
    public void insertRecipe_success() {
        Recipe r = new Recipe("Pancakes", "Fluffy pancakes");
        long id = recipeDao.insert(r);

        Recipe fetched = recipeDao.getById(id);

        assertNotNull(fetched);
        assertEquals("Pancakes", fetched.getName());
    }

    @Test
    public void updateRecipe_changesPersisted() {
        Recipe r = new Recipe("Salad", "Fresh veggies");
        long id = recipeDao.insert(r);

        r.setId(id);
        r.setDescription("Updated description");

        recipeDao.update(r);

        Recipe updated = recipeDao.getById(id);
        assertEquals("Updated description", updated.getDescription());
    }

    @Test
    public void deleteRecipe_success() {
        Recipe r = new Recipe("Soup", "Hot soup");
        long id = recipeDao.insert(r);

        Recipe fetched = recipeDao.getById(id);
        assertNotNull(fetched);

        recipeDao.delete(fetched);

        Recipe afterDelete = recipeDao.getById(id);
        assertNull(afterDelete);
    }

    @Test
    public void getAll_sortedByName() {
        recipeDao.insert(new Recipe("Zebra Cake", ""));
        recipeDao.insert(new Recipe("Apple Pie", ""));
        recipeDao.insert(new Recipe("Brownies", ""));

        List<Recipe> list = recipeDao.getAll();

        assertEquals("Apple Pie", list.get(0).getName());
        assertEquals("Brownies", list.get(1).getName());
        assertEquals("Zebra Cake", list.get(2).getName());
    }

    @Test
    public void deleteAll_removesEverything() {
        recipeDao.insert(new Recipe("A", ""));
        recipeDao.insert(new Recipe("B", ""));

        recipeDao.deleteAll();

        List<Recipe> list = recipeDao.getAll();
        assertTrue(list.isEmpty());
    }

    @Test
    public void getById_returnsNullWhenMissing() {
        Recipe result = recipeDao.getById(9999);
        assertNull(result);
    }

    @Test
    public void multipleInsert_correctCount() {
        for (int i = 0; i < 5; i++) {
            recipeDao.insert(new Recipe("R" + i, ""));
        }

        List<Recipe> all = recipeDao.getAll();
        assertEquals(5, all.size());
    }
}

package com.example.u_taste.test;

import static org.junit.Assert.*;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.example.u_taste.AppDatabase;
import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.model.Ingredient;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

/**
 * Tests for IngredientDao — product-level ingredients (NOT recipe usage).
 */
public class IngredientDaoTest {

    private AppDatabase db;
    private IngredientDao ingredientDao;

    @Before
    public void createDb() {
        db = Room.inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                AppDatabase.class
        ).allowMainThreadQueries().build();

        ingredientDao = db.ingredientDao();
    }

    @After
    public void closeDb() throws IOException {
        db.close();
    }

    @Test
    public void insertIngredient_success() {
        Ingredient ing = new Ingredient("Rice", "12345", 100);
        long id = ingredientDao.insert(ing);

        Ingredient fetched = ingredientDao.getById(id);

        assertNotNull(fetched);
        assertEquals("Rice", fetched.getName());
        assertEquals("12345", fetched.getBarcode());
    }

    @Test
    public void insertAndReplace_sameBarcode_replaces() {
        Ingredient ing1 = new Ingredient("Apple", "999", 100);
        ingredientDao.insert(ing1);

        // Replace by inserting with same barcode
        Ingredient ing2 = new Ingredient("Green Apple", "999", 120);
        ingredientDao.insert(ing2);

        List<Ingredient> all = ingredientDao.getAll();

        assertEquals(1, all.size());
        assertEquals("Green Apple", all.get(0).getName());
    }

    @Test
    public void deleteIngredient_success() {
        Ingredient ing = new Ingredient("Pasta", "777", 500);
        long id = ingredientDao.insert(ing);

        Ingredient fetched = ingredientDao.getById(id);
        assertNotNull(fetched);

        ingredientDao.delete(fetched);

        Ingredient afterDelete = ingredientDao.getById(id);
        assertNull(afterDelete);
    }

    @Test
    public void deleteAll_clearsTable() {
        ingredientDao.insert(new Ingredient("A", "1", 100));
        ingredientDao.insert(new Ingredient("B", "2", 100));

        ingredientDao.deleteAll();

        List<Ingredient> all = ingredientDao.getAll();
        assertTrue(all.isEmpty());
    }

    @Test
    public void searchByName_returnsMatchingItems() {
        ingredientDao.insert(new Ingredient("Tomato Sauce", "12", 100));
        ingredientDao.insert(new Ingredient("Tomato Paste", "13", 100));
        ingredientDao.insert(new Ingredient("Chicken", "14", 100));

        List<Ingredient> result = ingredientDao.searchByName("Tomato");

        assertEquals(2, result.size());
    }

    @Test
    public void getByBarcode_returnsCorrectItem() {
        ingredientDao.insert(new Ingredient("Banana", "4242", 120));

        Ingredient found = ingredientDao.getByBarcode("4242");

        assertNotNull(found);
        assertEquals("Banana", found.getName());
    }

    @Test
    public void getAll_sortedByName() {
        ingredientDao.insert(new Ingredient("Zucchini", "1", 100));
        ingredientDao.insert(new Ingredient("Apple", "2", 100));
        ingredientDao.insert(new Ingredient("Mango", "3", 100));

        List<Ingredient> all = ingredientDao.getAll();

        assertEquals("Apple", all.get(0).getName());
        assertEquals("Mango", all.get(1).getName());
        assertEquals("Zucchini", all.get(2).getName());
    }
}

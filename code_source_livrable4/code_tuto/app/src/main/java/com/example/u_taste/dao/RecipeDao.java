package com.example.u_taste.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.u_taste.model.Recipe;

import java.util.List;

@Dao
public interface RecipeDao {

    @Insert
    long insert(Recipe recipe);

    @Update
    void update(Recipe recipe);

    @Delete
    void delete(Recipe recipe);

    // ORIGINAL METHODS
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    List<Recipe> getAllRecipes();

    @Query("SELECT * FROM recipes WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    List<Recipe> searchRecipes(String query);

    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    Recipe getRecipeById(long id);

    @Query("SELECT * FROM recipes ORDER BY name ASC")
    List<Recipe> getAllAlphabetical();

    // ⭐ NEW ALIASES (REQUIRED BY YOUR ACTIVITIES)

    // getAll() → alias for getAllRecipes()
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    List<Recipe> getAll();

    // search() → alias for searchRecipes()
    @Query("SELECT * FROM recipes WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    List<Recipe> search(String query);
}

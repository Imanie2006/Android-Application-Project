package com.example.u_taste.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.u_taste.model.RecipeIngredient;

import java.util.List;

@Dao
public interface RecipeIngredientDao {

    @Insert
    long insert(RecipeIngredient recipeIngredient);

    @Update
    void update(RecipeIngredient recipeIngredient);

    @Delete
    void delete(RecipeIngredient recipeIngredient);

    @Query("DELETE FROM recipe_ingredients WHERE recipeId = :recipeId")
    void deleteByRecipeId(long recipeId);

    @Query("SELECT * FROM recipe_ingredients WHERE recipeId = :recipeId")
    List<RecipeIngredient> getByRecipeId(long recipeId);
}

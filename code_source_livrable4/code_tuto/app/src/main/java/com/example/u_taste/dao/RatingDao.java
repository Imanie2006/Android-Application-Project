package com.example.u_taste.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.u_taste.model.Rating;

import java.util.List;

@Dao
public interface RatingDao {

    @Insert
    long insert(Rating rating);

    @Update
    void update(Rating rating);

    @Delete
    void delete(Rating rating);

    // For Waiter: check if he already rated
    @Query("SELECT * FROM ratings WHERE recipeId = :recipeId AND waiterUsername = :username LIMIT 1")
    Rating getRatingByWaiter(long recipeId, String username);

    // For recipe list: average stars
    @Query("SELECT AVG(stars) FROM ratings WHERE recipeId = :recipeId")
    Double getAverageRating(long recipeId);

    // For analytics
    @Query("SELECT COUNT(*) FROM ratings WHERE recipeId = :recipeId")
    int getRatingCount(long recipeId);

    // DELETE ratings for a recipe (cleanup)
    @Query("DELETE FROM ratings WHERE recipeId = :recipeId")
    void deleteRatingsForRecipe(long recipeId);

    // ✔ REQUIRED by RatingRepository — THIS FIXES YOUR ERROR
    @Query("SELECT * FROM ratings WHERE recipeId = :recipeId")
    List<Rating> getRatingsForRecipe(long recipeId);
}

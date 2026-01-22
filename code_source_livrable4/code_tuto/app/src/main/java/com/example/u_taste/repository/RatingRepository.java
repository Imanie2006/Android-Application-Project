package com.example.u_taste.repository;

import android.content.Context;

import com.example.u_taste.AppDatabase;
import com.example.u_taste.dao.RatingDao;
import com.example.u_taste.model.Rating;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository class to handle all rating-related data operations.
 * Acts as a clean abstraction layer between UI and Room database.
 */
public class RatingRepository {

    private final RatingDao ratingDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public RatingRepository(Context context) {
        this.ratingDao = AppDatabase.getDatabase(context).ratingDao();
    }

    /** Insert a rating asynchronously (safe for UI thread) */
    public void insertRating(Rating rating) {
        executor.execute(() -> ratingDao.insert(rating));
    }

    /** Get all ratings for a given recipe */
    public List<Rating> getRatingsForRecipe(long recipeId) {
        return ratingDao.getRatingsForRecipe(recipeId);
    }

    /**  Get average rating for a given recipe (0 if none) */
    public double getAverageRating(long recipeId) {
        Double avg = ratingDao.getAverageRating(recipeId);
        return (avg != null) ? avg : 0.0;
    }

    /**  Get total number of ratings for a given recipe */
    public int getRatingCount(long recipeId) {
        return ratingDao.getRatingCount(recipeId);
    }
}

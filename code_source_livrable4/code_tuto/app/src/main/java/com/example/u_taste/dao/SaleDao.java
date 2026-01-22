package com.example.u_taste.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.u_taste.model.Sale;
import com.example.u_taste.model.SalesSummary;

import java.util.List;

@Dao
public interface SaleDao {

    @Insert
    long insert(Sale sale);

    @Query("SELECT IFNULL(AVG(rating), 0) FROM sales WHERE recipeId = :recipeId")
    Float getAverageRating(long recipeId);

    @Query("SELECT COUNT(*) FROM sales WHERE recipeId = :recipeId")
    int getSaleCount(long recipeId);

    // 🔥 FIXED: correct field name is 'date'
    @Query("SELECT * FROM sales WHERE recipeId = :recipeId ORDER BY date DESC")
    List<Sale> getSalesForRecipe(long recipeId);

    // GLOBAL SUMMARY
    @Query("SELECT r.id AS recipeId, r.name AS recipeName, " +
            "COUNT(s.id) AS saleCount, " +
            "IFNULL(AVG(s.rating), 0) AS averageRating " +
            "FROM recipes r " +
            "LEFT JOIN sales s ON r.id = s.recipeId " +
            "GROUP BY r.id, r.name " +
            "ORDER BY saleCount DESC")
    List<SalesSummary> getSalesSummary();

    // PER-WAITER SUMMARY
    @Query("SELECT r.id AS recipeId, r.name AS recipeName, " +
            "COUNT(s.id) AS saleCount, " +
            "IFNULL(AVG(s.rating), 0) AS averageRating " +
            "FROM recipes r " +
            "LEFT JOIN sales s ON r.id = s.recipeId AND s.waiterUsername = :waiterUsername " +
            "GROUP BY r.id, r.name " +
            "ORDER BY saleCount DESC")
    List<SalesSummary> getSalesSummaryForWaiter(String waiterUsername);
}

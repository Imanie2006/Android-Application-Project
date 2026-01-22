package com.example.u_taste.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.u_taste.model.NutritionFact;

import java.util.List;

@Dao
public interface NutritionFactDao {

    /**
     * Return all facts linked to one ingredient
     */
    @Query("SELECT * FROM nutrition_facts WHERE ingredientId = :ingredientId")
    List<NutritionFact> getByIngredientId(long ingredientId);

    /** Insert or update one fact */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(NutritionFact fact);

    /** Insert or update multiple facts */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<NutritionFact> facts);

    /** Delete nutrition by ingredient */
    @Query("DELETE FROM nutrition_facts WHERE ingredientId = :ingredientId")
    void deleteByIngredientId(long ingredientId);
}

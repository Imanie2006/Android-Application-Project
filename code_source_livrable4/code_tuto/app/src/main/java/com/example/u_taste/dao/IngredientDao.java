package com.example.u_taste.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.u_taste.model.Ingredient;

import java.util.List;

@Dao
public interface IngredientDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Ingredient ingredient);

    @Update
    void update(Ingredient ingredient);

    @Delete
    void delete(Ingredient ingredient);

    @Query("DELETE FROM ingredients")
    void deleteAll();

    @Query("SELECT * FROM ingredients WHERE id = :id LIMIT 1")
    Ingredient getById(long id);

    @Query("SELECT * FROM ingredients ORDER BY name ASC")
    List<Ingredient> getAll();

    @Query("SELECT * FROM ingredients WHERE barcode = :barcode LIMIT 1")
    Ingredient getByBarcode(String barcode);

    @Query("SELECT * FROM ingredients WHERE name LIKE '%' || :query || '%'")
    List<Ingredient> searchByName(String query);
}

package com.example.u_taste.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ingredients")
public class IngredientEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String title;

    @NonNull
    public String barcode;

    public Integer baseWeightGrams;

    public String imageUrl;

    public long createdAt = System.currentTimeMillis();
}


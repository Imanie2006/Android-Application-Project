package com.example.u_taste.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ratings")
public class Rating {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long recipeId;

    public String waiterUsername;

    public int stars; // 1–5

    public Rating(long recipeId, String waiterUsername, int stars) {
        this.recipeId = recipeId;
        this.waiterUsername = waiterUsername;
        this.stars = stars;
    }

    public Rating() {}
}

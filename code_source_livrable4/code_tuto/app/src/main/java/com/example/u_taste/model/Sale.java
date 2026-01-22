package com.example.u_taste.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sales")
public class Sale {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "recipeId")
    public long recipeId;

    @ColumnInfo(name = "waiterUsername")
    public String waiterUsername;

    @ColumnInfo(name = "rating")
    public float rating;

    @ColumnInfo(name = "comment")
    public String comment;

    @ColumnInfo(name = "date")
    public String date;

    // Full constructor used when inserting a sale
    public Sale(long recipeId, String waiterUsername, float rating, String comment, String date) {
        this.recipeId = recipeId;
        this.waiterUsername = waiterUsername;
        this.rating = rating;
        this.comment = comment;
        this.date = date;
    }

    // Default empty constructor required by Room
    public Sale() {}
}

package com.example.u_taste.model;

import androidx.room.ColumnInfo;

/** Holds a recipe and its average rating (used for waiter display). */
public class RecipeRating {
    @ColumnInfo(name = "id")
    private long id;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "averageRating")
    private Double averageRating;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
}

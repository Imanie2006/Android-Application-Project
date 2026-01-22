package com.example.u_taste.model;

public class SalesSummary {
    public long recipeId;
    public String recipeName;
    public int saleCount;
    public float averageRating;

    public SalesSummary(long recipeId, String recipeName, int saleCount, float averageRating) {
        this.recipeId = recipeId;
        this.recipeName = recipeName;
        this.saleCount = saleCount;
        this.averageRating = averageRating;
    }
}

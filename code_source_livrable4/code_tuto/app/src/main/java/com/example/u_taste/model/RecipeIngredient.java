package com.example.u_taste.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

/**
 * Represents the usage of an Ingredient in a given Recipe.
 */
@Entity(
        tableName = "recipe_ingredients",
        foreignKeys = {
                @ForeignKey(
                        entity = Recipe.class,
                        parentColumns = "id",
                        childColumns = "recipeId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Ingredient.class,
                        parentColumns = "id",
                        childColumns = "ingredientId",
                        onDelete = ForeignKey.CASCADE
                )
        }
)
public class RecipeIngredient {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long recipeId;
    private long ingredientId;

    private double gramsUsed;
    private double percentUsed;

    public RecipeIngredient(long recipeId, long ingredientId, double gramsUsed, double percentUsed) {
        this.recipeId = recipeId;
        this.ingredientId = ingredientId;
        setGramsUsed(gramsUsed);
        setPercentUsed(percentUsed);
    }

    public RecipeIngredient() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(long recipeId) {
        this.recipeId = recipeId;
    }

    public long getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(long ingredientId) {
        this.ingredientId = ingredientId;
    }

    public double getGramsUsed() {
        return gramsUsed;
    }

    public void setGramsUsed(double gramsUsed) {
        this.gramsUsed = Math.max(0, gramsUsed);
    }

    public double getPercentUsed() {
        return percentUsed;
    }

    public void setPercentUsed(double percentUsed) {
        this.percentUsed = Math.max(0, percentUsed);
    }
}

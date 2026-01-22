package com.example.u_taste.relations;

import androidx.room.ColumnInfo;

/**
 * Represents one row returned from the JOIN:
 * RecipeIngredient + Ingredient + NutritionFact.
 *
 * This is a flat tuple; it will be converted into IngredientWithNutrition later.
 */
public class IngredientWithNutritionTuple {

    // From RecipeIngredient
    @ColumnInfo(name = "recipeId")
    public long recipeId;

    @ColumnInfo(name = "ingredientId")
    public long ingredientId;

    @ColumnInfo(name = "gramsUsed")
    public double gramsUsed;

    @ColumnInfo(name = "percentUsed")
    public double percentUsed;

    // From Ingredient
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "name")
    public String ingredientName;

    @ColumnInfo(name = "barcode")
    public String barcode;

    @ColumnInfo(name = "gramsPerPackage")
    public double gramsPerPackage;

    // From NutritionFact
    @ColumnInfo(name = "nfid")
    public Long nutritionFactId;

    @ColumnInfo(name = "value")
    public Double nutrientValue;

    @ColumnInfo(name = "unit")
    public String unit;

    @ColumnInfo(name = "name_nf")
    public String nutrientName;

    @ColumnInfo(name = "energyKcal")
    public Double energyKcal;

    @ColumnInfo(name = "fat")
    public Double fat;

    @ColumnInfo(name = "sugars")
    public Double sugars;

    @ColumnInfo(name = "proteins")
    public Double proteins;

    @ColumnInfo(name = "carbohydrates")
    public Double carbohydrates;
}

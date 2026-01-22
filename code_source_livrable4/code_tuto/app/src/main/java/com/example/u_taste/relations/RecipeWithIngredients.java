package com.example.u_taste.relations;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.u_taste.model.Recipe;

import java.util.List;

/**
 * Represents a Recipe with its list of ingredients.
 */
public class RecipeWithIngredients {

    @Embedded
    public Recipe recipe;

    @Relation(
            parentColumn = "id",
            entityColumn = "recipeId",
            entity = com.example.u_taste.model.RecipeIngredient.class
    )
    public List<com.example.u_taste.model.RecipeIngredient> recipeIngredients;
}

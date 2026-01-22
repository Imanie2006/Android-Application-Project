package com.example.u_taste.network.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.example.u_taste.model.Ingredient;


@Entity(
        tableName = "nutrition_facts",
        foreignKeys = @ForeignKey(
                entity = Ingredient.class,
                parentColumns = "id",
                childColumns = "ingredientId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("ingredientId"), @Index(value = {"ingredientId", "name"}, unique = true)}
)
public class NutritionFact {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long ingredientId;

    @NonNull
    public String name;

    public double value;

    public String unit;
}


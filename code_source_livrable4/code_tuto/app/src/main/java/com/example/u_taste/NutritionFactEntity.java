package com.example.u_taste;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "nutrition_facts",
        foreignKeys = @ForeignKey(
                entity = com.example.u_taste.database.entities.IngredientEntity.class,
                parentColumns = "id",
                childColumns = "ingredientId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("ingredientId"), @Index(value = {"ingredientId", "name"}, unique = true)}
)
public class NutritionFactEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long ingredientId;

    @NonNull
    public String name;   // ex. "carbohydrates_100g"

    public double value;  // ex. 45.33

    public String unit;   // ex. "g" ou "kcal"
}


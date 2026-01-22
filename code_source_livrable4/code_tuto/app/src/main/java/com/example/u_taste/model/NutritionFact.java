package com.example.u_taste.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

/**
 * Represents a nutrition fact record in the local database.
 * Each NutritionFact is linked to an Ingredient.
 */
@Entity(
        tableName = "nutrition_facts",
        foreignKeys = @ForeignKey(
                entity = Ingredient.class,
                parentColumns = "id",
                childColumns = "ingredientId",
                onDelete = ForeignKey.CASCADE
        )
)
public class NutritionFact {

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** The ingredient this nutrition fact belongs to */
    public long ingredientId;

    /** Name of the nutrient */
    public String name;

    /** Nutrient value per 100g (or relevant unit) */
    public double value;

    /** Unit of measurement (e.g., "g", "kcal") */
    public String unit;

    /** General product name (if known) */
    public String productName;


    public Double energyKcal;
    public Double fat;
    public Double sugars;
    public Double proteins;
    public Double carbohydrates;

    //  Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getIngredientId() { return ingredientId; }
    public void setIngredientId(long ingredientId) { this.ingredientId = ingredientId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Double getEnergyKcal() { return energyKcal; }
    public void setEnergyKcal(Double energyKcal) { this.energyKcal = energyKcal; }

    public Double getFat() { return fat; }
    public void setFat(Double fat) { this.fat = fat; }

    public Double getSugars() { return sugars; }
    public void setSugars(Double sugars) { this.sugars = sugars; }

    public Double getProteins() { return proteins; }
    public void setProteins(Double proteins) { this.proteins = proteins; }

    public Double getCarbohydrates() { return carbohydrates; }
    public void setCarbohydrates(Double carbohydrates) { this.carbohydrates = carbohydrates; }
}

package com.example.u_taste.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Represents a PRODUCT (scanned ingredient) independent of recipes.
 */
@Entity(tableName = "ingredients")
public class Ingredient {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    private String name;

    private String barcode;

    private double gramsPerPackage;

    public Ingredient(@NonNull String name, String barcode, double gramsPerPackage) {
        this.name = name;
        this.barcode = barcode;
        this.gramsPerPackage = gramsPerPackage;
    }

    public Ingredient() {
        this.name = "";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public void setName(@NonNull String name) {
        this.name = name;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public double getGramsPerPackage() {
        return gramsPerPackage;
    }

    public void setGramsPerPackage(double gramsPerPackage) {
        this.gramsPerPackage = Math.max(0, gramsPerPackage);
    }

    public double getWeightScale() {
        return gramsPerPackage / 100.0;
    }
}

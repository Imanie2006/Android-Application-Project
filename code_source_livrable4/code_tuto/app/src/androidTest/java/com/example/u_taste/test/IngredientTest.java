package com.example.u_taste.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.u_taste.model.Ingredient;

import org.junit.Test;

public class IngredientTest {

    @Test
    public void testConstructor_andGetters() {
        Ingredient ing = new Ingredient("Nutella", "12345", 500);

        assertEquals("Nutella", ing.getName());
        assertEquals("12345", ing.getBarcode());
        assertEquals(500, ing.getGramsPerPackage(), 0.001);
    }

    @Test
    public void testSetters() {
        Ingredient ing = new Ingredient();
        ing.setName("Apple");
        ing.setBarcode("78910");
        ing.setGramsPerPackage(250);

        assertEquals("Apple", ing.getName());
        assertEquals("78910", ing.getBarcode());
        assertEquals(250, ing.getGramsPerPackage(), 0.001);
    }

    @Test
    public void testWeightScale() {
        Ingredient ing = new Ingredient("Banana", "99999", 300);

        // weightScale = gramsPerPackage / 100
        double scale = ing.getWeightScale();

        assertEquals(3.0, scale, 0.001);
    }

    @Test
    public void testNegativeWeight_correctedToZero() {
        Ingredient ing = new Ingredient("Test", "xx", -50);

        // constructor does NOT correct negatives, but setter does
        ing.setGramsPerPackage(-10);

        assertEquals(0, ing.getGramsPerPackage(), 0.001);
    }
}

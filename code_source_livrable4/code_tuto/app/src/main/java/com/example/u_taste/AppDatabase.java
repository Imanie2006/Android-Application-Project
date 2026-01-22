package com.example.u_taste;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.u_taste.dao.SaleDao;
import com.example.u_taste.dao.UserDao;
import com.example.u_taste.dao.IngredientDao;
import com.example.u_taste.dao.NutritionFactDao;
import com.example.u_taste.dao.RecipeDao;
import com.example.u_taste.dao.RecipeIngredientDao;
import com.example.u_taste.dao.RatingDao;

import com.example.u_taste.model.Recipe;
import com.example.u_taste.model.Ingredient;
import com.example.u_taste.model.NutritionFact;
import com.example.u_taste.model.RecipeIngredient;
import com.example.u_taste.model.Rating;
import com.example.u_taste.model.Sale;

import java.util.concurrent.Executors;

@Database(
        entities = {
                User.class,
                Recipe.class,
                Ingredient.class,
                NutritionFact.class,
                RecipeIngredient.class,
                Rating.class,
                Sale.class   // ✔ Correct Sale class
        },
        version = 13,  // ✔ Bumped version after schema changes
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract RecipeDao recipeDao();
    public abstract IngredientDao ingredientDao();
    public abstract NutritionFactDao nutritionFactDao();
    public abstract RecipeIngredientDao recipeIngredientDao();
    public abstract RatingDao ratingDao();
    public abstract SaleDao saleDao();

    public static synchronized AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {

            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "u_taste_db"
                    )
                    .fallbackToDestructiveMigration()   // ✔ Required for schema changes
                    .build();

            // Seed users asynchronously
            Executors.newSingleThreadExecutor().execute(() -> {
                UserDao dao = INSTANCE.userDao();

                if (dao.getAllUsers().isEmpty()) {

                    // ✔ Insert and assign correct database PKs
                    long adminId = dao.insert(new User(
                            "Admin", "User", "admin", "admin-pwd", UserRole.ADMINISTRATOR
                    ));

                    long chefId = dao.insert(new User(
                            "Chef", "User", "chef", "chef-pwd", UserRole.CHEF
                    ));

                    long waiterId = dao.insert(new User(
                            "Waiter", "User", "waiter", "waiter-pwd", UserRole.WAITER
                    ));
                }
            });
        }

        return INSTANCE;
    }
}

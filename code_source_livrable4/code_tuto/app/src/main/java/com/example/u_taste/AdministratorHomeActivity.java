package com.example.u_taste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.u_taste.dao.UserDao;

import java.util.concurrent.Executors;

public class AdministratorHomeActivity extends BaseActivity {

    private TextView tvWelcome;
    private Button btnLogout, btnViewRecipes, btnManageUsers, btnResetDatabase;
    private Button btnSalesReport;
    private Button btnEditProfile;

    private AppDatabase db;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_administrator_home);

        db = AppDatabase.getDatabase(this);
        userDao = db.userDao();

        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);
        btnViewRecipes = findViewById(R.id.btnViewRecipes);
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnResetDatabase = findViewById(R.id.btnResetDatabase);
        btnSalesReport = findViewById(R.id.btnSalesReport);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        User currentUser = Session.get();

        String name = (currentUser != null && currentUser.getFirstName() != null && !currentUser.getFirstName().isEmpty())
                ? currentUser.getFirstName()
                : (currentUser != null ? currentUser.getUsername() : "Admin");

        tvWelcome.setText("Welcome " + name + "!");

        btnEditProfile.setOnClickListener(v -> {
            feedback(v);

            if (currentUser == null) {
                Toast.makeText(this, "No user logged in.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent i = new Intent(this, EditProfileActivity.class);
            i.putExtra("userId", currentUser.getPrimaryKey());
            startActivity(i);
        });

        btnViewRecipes.setOnClickListener(v -> {
            feedback(v);

            Intent i = new Intent(this, RecipeListActivity.class);
            i.putExtra("readonly", true);
            startActivity(i);
        });

        btnSalesReport.setOnClickListener(v -> {
            feedback(v);

            Intent i = new Intent(this, SalesReportChooserActivity.class);
            startActivity(i);
        });

        btnManageUsers.setOnClickListener(v -> {
            feedback(v);

            Intent i = new Intent(this, ManageUsersActivity.class);
            startActivity(i);
        });

        btnResetDatabase.setOnClickListener(v -> {
            feedback(v);
            resetDatabase();
        });

        btnLogout.setOnClickListener(v -> {
            feedback(v);

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        feedback(btnLogout);

                        Session.clear();
                        Intent i = new Intent(this, LoginActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                        finish();
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    private void resetDatabase() {

        Executors.newSingleThreadExecutor().execute(() -> {

            db.clearAllTables();

            // ✔ INSERT USERS AND CAPTURE GENERATED IDs
            long adminId = userDao.insert(new User("Admin", "User", "admin", "admin-pwd", UserRole.ADMINISTRATOR));
            long chefId = userDao.insert(new User("Chef", "User", "chef", "chef-pwd", UserRole.CHEF));
            long waiterId = userDao.insert(new User("Waiter", "User", "waiter", "waiter-pwd", UserRole.WAITER));

            runOnUiThread(() ->
                    Toast.makeText(this,
                            "Database reset. Default users recreated.",
                            Toast.LENGTH_LONG
                    ).show()
            );
        });
    }
}

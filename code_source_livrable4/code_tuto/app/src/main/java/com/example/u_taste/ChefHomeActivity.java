package com.example.u_taste;

import android.os.Bundle;
import android.widget.Button;
import android.content.Intent;
import android.widget.Toast;

public class ChefHomeActivity extends BaseActivity {

    private Button btnRecipeList;
    private Button btnEditProfile;
    private Button btnLogout;
    private Button btnSalesReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chef_home);

        btnRecipeList = findViewById(R.id.btnRecipeList);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnSalesReport = findViewById(R.id.btnSalesReport);

        User currentUser = Session.get();

        if (currentUser == null) {
            Toast.makeText(this, "No user logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ---------------------------------------------------
        //  ⭐ BUTTONS WITH TOUCH FEEDBACK
        // ---------------------------------------------------

        btnRecipeList.setOnClickListener(v -> {
            feedback(v);  // haptic + click

            Intent intent = new Intent(this, RecipeListActivity.class);
            startActivity(intent);
        });

        btnSalesReport.setOnClickListener(v -> {
            feedback(v);

            Intent i = new Intent(this, SalesSummaryActivity.class);
            startActivity(i);
        });

        btnEditProfile.setOnClickListener(v -> {
            feedback(v);

            Intent intent = new Intent(this, EditProfileActivity.class);
            intent.putExtra("userId", currentUser.getPrimaryKey());
            startActivity(intent);
        });

        // 🔥 LOGOUT CONFIRMATION + FEEDBACK
        btnLogout.setOnClickListener(v -> {
            feedback(v);

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        feedback(btnLogout); // feedback on confirm press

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
}

package com.example.u_taste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class WaiterHomeActivity extends BaseActivity {

    private TextView tvWelcome;
    private Button btnViewRecipes;
    private Button btnEditProfile;
    private Button btnLogout;
    private Button btnSalesReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waiter_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnViewRecipes = findViewById(R.id.btnViewRecipes);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnSalesReport = findViewById(R.id.btnSalesReport);

        User current = Session.get();

        if (current != null) {
            String name =
                    (current.getFirstName() != null && !current.getFirstName().isEmpty())
                            ? current.getFirstName()
                            : current.getUsername();

            tvWelcome.setText("Welcome " + name);
        } else {
            Toast.makeText(this, "No user logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ---------------------------------------------------
        //  ⭐ BUTTONS WITH TOUCH FEEDBACK
        // ---------------------------------------------------

        btnViewRecipes.setOnClickListener(v -> {
            feedback(v);  // haptic + click
            Intent i = new Intent(this, WaiterRecipeListActivity.class);
            startActivity(i);
        });

        btnSalesReport.setOnClickListener(v -> {
            feedback(v);
            Intent i = new Intent(this, SalesReportChooserActivity.class);
            i.putExtra("username", current.getUsername());
            i.putExtra("displayName", current.getFirstName());
            startActivity(i);
        });

        btnEditProfile.setOnClickListener(v -> {
            feedback(v);
            Intent intent = new Intent(this, EditProfileActivity.class);
            intent.putExtra("userId", current.getPrimaryKey());
            startActivity(intent);
        });

        // 🔥 LOGOUT CONFIRMATION + FEEDBACK
        btnLogout.setOnClickListener(v -> {
            feedback(v);

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        // Feedback on confirm
                        feedback(btnLogout);

                        Session.clear();
                        Intent login = new Intent(this, LoginActivity.class);
                        login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(login);
                        finish();
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }
}

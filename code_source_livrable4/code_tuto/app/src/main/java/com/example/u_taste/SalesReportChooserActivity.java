package com.example.u_taste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.concurrent.Executors;

public class SalesReportChooserActivity extends BaseActivity {

    private Button btnGlobalSummary;
    private LinearLayout containerWaiters; // dynamic list for admin
    private TextView tvTitle;

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_report_chooser);

        db = AppDatabase.getDatabase(this);

        btnGlobalSummary = findViewById(R.id.btnGlobalSummary);
        containerWaiters = findViewById(R.id.containerWaiters);
        tvTitle = findViewById(R.id.tvTitle);

        User currentUser = Session.get();
        boolean isAdmin = (currentUser != null && currentUser.getRole() == UserRole.ADMINISTRATOR);

        // ----------------------------------------------------------------------------------------------------
        // TITLE
        // ----------------------------------------------------------------------------------------------------
        if (isAdmin) {
            tvTitle.setText("Sales Reports");
        } else {
            tvTitle.setText("My Sales Reports");
        }

        // ----------------------------------------------------------------------------------------------------
        // 1) GLOBAL SUMMARY BUTTON
        // ----------------------------------------------------------------------------------------------------
        btnGlobalSummary.setOnClickListener(v -> {
            feedback(v);

            Intent i = new Intent(this, SalesSummaryActivity.class);
            i.putExtra("reportType", "GLOBAL");
            startActivity(i);
        });

        // ----------------------------------------------------------------------------------------------------
        // 2) IF WAITER → show "My Sales Summary" only
        // ----------------------------------------------------------------------------------------------------
        if (!isAdmin) {
            addWaiterSelfButton(currentUser);
            return; // do NOT load waiter list
        }

        // ----------------------------------------------------------------------------------------------------
        // 3) IF ADMIN → load all waiters dynamically
        // ----------------------------------------------------------------------------------------------------
        loadWaiterButtons();
    }

    /**
     * For WAITERS only: add a single button "My Sales Summary".
     */
    private void addWaiterSelfButton(User waiter) {

        if (waiter == null) return;

        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText("My Sales Summary");

        // match GLOBAL button style
        b.setTextSize(18f);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setTextColor(getResources().getColor(R.color.white));
        b.setBackgroundTintList(getResources().getColorStateList(R.color.red_background));

        // same padding
        int pad = (int) (14 * getResources().getDisplayMetrics().density);
        b.setPadding(pad, pad, pad, pad);

        // same margin bottom
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, (int) (18 * getResources().getDisplayMetrics().density));
        b.setLayoutParams(params);

        b.setOnClickListener(v -> {
            feedback(v);

            Intent i = new Intent(this, SalesSummaryActivity.class);
            i.putExtra("reportType", "WAITER_SELF");
            i.putExtra("waiterUsername", waiter.getUsername());
            i.putExtra("waiterDisplayName",
                    waiter.getFirstName() != null ? waiter.getFirstName() : waiter.getUsername());
            startActivity(i);
        });

        containerWaiters.addView(b);
    }


    /**
     * For ADMIN: load buttons for each waiter.
     */
    private void loadWaiterButtons() {

        Executors.newSingleThreadExecutor().execute(() -> {

            java.util.List<User> waiters = new ArrayList<>();
            java.util.List<User> allUsers = db.userDao().getAllUsers();

            if (allUsers != null) {
                for (User u : allUsers) {
                    if (u.getRole() == UserRole.WAITER) {
                        waiters.add(u);
                    }
                }
            }

            runOnUiThread(() -> {

                if (waiters.isEmpty()) {
                    TextView empty = new TextView(this);
                    empty.setText("No waiters found.");
                    empty.setTextColor(getResources().getColor(android.R.color.white));
                    empty.setTextSize(16f);
                    containerWaiters.addView(empty);
                    return;
                }

                for (User waiter : waiters) {

                    String displayName =
                            (waiter.getFirstName() != null && !waiter.getFirstName().isEmpty())
                                    ? waiter.getFirstName()
                                    : waiter.getUsername();

                    Button b = new Button(this);
                    b.setAllCaps(false);
                    b.setText(displayName + " Sales Summary");

                    b.setTextSize(18f);
                    b.setTypeface(null, android.graphics.Typeface.BOLD);
                    b.setTextColor(getResources().getColor(R.color.white));

// match Global button padding
                    int pad = (int) (14 * getResources().getDisplayMetrics().density);
                    b.setPadding(pad, pad, pad, pad);

// match Global button background color
                    b.setBackgroundTintList(getResources().getColorStateList(R.color.red_background));

// match Global button width/height
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(0, 0, 0, (int)(18 * getResources().getDisplayMetrics().density));
                    b.setLayoutParams(params);


                    b.setOnClickListener(v -> {
                        feedback(v);

                        Intent i = new Intent(this, SalesSummaryActivity.class);
                        i.putExtra("reportType", "WAITER_OTHER");
                        i.putExtra("waiterUsername", waiter.getUsername());
                        i.putExtra("waiterDisplayName", displayName);
                        startActivity(i);
                    });

                    containerWaiters.addView(b);
                }
            });
        });
    }
}

package com.example.u_taste;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.u_taste.dao.RecipeDao;
import com.example.u_taste.dao.SaleDao;
import com.example.u_taste.model.Recipe;
import com.example.u_taste.model.SalesSummary;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class SalesSummaryActivity extends BaseActivity {

    private ListView lvSalesSummary;
    private TextView tvNoSales;
    private TextView tvSummaryLabel;   // 🔹 label at the top

    private AppDatabase db;
    private SaleDao saleDao;
    private RecipeDao recipeDao;

    private final List<Long> recipeIds = new ArrayList<>();
    private final List<String> recipeNames = new ArrayList<>();

    // 🔹 Info about what kind of report to display
    private String reportType;          // "GLOBAL", "WAITER_SELF", "WAITER_OTHER"
    private @Nullable String waiterUsername;
    private @Nullable String waiterDisplayName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_summary);

        lvSalesSummary = findViewById(R.id.lvSalesSummary);
        tvNoSales = findViewById(R.id.tvNoSales);
        tvSummaryLabel = findViewById(R.id.tvSummaryLabel);   // must exist in XML

        db = AppDatabase.getDatabase(this);
        saleDao = db.saleDao();
        recipeDao = db.recipeDao();

        // 🔹 Read extras to know what to show
        Intent intent = getIntent();
        reportType = intent.getStringExtra("reportType");
        waiterUsername = intent.getStringExtra("waiterUsername");
        waiterDisplayName = intent.getStringExtra("waiterDisplayName");

        if (reportType == null) {
            reportType = "GLOBAL";
        }

        // 🔹 Set the label at the top
        setupSummaryLabel();

        // 🔹 Load data from DB
        loadSummary();

        // 🔹 On click: open per-recipe detail view
        lvSalesSummary.setOnItemClickListener((parent, view, position, id) -> {
            long recipeId = recipeIds.get(position);
            String recipeName = recipeNames.get(position);

            Intent i = new Intent(this, SalesDetailActivity.class);
            i.putExtra("recipeId", recipeId);
            i.putExtra("recipeName", recipeName);

            // optional: pass report type / waiter if you want the detail filtered later
            startActivity(i);
        });
    }

    private void setupSummaryLabel() {
        if (tvSummaryLabel == null) return;

        switch (reportType) {
            case "WAITER_SELF":
                tvSummaryLabel.setText("MY SALES SUMMARY");
                break;

            case "WAITER_OTHER":
                if (waiterDisplayName != null && !waiterDisplayName.isEmpty()) {
                    tvSummaryLabel.setText(
                            waiterDisplayName.toUpperCase(Locale.getDefault()) + " SALES SUMMARY"
                    );
                } else {
                    tvSummaryLabel.setText("WAITER SALES SUMMARY");
                }
                break;

            case "GLOBAL":
            default:
                tvSummaryLabel.setText("GLOBAL SALES SUMMARY");
                break;
        }
    }

    private void loadSummary() {
        Executors.newSingleThreadExecutor().execute(() -> {

            List<SalesSummary> summaryList;

            // 🔹 Choose DAO method based on report type
            if ("GLOBAL".equals(reportType)) {
                summaryList = saleDao.getSalesSummary();
            } else {
                // For WAITER_SELF or WAITER_OTHER, we need a username
                if (waiterUsername == null || waiterUsername.isEmpty()) {
                    // No username → fallback to empty list (no data)
                    summaryList = new ArrayList<>();
                } else {
                    summaryList = saleDao.getSalesSummaryForWaiter(waiterUsername);
                }
            }

            final List<String> lines = new ArrayList<>();
            recipeIds.clear();
            recipeNames.clear();

            if (summaryList == null || summaryList.isEmpty()) {
                runOnUiThread(() -> {
                    tvNoSales.setText("NO SALE YET");
                    tvNoSales.setTextSize(26f);
                    tvNoSales.setVisibility(View.VISIBLE);
                    lvSalesSummary.setAdapter(null);
                });
                return;
            }

            for (SalesSummary s : summaryList) {

                Recipe recipe = recipeDao.getRecipeById(s.recipeId);
                String name = (recipe != null ? recipe.getName() : "Recipe #" + s.recipeId);

                recipeIds.add(s.recipeId);
                recipeNames.add(name);

                String avgText = String.format(Locale.getDefault(), "%.1f", s.averageRating);

                String line = name
                        + "\nSales: " + s.saleCount
                        + "    Avg rating: " + avgText + " ★";

                lines.add(line);
            }

            runOnUiThread(() -> {
                tvNoSales.setVisibility(View.GONE);

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        lines
                );
                lvSalesSummary.setAdapter(adapter);
            });
        });
    }
}

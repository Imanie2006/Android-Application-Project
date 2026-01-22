package com.example.u_taste;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.u_taste.dao.SaleDao;
import com.example.u_taste.model.Sale;

import java.util.List;
import java.util.concurrent.Executors;

public class SalesDetailActivity extends BaseActivity {

    private long recipeId;
    private String recipeName;

    private TextView tvRecipeNameDetail;
    private TextView tvNoSalesDetail;

    private AppDatabase db;
    private SaleDao saleDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_detail);

        tvRecipeNameDetail = findViewById(R.id.tvRecipeNameDetail);
        tvNoSalesDetail = findViewById(R.id.tvNoSalesDetail);

        db = AppDatabase.getDatabase(this);
        saleDao = db.saleDao();

        recipeId = getIntent().getLongExtra("recipeId", -1);
        recipeName = getIntent().getStringExtra("recipeName");

        if (recipeId <= 0 || recipeName == null) {
            finish();
            return;
        }

        tvRecipeNameDetail.setText(recipeName);

        loadSales();
    }

    private void loadSales() {
        Executors.newSingleThreadExecutor().execute(() -> {

            List<Sale> sales = saleDao.getSalesForRecipe(recipeId);

            runOnUiThread(() -> {

                LinearLayout container = findViewById(R.id.containerSales);
                container.removeAllViews();

                if (sales == null || sales.isEmpty()) {
                    tvNoSalesDetail.setVisibility(View.VISIBLE);
                    return;
                }

                tvNoSalesDetail.setVisibility(View.GONE);

                LayoutInflater inflater = LayoutInflater.from(this);

                for (Sale s : sales) {

                    View item = inflater.inflate(R.layout.item_sale_detail, container, false);

                    TextView tvRating = item.findViewById(R.id.tvRating);
                    TextView tvWaiter = item.findViewById(R.id.tvWaiter);
                    TextView tvDate = item.findViewById(R.id.tvDate);
                    TextView tvComment = item.findViewById(R.id.tvComment);

                    tvRating.setText("★ " + s.rating + "/5");
                    tvWaiter.setText("By: " + s.waiterUsername);
                    tvDate.setText("Date: " + s.date);

                    if (s.comment != null && !s.comment.trim().isEmpty()) {
                        tvComment.setText(s.comment.trim());
                    } else {
                        tvComment.setText("No comment");
                    }

                    container.addView(item);
                }

            });
        });
    }
}

package com.example.u_taste;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.u_taste.repository.SaleRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import com.example.u_taste.model.Sale;


public class WaiterAddSaleActivity extends BaseActivity {

    private long recipeId;
    private int rating = 0;

    private ImageView[] stars = new ImageView[5];
    private SaleRepository saleRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waiter_add_sale);

        saleRepo = new SaleRepository(this);

        recipeId = getIntent().getLongExtra("recipeId", -1);
        String recipeName = getIntent().getStringExtra("recipeName");

        if (recipeId <= 0) {
            Toast.makeText(this, "Error: No recipe selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvRecipeName = findViewById(R.id.tvRecipeName);
        tvRecipeName.setText(recipeName);

        // ------------------------
        // ⭐ STAR RATING
        // ------------------------
        stars[0] = findViewById(R.id.star1);
        stars[1] = findViewById(R.id.star2);
        stars[2] = findViewById(R.id.star3);
        stars[3] = findViewById(R.id.star4);
        stars[4] = findViewById(R.id.star5);

        for (int i = 0; i < 5; i++) {
            final int index = i;
            stars[i].setOnClickListener(v -> setRating(index + 1));
        }

        EditText etComment = findViewById(R.id.etComment);
        Button btnSubmitSale = findViewById(R.id.btnSubmitSale);

        btnSubmitSale.setOnClickListener(v -> {

            if (rating == 0) {
                Toast.makeText(this, "Please provide a rating", Toast.LENGTH_SHORT).show();
                return;
            }

            String comment = etComment.getText().toString().trim();

            // ------------------------
            // ⭐ BUILD SALE
            // ------------------------
            Sale sale = new Sale();
            sale.recipeId = recipeId;
            sale.rating = rating;
            sale.comment = comment;
            sale.waiterUsername = Session.get().getUsername();
            sale.date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                    .format(new Date());


            // ------------------------
            // ⭐ INSERT IN DB
            // ------------------------
            saleRepo.insert(sale, () -> runOnUiThread(() -> {

                Toast.makeText(this, "Sale recorded", Toast.LENGTH_SHORT).show();

                // ⭐⭐ SUPER IMPORTANT ⭐⭐
                // Tell the previous activity to refresh ratings immediately
                Intent returnIntent = new Intent();
                returnIntent.putExtra("updated", true);
                setResult(RESULT_OK, returnIntent);

                finish();
            }));
        });
    }

    private void setRating(int r) {
        rating = r;

        for (int i = 0; i < 5; i++) {
            if (i < r) {
                stars[i].setImageResource(R.drawable.ic_star_filled);
            } else {
                stars[i].setImageResource(R.drawable.ic_star_empty);
            }
        }
    }
}

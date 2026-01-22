package com.example.u_taste;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.u_taste.adapters.NutritionAdapter;
import com.example.u_taste.model.NutritionFact;

import java.util.List;

public class NutritionListActivity extends BaseActivity {

    private TextView tvProductName;
    private ListView listNutrition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutrition_list);

        tvProductName = findViewById(R.id.tvProductName);
        listNutrition = findViewById(R.id.listNutrition);

        // Receive data
        String name = getIntent().getStringExtra("productName");
        List<NutritionFact> facts = NutritionHolder.facts;

        tvProductName.setText(name);

        NutritionAdapter adapter = new NutritionAdapter(this, facts);
        listNutrition.setAdapter(adapter);
    }

    /** Quick static holder to pass facts between activities */
    public static class NutritionHolder {
        public static List<NutritionFact> facts;
    }
}

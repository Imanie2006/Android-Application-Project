package com.example.u_taste.adapters;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.u_taste.model.NutritionFact;

import java.util.List;

public class NutritionAdapter extends ArrayAdapter<NutritionFact> {

    public NutritionAdapter(Context ctx, List<NutritionFact> facts) {
        super(ctx, android.R.layout.simple_list_item_2, android.R.id.text1, facts);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = super.getView(position, convertView, parent);

        TextView t1 = v.findViewById(android.R.id.text1);
        TextView t2 = v.findViewById(android.R.id.text2);

        NutritionFact nf = getItem(position);

        if (nf != null) {
            t1.setText(nf.name.replace("_100g", ""));
            t2.setText(nf.value + " " + nf.unit);
        }

        return v;
    }
}

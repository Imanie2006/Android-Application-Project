package com.example.u_taste.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.u_taste.R;
import com.example.u_taste.RecipeListItem;

import java.util.List;

public class WaiterRecipeListAdapter extends ArrayAdapter<RecipeListItem> {

    public WaiterRecipeListAdapter(@NonNull Context context, @NonNull List<RecipeListItem> items) {
        super(context, 0, items);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_recipe_waiter, parent, false);
        }

        RecipeListItem item = getItem(position);
        if (item == null) return convertView;

        TextView tvName = convertView.findViewById(R.id.tvName);
        TextView tvRating = convertView.findViewById(R.id.tvRating);

        tvName.setText(item.name);
        tvRating.setText(String.format("Rating: %.1f ★", item.averageRating));

        return convertView;
    }
}

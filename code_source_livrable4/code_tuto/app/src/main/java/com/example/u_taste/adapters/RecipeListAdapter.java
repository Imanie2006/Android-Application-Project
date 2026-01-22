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

public class RecipeListAdapter extends ArrayAdapter<RecipeListItem> {

    public RecipeListAdapter(@NonNull Context ctx, @NonNull List<RecipeListItem> list) {
        super(ctx, 0, list);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_recipe_card, parent, false);
        }

        RecipeListItem item = getItem(position);
        if (item == null) return convertView;

        TextView tvName = convertView.findViewById(R.id.tvRecipeName);
        TextView tvRating = convertView.findViewById(R.id.tvRating);
        TextView tvDescription = convertView.findViewById(R.id.tvRecipeDescription);

        tvName.setText(item.name);
        tvRating.setText(String.format("Rating: %.1f ★", item.averageRating));

        // ⭐ SET DESCRIPTION
        if (item.description != null && !item.description.trim().isEmpty()) {
            tvDescription.setText(item.description);
        } else {
            tvDescription.setText("No description");
        }

        return convertView;
    }
}

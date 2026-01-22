package com.example.u_taste.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.u_taste.R;
import com.example.u_taste.model.Sale;

import java.util.List;

public class SalesDetailAdapter extends ArrayAdapter<Sale> {

    public SalesDetailAdapter(@NonNull Context context, @NonNull List<Sale> sales) {
        super(context, 0, sales);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_sale_detail, parent, false);
        }

        Sale sale = getItem(position);

        TextView tvRating = convertView.findViewById(R.id.tvRating);
        TextView tvWaiter = convertView.findViewById(R.id.tvWaiter);
        TextView tvDate = convertView.findViewById(R.id.tvDate);
        TextView tvComment = convertView.findViewById(R.id.tvComment);

        if (sale != null) {
            tvRating.setText("★ " + sale.rating + "/5");
            tvWaiter.setText("By: " + sale.waiterUsername);
            tvDate.setText("Date: " + sale.date);

            if (sale.comment != null && !sale.comment.trim().isEmpty()) {
                tvComment.setText("Comment: " + sale.comment.trim());
            } else {
                tvComment.setText("No comment");
            }

            tvComment.setVisibility(View.VISIBLE);
        }

        return convertView;
    }
}

package com.example.u_taste;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class UserAdapter extends ArrayAdapter<User> {

    private final Activity activity;
    private final List<User> userList;

    public UserAdapter(@NonNull Activity activity, @NonNull List<User> userList) {
        super(activity, 0, userList);
        this.activity = activity;
        this.userList = userList;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(activity)
                    .inflate(R.layout.item_user, parent, false);
        }

        User user = userList.get(position);

        TextView tvUserName = convertView.findViewById(R.id.tvUserName);
        TextView tvUserInfo = convertView.findViewById(R.id.tvUserInfo);

        String fullName;
        if ((user.getFirstName() == null || user.getFirstName().isEmpty()) &&
                (user.getLastName() == null || user.getLastName().isEmpty())) {
            fullName = user.getUsername();
        } else {
            fullName = (user.getFirstName() != null ? user.getFirstName() : "") +
                    " " +
                    (user.getLastName() != null ? user.getLastName() : "");
        }

        tvUserName.setText(fullName.trim());
        tvUserInfo.setText(user.getUsername() + " • " + user.getRole().name());

        return convertView;
    }
}

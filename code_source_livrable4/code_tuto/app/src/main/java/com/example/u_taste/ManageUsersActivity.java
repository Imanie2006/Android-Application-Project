package com.example.u_taste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.u_taste.dao.UserDao;

import java.util.List;
import java.util.concurrent.Executors;

public class ManageUsersActivity extends BaseActivity {

    private ListView lvUsers;
    private Button btnAdd;

    private AppDatabase db;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        User currentUser = Session.get();
        if (currentUser == null || currentUser.getRole() != UserRole.ADMINISTRATOR) {
            Toast.makeText(this, "Access denied", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = AppDatabase.getDatabase(this);
        userDao = db.userDao();

        lvUsers = findViewById(R.id.lvUsers);
        btnAdd = findViewById(R.id.btnAdd);

        btnAdd.setOnClickListener(v -> {
            Intent i = new Intent(this, CreateUserActivity.class);
            startActivity(i);
        });

        lvUsers.setOnItemClickListener((parent, view, position, id) -> {
            User selected = (User) parent.getItemAtPosition(position);

            Intent i = new Intent(this, UserDetailsActivity.class);
            i.putExtra("user_id", selected.getPrimaryKey());
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers();
    }

    private void loadUsers() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<User> allUsers = userDao.getAllUsers();

            runOnUiThread(() -> {
                UserAdapter adapter = new UserAdapter(
                        ManageUsersActivity.this,
                        allUsers
                );
                lvUsers.setAdapter(adapter);
            });
        });
    }
}

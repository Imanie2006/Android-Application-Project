package com.example.u_taste;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.u_taste.dao.UserDao;

import java.util.concurrent.Executors;

public class UserDetailsActivity extends BaseActivity {

    private EditText etFirstName, etLastName, etUsername, etPassword;
    private Spinner spinnerRole;
    private Button btnSave, btnDelete;

    private AppDatabase db;
    private UserDao userDao;
    private User selectedUser;
    private int userId; // primary key

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_details);

        db = AppDatabase.getDatabase(this);
        userDao = db.userDao();

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        spinnerRole.setAdapter(new android.widget.ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                UserRole.values()
        ));

        // roles are read-only here
        spinnerRole.setEnabled(false);

        userId = getIntent().getIntExtra("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "Error loading user", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadUser();

        btnSave.setOnClickListener(v -> saveChanges());
        btnDelete.setOnClickListener(v -> deleteUser());
    }

    private void loadUser() {
        Executors.newSingleThreadExecutor().execute(() -> {
            selectedUser = userDao.getUserById(userId);

            runOnUiThread(() -> {
                if (selectedUser == null) {
                    Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                etFirstName.setText(selectedUser.getFirstName());
                etLastName.setText(selectedUser.getLastName());
                etUsername.setText(selectedUser.getUsername());
                etPassword.setText(selectedUser.getPassword());
                spinnerRole.setSelection(selectedUser.getRole().ordinal());
            });
        });
    }

    private void saveChanges() {
        if (selectedUser == null) return;

        String newFirst = etFirstName.getText().toString().trim();
        String newLast = etLastName.getText().toString().trim();
        String newUsername = etUsername.getText().toString().trim();
        String newPassword = etPassword.getText().toString().trim();

        if (newUsername.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, "Username and password cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {

            User existing = userDao.getUserByUsername(newUsername);
            if (existing != null &&
                    existing.getPrimaryKey() != selectedUser.getPrimaryKey()) {

                runOnUiThread(() ->
                        Toast.makeText(this, "Username already taken!", Toast.LENGTH_SHORT).show()
                );
                return;
            }

            selectedUser.setFirstName(newFirst);
            selectedUser.setLastName(newLast);
            selectedUser.setUsername(newUsername);
            selectedUser.setPassword(newPassword);

            userDao.update(selectedUser);

            runOnUiThread(() ->
                    Toast.makeText(this, "User updated", Toast.LENGTH_SHORT).show()
            );
        });
    }

    private void deleteUser() {
        if (selectedUser == null) return;

        // cannot delete admins or chefs
        if (selectedUser.getRole() != UserRole.WAITER) {
            Toast.makeText(this, "You can only delete waiters", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            userDao.delete(selectedUser);

            runOnUiThread(() -> {
                Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}

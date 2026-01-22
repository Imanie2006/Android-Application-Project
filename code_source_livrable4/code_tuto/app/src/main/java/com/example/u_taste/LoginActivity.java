package com.example.u_taste;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.u_taste.dao.UserDao;

import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        userDao = AppDatabase.getDatabase(this).userDao();

        // ⭐ Keyboard DONE = login
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                feedback(v);
                btnLogin.performClick();
                return true;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> {
            feedback(v);

            String username = etUsername.getText().toString().trim();
            String pwd = etPassword.getText().toString().trim();

            if (username.isEmpty() || pwd.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!username.matches("^[A-Za-z0-9]+$")) {
                Toast.makeText(this, "Invalid username: only letters and numbers allowed.", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {

                if (userDao.getAllUsers().isEmpty()) {
                    userDao.insert(new User("Admin", "User", "admin", "admin-pwd", UserRole.ADMINISTRATOR));
                    userDao.insert(new User("Chef", "User", "chef", "chef-pwd", UserRole.CHEF));
                    userDao.insert(new User("Waiter", "User", "waiter", "waiter-pwd", UserRole.WAITER));
                }

                User u = userDao.login(username, pwd);

                runOnUiThread(() -> {
                    if (u == null) {
                        Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Session.set(u);

                    switch (u.getRole()) {
                        case ADMINISTRATOR:
                            startActivity(new Intent(this, AdministratorHomeActivity.class));
                            break;

                        case CHEF:
                            startActivity(new Intent(this, ChefHomeActivity.class));
                            break;

                        case WAITER:
                            startActivity(new Intent(this, WaiterHomeActivity.class));
                            break;
                    }

                    finish();
                });
            });
        });
    }

    private void feedback(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        v.playSoundEffect(SoundEffectConstants.CLICK);
    }
}

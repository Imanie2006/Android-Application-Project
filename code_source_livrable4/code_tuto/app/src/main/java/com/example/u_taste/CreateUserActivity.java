package com.example.u_taste;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.u_taste.dao.UserDao;

import java.util.concurrent.Executors;
import android.text.InputFilter;
import android.text.Editable;
import android.text.TextWatcher;

public class CreateUserActivity extends BaseActivity {

    private EditText etFirstName, etLastName, etUsername, etPassword;
    private Spinner spinnerRole;
    private Button btnCreate;

    private com.google.android.material.textfield.TextInputLayout layoutFirstName;
    private com.google.android.material.textfield.TextInputLayout layoutLastName;
    private com.google.android.material.textfield.TextInputLayout layoutUsername;
    private com.google.android.material.textfield.TextInputLayout layoutPassword;

    // Password strength UI
    private android.widget.TextView tvPasswordStrengthLabel;
    private android.view.View passwordStrengthBar;

    private AppDatabase db;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_user);

        db = AppDatabase.getDatabase(this);
        userDao = db.userDao();

        layoutFirstName = findViewById(R.id.layoutFirstName);
        layoutLastName = findViewById(R.id.layoutLastName);
        layoutUsername = findViewById(R.id.layoutUsername);
        layoutPassword = findViewById(R.id.layoutPassword);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnCreate = findViewById(R.id.btnCreate);

        tvPasswordStrengthLabel = findViewById(R.id.tvPasswordStrengthLabel);
        passwordStrengthBar = findViewById(R.id.passwordStrengthBar);

        // Disable button until fields valid
        btnCreate.setEnabled(false);

        // Only WAITER is allowed
        spinnerRole.setAdapter(new android.widget.ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new UserRole[]{UserRole.WAITER}
        ));

        // -------------------------------
        // LIVE TYPING FILTERS
        // -------------------------------

        // Username/password filter: letters, digits, @ _ - /
        InputFilter usernameFilter = (source, start, end, dest, dstart, dend) -> {
            for (int i = start; i < end; i++) {
                char c = source.charAt(i);
                if (!(Character.isLetterOrDigit(c) || c == '@' || c == '_' || c == '-' || c == '/')) {
                    return ""; // block
                }
            }
            return null;
        };

        // First/Last name filter: letters with accents only
        InputFilter nameFilter = (source, start, end, dest, dstart, dend) -> {
            for (int i = start; i < end; i++) {
                char c = source.charAt(i);
                if (!Character.isLetter(c)) {
                    return ""; // block
                }
            }
            return null;
        };

        etUsername.setFilters(new InputFilter[]{usernameFilter});
        etPassword.setFilters(new InputFilter[]{usernameFilter});
        etFirstName.setFilters(new InputFilter[]{nameFilter});
        etLastName.setFilters(new InputFilter[]{nameFilter});

        // -------------------------------
        // LIVE VALIDATION + STRENGTH
        // -------------------------------
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateFields();
                updatePasswordStrength(etPassword.getText().toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        etFirstName.addTextChangedListener(watcher);
        etLastName.addTextChangedListener(watcher);
        etUsername.addTextChangedListener(watcher);
        etPassword.addTextChangedListener(watcher);

        // Initial validation (all empty)
        validateFields();
        updatePasswordStrength("");

        btnCreate.setOnClickListener(v -> createUser());
    }

    private void validateFields() {
        boolean valid = true;

        String first = etFirstName.getText().toString().trim();
        String last = etLastName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // FIRST NAME: optional, letters only
        if (!first.isEmpty() && !first.matches("^[\\p{L}]+$")) {
            layoutFirstName.setError("Letters only");
            valid = false;
        } else {
            layoutFirstName.setError(null);
        }

        // LAST NAME: optional, letters only
        if (!last.isEmpty() && !last.matches("^[\\p{L}]+$")) {
            layoutLastName.setError("Letters only");
            valid = false;
        } else {
            layoutLastName.setError(null);
        }

        // USERNAME: mandatory + allowed chars
        if (username.isEmpty()) {
            layoutUsername.setError("Username required");
            valid = false;
        } else if (!username.matches("^[A-Za-z0-9@_\\-/]+$")) {
            layoutUsername.setError("Only letters, numbers, @ _ - / allowed");
            valid = false;
        } else {
            layoutUsername.setError(null);
        }

        // PASSWORD: mandatory + allowed chars
        if (password.isEmpty()) {
            layoutPassword.setError("Password required");
            valid = false;
        } else if (!password.matches("^[A-Za-z0-9@_\\-/]+$")) {
            layoutPassword.setError("Only letters, numbers, @ _ - / allowed");
            valid = false;
        } else {
            layoutPassword.setError(null);
        }

        btnCreate.setEnabled(valid);
    }

    // -------------------------------
    // PASSWORD STRENGTH
    // -------------------------------
    private void updatePasswordStrength(String password) {
        if (tvPasswordStrengthLabel == null || passwordStrengthBar == null) return;

        if (password == null) password = "";

        if (password.isEmpty()) {
            tvPasswordStrengthLabel.setText("Password strength: -");
            passwordStrengthBar.setBackgroundColor(getColor(android.R.color.darker_gray));
            return;
        }

        int strength = 0;

        if (password.length() >= 4) strength++;
        if (password.length() >= 7) strength++;
        if (password.matches(".*[A-Z].*")) strength++;
        if (password.matches(".*[0-9].*")) strength++;
        if (password.matches(".*[@_\\-/].*")) strength++;

        int color;
        String label;

        switch (strength) {
            case 0:
            case 1:
                color = getColor(android.R.color.holo_red_dark);
                label = "Very Weak";
                break;
            case 2:
                color = getColor(android.R.color.holo_red_light);
                label = "Weak";
                break;
            case 3:
                color = getColor(android.R.color.holo_orange_light);
                label = "Medium";
                break;
            case 4:
                color = getColor(android.R.color.holo_green_light);
                label = "Strong";
                break;
            default:
                color = getColor(android.R.color.holo_green_dark);
                label = "Very Strong";
                break;
        }

        passwordStrengthBar.setBackgroundColor(color);
        tvPasswordStrengthLabel.setText("Password strength: " + label);
    }

    private void createUser() {
        String first = etFirstName.getText().toString().trim();
        String last = etLastName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        UserRole role = (UserRole) spinnerRole.getSelectedItem();

        // Extra safety (should already be valid)
        if (!btnCreate.isEnabled()) {
            Toast.makeText(this, "Please fix the errors before creating the user.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (role != UserRole.WAITER) {
            Toast.makeText(this, "Admin can only create waiters.", Toast.LENGTH_SHORT).show();
            return;
        }

        // INSERT USER
        Executors.newSingleThreadExecutor().execute(() -> {
            User existing = userDao.getUserByUsername(username);

            if (existing != null) {
                runOnUiThread(() -> {
                    layoutUsername.setError("Username already exists");
                    Toast.makeText(this, "User already exists!", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            User user = new User(first, last, username, password, role);
            userDao.insert(user);

            runOnUiThread(() -> {
                Toast.makeText(this, "Waiter created!", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}

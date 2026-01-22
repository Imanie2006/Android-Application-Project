package com.example.u_taste;

import android.os.Bundle;
import android.text.TextUtils;
import android.text.InputFilter;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.u_taste.dao.UserDao;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.Executors;

public class EditProfileActivity extends BaseActivity {

    public static final String EXTRA_USER_ID = "userId";

    private EditText etUsername;
    private EditText etFirstName;
    private EditText etLastName;
    private EditText etPassword;
    private Button btnSaveChanges;

    private TextInputLayout layoutUsername;
    private TextInputLayout layoutFirstName;
    private TextInputLayout layoutLastName;
    private TextInputLayout layoutPassword;

    // Password strength UI
    private android.widget.TextView tvPasswordStrengthLabel;
    private android.view.View passwordStrengthBar;

    private AppDatabase db;
    private UserDao userDao;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        db = AppDatabase.getDatabase(getApplicationContext());
        userDao = db.userDao();

        // MATCH XML IDs
        layoutUsername = findViewById(R.id.layoutUsername);
        layoutFirstName = findViewById(R.id.layoutFirstName);
        layoutLastName = findViewById(R.id.layoutLastName);
        layoutPassword = findViewById(R.id.layoutPassword);

        etUsername = findViewById(R.id.etUsername);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etPassword = findViewById(R.id.etPassword);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);

        tvPasswordStrengthLabel = findViewById(R.id.tvPasswordStrengthLabel);
        passwordStrengthBar = findViewById(R.id.passwordStrengthBar);

        // Disable button until fields are valid
        btnSaveChanges.setEnabled(false);

        //---------------------------------
        // INPUT FILTERS
        //---------------------------------

        InputFilter allowedUserChars = (src, start, end, dest, dstart, dend) -> {
            for (int i = start; i < end; i++) {
                char c = src.charAt(i);
                if (!(Character.isLetterOrDigit(c) || c == '@' || c == '_' || c == '-' || c == '/')) {
                    return "";
                }
            }
            return null;
        };

        InputFilter nameFilter = (src, start, end, dest, dstart, dend) -> {
            for (int i = start; i < end; i++) {
                char c = src.charAt(i);
                if (!Character.isLetter(c)) {
                    return "";
                }
            }
            return null;
        };

        etUsername.setFilters(new InputFilter[]{allowedUserChars});
        etPassword.setFilters(new InputFilter[]{allowedUserChars});
        etFirstName.setFilters(new InputFilter[]{nameFilter});
        etLastName.setFilters(new InputFilter[]{nameFilter});

        //---------------------------------
        // LOAD USER
        //---------------------------------

        int userId = getIntent().getIntExtra(EXTRA_USER_ID, -1);
        if (userId == -1) {
            Toast.makeText(this, "No user id provided.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            currentUser = userDao.getUserById(userId);

            if (currentUser == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "User not found.", Toast.LENGTH_SHORT).show();
                    finish();
                });
                return;
            }

            runOnUiThread(() -> {
                etUsername.setText(currentUser.getUsername());
                etFirstName.setText(currentUser.getFirstName());
                etLastName.setText(currentUser.getLastName());
                etPassword.setText(currentUser.getPassword());
                validateAllFields(); // check initial validity
                updatePasswordStrength(currentUser.getPassword());
            });
        });

        //---------------------------------
        // LIVE VALIDATION + STRENGTH
        //---------------------------------

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateAllFields();
                updatePasswordStrength(etPassword.getText().toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        etUsername.addTextChangedListener(watcher);
        etPassword.addTextChangedListener(watcher);
        etFirstName.addTextChangedListener(watcher);
        etLastName.addTextChangedListener(watcher);

        btnSaveChanges.setOnClickListener(v -> saveChanges());
    }

    //---------------------------------
    // VALIDATION
    //---------------------------------

    private void validateAllFields() {
        boolean valid = true;

        // Username
        String username = etUsername.getText().toString().trim();
        if (username.isEmpty()) {
            layoutUsername.setError("Username required");
            valid = false;
        } else if (!username.matches("^[A-Za-z0-9@_\\-/]+$")) {
            layoutUsername.setError("Only letters, numbers, @ _ - / allowed");
            valid = false;
        } else {
            layoutUsername.setError(null);
        }

        // Password
        String password = etPassword.getText().toString().trim();
        if (password.isEmpty()) {
            layoutPassword.setError("Password required");
            valid = false;
        } else if (!password.matches("^[A-Za-z0-9@_\\-/]+$")) {
            layoutPassword.setError("Only letters, numbers, @ _ - / allowed");
            valid = false;
        } else {
            layoutPassword.setError(null);
        }

        // First Name
        String first = etFirstName.getText().toString().trim();
        if (!first.isEmpty() && !first.matches("^[\\p{L}]+$")) {
            layoutFirstName.setError("Letters only");
            valid = false;
        } else {
            layoutFirstName.setError(null);
        }

        // Last Name
        String last = etLastName.getText().toString().trim();
        if (!last.isEmpty() && !last.matches("^[\\p{L}]+$")) {
            layoutLastName.setError("Letters only");
            valid = false;
        } else {
            layoutLastName.setError(null);
        }

        btnSaveChanges.setEnabled(valid);
    }

    //---------------------------------
    // PASSWORD STRENGTH
    //---------------------------------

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

    //---------------------------------
    // SAVE CHANGES
    //---------------------------------

    private void saveChanges() {

        if (currentUser == null) return;

        String username = etUsername.getText().toString().trim();
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String password = etPassword.getText().toString();

        Executors.newSingleThreadExecutor().execute(() -> {

            User existing = userDao.getUserByUsername(username);
            if (existing != null && existing.getPrimaryKey() != currentUser.getPrimaryKey()) {
                runOnUiThread(() -> {
                    layoutUsername.setError("Username already taken");
                });
                return;
            }

            currentUser.setUsername(username);
            currentUser.setPassword(password);
            currentUser.setFirstName(firstName);
            currentUser.setLastName(lastName);

            userDao.update(currentUser);

            runOnUiThread(() -> {
                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}

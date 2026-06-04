package com.taha.nutriguard.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.taha.nutriguard.MainActivity;
import com.taha.nutriguard.R;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private TextInputEditText emailField, passwordField;
    private TextInputLayout emailLayout, passwordLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        emailLayout    = findViewById(R.id.email_input_layout);
        passwordLayout = findViewById(R.id.password_input_layout);
        emailField     = findViewById(R.id.email_field);
        passwordField  = findViewById(R.id.password_field);

        MaterialButton loginBtn    = findViewById(R.id.login_button);
        MaterialButton registerBtn = findViewById(R.id.register_button);

        // Real-time email validation
        emailField.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                String email = s.toString().trim();
                if (!email.isEmpty() && !email.contains("@")) {
                    emailLayout.setError("Enter a valid email");
                } else {
                    emailLayout.setError(null);
                }
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        // Real-time password validation
        passwordField.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0 && s.length() < 6) {
                    passwordLayout.setError("Min 6 characters");
                } else {
                    passwordLayout.setError(null);
                }
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        loginBtn.setOnClickListener(v -> loginUser());
        registerBtn.setOnClickListener(v -> registerUser());
    }

    private boolean validateFields() {
        String email    = emailField.getText() != null ?
                emailField.getText().toString().trim() : "";
        String password = passwordField.getText() != null ?
                passwordField.getText().toString().trim() : "";

        if (email.isEmpty()) {
            emailLayout.setError("Email is required");
            return false;
        }
        if (!email.contains("@")) {
            emailLayout.setError("Enter a valid email");
            return false;
        }
        if (password.isEmpty()) {
            passwordLayout.setError("Password is required");
            return false;
        }
        if (password.length() < 6) {
            passwordLayout.setError("Min 6 characters");
            return false;
        }
        return true;
    }

    private void loginUser() {
        if (!validateFields()) return;
        String email    = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Login failed: " +
                                e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void registerUser() {
        if (!validateFields()) return;
        String email    = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    Toast.makeText(this, "Account created!",
                            Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Register failed: " +
                                e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
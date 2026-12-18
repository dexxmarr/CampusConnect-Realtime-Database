package com.example.campusconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        prefs = getSharedPreferences("session", MODE_PRIVATE);

        if (mAuth.getCurrentUser() != null && prefs.getString("user", null) != null) {
            openHome();
            return;
        }

        setContentView(R.layout.activity_login);

        EditText user = findViewById(R.id.username);
        EditText pass = findViewById(R.id.password);
        Button btnLogin = findViewById(R.id.btnLogin);

        findViewById(R.id.tvGoToSignUp).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, SignUpActivity.class))
        );

        findViewById(R.id.tvForgotPassword).setOnClickListener(v ->
                Toast.makeText(this, "Tap 'New student? Sign up' below to create an account!", Toast.LENGTH_SHORT).show()
        );

        btnLogin.setOnClickListener(v -> {
            String handle = user.getText().toString().trim();
            String password = pass.getText().toString();

            if (handle.isEmpty()) {
                user.setError("Enter your username or email");
                user.requestFocus();
                return;
            }
            if (password.length() < 6) {
                pass.setError("Use at least 6 characters");
                pass.requestFocus();
                return;
            }

            String email = handle.contains("@")
                    ? handle
                    : handle.toLowerCase().replace(" ", "") + "@hushly.app";
            String cleanHandle = handle.contains("@")
                    ? handle.split("@")[0]
                    : handle.toLowerCase().replace(" ", "");

            btnLogin.setEnabled(false);
            btnLogin.setText("Signing in...");

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        prefs.edit()
                                .putString("user", cleanHandle)
                                .putString("handle", cleanHandle)
                                .apply();
                        Toast.makeText(this, "Welcome back, " + cleanHandle + "!", Toast.LENGTH_SHORT).show();
                        openHome();
                    })
                    .addOnFailureListener(e -> {
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");
                        Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    private void openHome() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}

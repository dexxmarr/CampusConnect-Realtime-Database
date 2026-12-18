package com.example.campusconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SignUpActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        mAuth = FirebaseAuth.getInstance();

        EditText etFullName = findViewById(R.id.etFullName);
        EditText etSignUpUsername = findViewById(R.id.etSignUpUsername);
        EditText etSignUpPassword = findViewById(R.id.etSignUpPassword);
        Button btnSignUp = findViewById(R.id.btnSignUp);

        findViewById(R.id.tvBackToLogin).setOnClickListener(v -> finish());

        btnSignUp.setOnClickListener(v -> {
            String full = etFullName.getText().toString().trim();
            String handle = etSignUpUsername.getText().toString().trim();
            String password = etSignUpPassword.getText().toString();

            if (full.isEmpty()) {
                etFullName.setError("Enter your full name");
                etFullName.requestFocus();
                return;
            }
            if (handle.isEmpty()) {
                etSignUpUsername.setError("Enter a username or email");
                etSignUpUsername.requestFocus();
                return;
            }
            if (password.length() < 6) {
                etSignUpPassword.setError("At least 6 characters");
                etSignUpPassword.requestFocus();
                return;
            }

            String email = handle.contains("@")
                    ? handle
                    : handle.toLowerCase().replace(" ", "") + "@hushly.app";
            String cleanHandle = handle.contains("@")
                    ? handle.split("@")[0]
                    : handle.toLowerCase().replace(" ", "");

            btnSignUp.setEnabled(false);
            btnSignUp.setText("Creating account...");

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
                        prefs.edit()
                                .putString("user", full)
                                .putString("handle", cleanHandle)
                                .apply();

                        Toast.makeText(this, "Account created! Welcome, " + full + "!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnSignUp.setEnabled(true);
                        btnSignUp.setText("Sign Up");
                        Toast.makeText(this, "Sign up failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}

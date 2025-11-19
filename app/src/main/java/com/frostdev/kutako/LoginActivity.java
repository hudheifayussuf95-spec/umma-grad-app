package com.frostdev.kutako;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private TextView question, btnLogin, btnGuest, btnAdmin, btnProfile;
    private EditText emailLog, passwordLog;
    private ProgressDialog loader;

    private FirebaseAuth mAuth;

    private static final String ADMIN_EMAIL = "admin@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        question = findViewById(R.id.login_question);
        emailLog = findViewById(R.id.login_email);
        passwordLog = findViewById(R.id.login_password);
        btnLogin = findViewById(R.id.btn_login);
        btnGuest = findViewById(R.id.btn_guest);
        btnAdmin = findViewById(R.id.btn_admin);
        btnProfile = findViewById(R.id.btn_profile);
        loader = new ProgressDialog(this);

        question.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegistrationActivity.class)));

        btnLogin.setOnClickListener(v -> normalLogin());
        btnGuest.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, GuestActivity.class)));
        btnAdmin.setOnClickListener(v -> showAdminLoginDialog());
        btnProfile.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, AdminProfileSetupActivity.class)));
    }

    private void normalLogin() {
        String email = emailLog.getText().toString().trim();
        String password = passwordLog.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            emailLog.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            passwordLog.setError("Password is required");
            return;
        }

        loader.setMessage("Logging in...");
        loader.setCanceledOnTouchOutside(false);
        loader.show();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    loader.dismiss();
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            checkUserRole(user.getUid(), false);
                        }
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Login failed: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showAdminLoginDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Admin Login");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_login, null);
        EditText adminEmailInput = dialogView.findViewById(R.id.dialog_admin_email);
        EditText adminPasswordInput = dialogView.findViewById(R.id.dialog_admin_password);
        builder.setView(dialogView);

        builder.setPositiveButton("Login", (dialog, which) -> {
            String email = adminEmailInput.getText().toString().trim();
            String password = adminPasswordInput.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(LoginActivity.this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            loader.setMessage("Logging in as admin...");
            loader.setCanceledOnTouchOutside(false);
            loader.show();

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        loader.dismiss();
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                checkUserRole(user.getUid(), true);
                            }
                        } else {
                            Toast.makeText(LoginActivity.this,
                                    "Admin login failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    private void checkUserRole(String uid, boolean isAdminAttempt) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                loader.dismiss();

                if (snapshot.exists()) {
                    String role = snapshot.child("role").getValue(String.class);
                    if ("admin".equals(role)) {
                        Toast.makeText(LoginActivity.this, "Welcome Admin", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, AdminActivity.class));
                    } else {
                        Toast.makeText(LoginActivity.this, "Welcome User", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    }
                } else {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null && ADMIN_EMAIL.equals(user.getEmail())) {
                        Toast.makeText(LoginActivity.this, "Welcome Admin (Email fallback)", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, AdminActivity.class));
                    } else {
                        if (isAdminAttempt) {
                            Toast.makeText(LoginActivity.this, "Admin role not assigned. Contact support.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(LoginActivity.this, "Welcome User", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                        }
                    }
                }

                finish(); // prevent going back to login
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                loader.dismiss();
                Toast.makeText(LoginActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

    }
}

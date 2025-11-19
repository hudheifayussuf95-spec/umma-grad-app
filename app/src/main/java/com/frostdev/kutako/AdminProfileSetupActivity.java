package com.frostdev.kutako;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AdminProfileSetupActivity extends AppCompatActivity {

    private EditText editEmail, editPassword, editUsername, editProfileUrl;
    private Button btnSaveProfile;

    private FirebaseAuth mAuth;
    private DatabaseReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile_setup);

        // Initialize views
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editUsername = findViewById(R.id.editUsername);
        editProfileUrl = findViewById(R.id.editProfileUrl);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        mAuth = FirebaseAuth.getInstance();

        btnSaveProfile.setOnClickListener(v -> {
            String email = editEmail.getText().toString().trim();
            String password = editPassword.getText().toString().trim();
            String username = editUsername.getText().toString().trim();
            String profileUrl = editProfileUrl.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(username)) {
                Toast.makeText(this, "Email, Password, and Username are required", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create user in Firebase Auth
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String uid = mAuth.getCurrentUser().getUid();
                            userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);

                            Map<String, Object> userMap = new HashMap<>();
                            userMap.put("email", email);
                            userMap.put("username", username);
                            userMap.put("role", "admin"); // hardcoded as admin
                            userMap.put("profileImageUrl", profileUrl.isEmpty()
                                    ? "https://example.com/default_profile.png"
                                    : profileUrl);

                            userRef.setValue(userMap).addOnCompleteListener(dbTask -> {
                                if (dbTask.isSuccessful()) {
                                    Toast.makeText(this, "Admin Registered Successfully", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(this, AdminActivity.class));
                                    finish();
                                } else {
                                    Toast.makeText(this, "Failed to save profile", Toast.LENGTH_SHORT).show();
                                }
                            });

                        } else {
                            Toast.makeText(this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}

package com.frostdev.kutako;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.HashMap;
import java.util.Map;

public class ClearanceActivity extends AppCompatActivity {

    private CheckBox checkboxLibrary, checkboxHostel, checkboxSports, checkboxRegistrar, checkboxFinance;
    private Button btnSubmitClearance;

    private DatabaseReference clearanceRef, graduantsRef;
    private FirebaseUser currentUser;
    private String userId;

    // Simulate user data (replace with actual user info from profile or login if needed)
    private String regNo = "UMM/1234/21";
    private String name = "Ali Musa";
    private String department = "Computer Science";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clearance);
        setTitle("Clearance");

        // Bind UI elements
        checkboxLibrary = findViewById(R.id.checkboxLibrary);
        checkboxHostel = findViewById(R.id.checkboxHostel);
        checkboxSports = findViewById(R.id.checkboxSports);
        checkboxRegistrar = findViewById(R.id.checkboxRegistrar);
        checkboxFinance = findViewById(R.id.checkboxFinance);
        btnSubmitClearance = findViewById(R.id.btnSubmitClearance);

        // Firebase setup
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = currentUser.getUid();
        clearanceRef = FirebaseDatabase.getInstance().getReference("clearance").child(userId);
        graduantsRef = FirebaseDatabase.getInstance().getReference("Graduants");

        loadClearanceStatus();

        btnSubmitClearance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean library = checkboxLibrary.isChecked();
                boolean hostel = checkboxHostel.isChecked();
                boolean sports = checkboxSports.isChecked();
                boolean registrar = checkboxRegistrar.isChecked();
                boolean finance = checkboxFinance.isChecked();

                if (!library || !hostel || !sports || !registrar || !finance) {
                    Toast.makeText(ClearanceActivity.this, "Please tick all departments before submitting.", Toast.LENGTH_LONG).show();
                    return;
                }

                // 🔹 Save to /clearance/{userId}
                clearanceRef.child("library").setValue(library);
                clearanceRef.child("hostel").setValue(hostel);
                clearanceRef.child("sports").setValue(sports);
                clearanceRef.child("registrar").setValue(registrar);
                clearanceRef.child("finance").setValue(finance);
                clearanceRef.child("status").setValue("Pending Approval");

                // 🔹 Also save to /Graduants for admin visibility
                Map<String, Object> graduantData = new HashMap<>();
                graduantData.put("regNo", regNo);
                graduantData.put("name", name);
                graduantData.put("department", department);
                graduantData.put("clearanceStatus", "Pending Approval");

                graduantsRef.orderByChild("regNo").equalTo(regNo)
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()) {
                                    // Update existing
                                    for (DataSnapshot child : snapshot.getChildren()) {
                                        graduantsRef.child(child.getKey()).updateChildren(graduantData);
                                    }
                                } else {
                                    // Add new
                                    graduantsRef.push().setValue(graduantData);
                                }

                                Toast.makeText(ClearanceActivity.this, "Submitted! Awaiting admin approval.", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Toast.makeText(ClearanceActivity.this, "Error updating graduants node.", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }

    private void loadClearanceStatus() {
        clearanceRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    checkboxLibrary.setChecked(snapshot.child("library").getValue(Boolean.class) != null && snapshot.child("library").getValue(Boolean.class));
                    checkboxHostel.setChecked(snapshot.child("hostel").getValue(Boolean.class) != null && snapshot.child("hostel").getValue(Boolean.class));
                    checkboxSports.setChecked(snapshot.child("sports").getValue(Boolean.class) != null && snapshot.child("sports").getValue(Boolean.class));
                    checkboxRegistrar.setChecked(snapshot.child("registrar").getValue(Boolean.class) != null && snapshot.child("registrar").getValue(Boolean.class));
                    checkboxFinance.setChecked(snapshot.child("finance").getValue(Boolean.class) != null && snapshot.child("finance").getValue(Boolean.class));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ClearanceActivity.this, "Error loading data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

package com.frostdev.kutako;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

public class ClearGraduantsActivity extends AppCompatActivity {

    private EditText editRegNumber;
    private Button btnSearchGraduant, btnApprove, btnReject;
    private LinearLayout studentDetailsLayout;
    private TextView textStudentName, textRegNumber, textDepartment, textClearanceStatus, textClearanceNotification;

    private LinearLayout graduantListLayout;

    private DatabaseReference graduantsRef;
    private String foundKey = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clear_graduants);

        // Firebase reference
        graduantsRef = FirebaseDatabase.getInstance().getReference("Graduants");

        // View bindings
        editRegNumber = findViewById(R.id.editRegNumber);
        btnSearchGraduant = findViewById(R.id.btnSearchGraduant);
        btnApprove = findViewById(R.id.btnApprove);
        btnReject = findViewById(R.id.btnReject);

        studentDetailsLayout = findViewById(R.id.studentDetailsLayout);
        textStudentName = findViewById(R.id.textStudentName);
        textRegNumber = findViewById(R.id.textRegNumber);
        textDepartment = findViewById(R.id.textDepartment);
        textClearanceStatus = findViewById(R.id.textClearanceStatus);
        textClearanceNotification = findViewById(R.id.textClearanceNotification);

        graduantListLayout = findViewById(R.id.graduantListLayout);

        // Listeners
        btnSearchGraduant.setOnClickListener(view -> searchGraduant());
        btnApprove.setOnClickListener(view -> updateClearanceStatus("Cleared"));
        btnReject.setOnClickListener(view -> updateClearanceStatus("Rejected"));

        // Show list of all graduants
        loadAllGraduants();
    }

    private void searchGraduant() {
        String regNumber = editRegNumber.getText().toString().trim();
        if (regNumber.isEmpty()) {
            textClearanceNotification.setText("Please enter a registration number.");
            return;
        }

        graduantsRef.orderByChild("regNo").equalTo(regNumber)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot data : snapshot.getChildren()) {
                                foundKey = data.getKey();
                                String name = data.child("name").getValue(String.class);
                                String department = data.child("department").getValue(String.class);
                                String clearanceStatus = data.child("clearanceStatus").getValue(String.class);

                                textStudentName.setText("Name: " + name);
                                textRegNumber.setText("Reg No: " + regNumber);
                                textDepartment.setText("Department: " + department);
                                textClearanceStatus.setText("Clearance Status: " + (clearanceStatus != null ? clearanceStatus : "Not set"));

                                studentDetailsLayout.setVisibility(View.VISIBLE);
                                textClearanceNotification.setText("");
                                break;
                            }
                        } else {
                            studentDetailsLayout.setVisibility(View.GONE);
                            textClearanceNotification.setText("Graduant not found.");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        textClearanceNotification.setText("Error: " + error.getMessage());
                    }
                });
    }

    private void updateClearanceStatus(String status) {
        if (foundKey == null) {
            textClearanceNotification.setText("No graduant selected.");
            return;
        }

        graduantsRef.child(foundKey).child("clearanceStatus").setValue(status)
                .addOnSuccessListener(unused -> {
                    textClearanceStatus.setText("Clearance Status: " + status);
                    textClearanceNotification.setText("Graduant marked as " + status.toLowerCase() + ".");
                    loadAllGraduants(); // Refresh list
                })
                .addOnFailureListener(e -> textClearanceNotification.setText("Failed to update status."));
    }

    private void loadAllGraduants() {
        graduantListLayout.removeAllViews(); // Clear list first

        graduantsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    TextView empty = new TextView(ClearGraduantsActivity.this);
                    empty.setText("No graduants found.");
                    graduantListLayout.addView(empty);
                    return;
                }

                for (DataSnapshot data : snapshot.getChildren()) {
                    String name = data.child("name").getValue(String.class);
                    String regNo = data.child("regNo").getValue(String.class);
                    String department = data.child("department").getValue(String.class);
                    String clearanceStatus = data.child("clearanceStatus").getValue(String.class);

                    TextView item = new TextView(ClearGraduantsActivity.this);
                    item.setText("Name: " + name + "\nReg No: " + regNo + "\nDept: " + department + "\nStatus: " + clearanceStatus);
                    item.setPadding(10, 10, 10, 30);
                    item.setBackgroundResource(android.R.color.darker_gray);
                    item.setTextColor(getResources().getColor(android.R.color.white));

                    graduantListLayout.addView(item);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ClearGraduantsActivity.this, "Failed to load graduants", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

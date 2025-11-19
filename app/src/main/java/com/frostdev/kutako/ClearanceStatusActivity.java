package com.frostdev.kutako;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

public class ClearanceStatusActivity extends AppCompatActivity {

    private EditText studentIdInput;
    private Button btnCheckStatus;
    private TextView statusResult;

    private DatabaseReference graduantsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clearance_status);

        // Firebase root to Graduants
        graduantsRef = FirebaseDatabase.getInstance().getReference("Graduants");

        // Bind views
        studentIdInput = findViewById(R.id.student_id_input);
        btnCheckStatus = findViewById(R.id.btn_check_status);
        statusResult = findViewById(R.id.status_result);

        btnCheckStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String studentRegNo = studentIdInput.getText().toString().trim();
                if (studentRegNo.isEmpty()) {
                    statusResult.setText("Please enter your Registration Number.");
                    return;
                }

                checkGraduantDetails(studentRegNo);
            }
        });
    }

    private void checkGraduantDetails(String regNo) {
        graduantsRef.orderByChild("regNo").equalTo(regNo)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot child : snapshot.getChildren()) {
                                String name = child.child("name").getValue(String.class);
                                String program = child.child("program").getValue(String.class);
                                String className = child.child("className").getValue(String.class);
                                String status = child.child("clearanceStatus").getValue(String.class);

                                String result = "Name: " + name +
                                        "\nProgram: " + program +
                                        "\nClass: " + className +
                                        "\nClearance Status: " + status;

                                statusResult.setText(result);
                                return;
                            }
                        } else {
                            statusResult.setText("No graduant record found for Reg No: " + regNo);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        statusResult.setText("Error: " + error.getMessage());
                    }
                });
    }
}

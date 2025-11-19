    package com.frostdev.kutako;

    import android.os.Bundle;
    import android.view.View;
    import android.widget.Button;
    import android.widget.EditText;
    import android.widget.LinearLayout;
    import android.widget.Space;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.annotation.NonNull;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.recyclerview.widget.RecyclerView;

    import com.google.firebase.database.DataSnapshot;
    import com.google.firebase.database.DatabaseError;
    import com.google.firebase.database.DatabaseReference;
    import com.google.firebase.database.FirebaseDatabase;

    import com.google.firebase.database.ValueEventListener;

    public class AllocateGownActivity extends AppCompatActivity {

        private EditText editRegNumber;
        private Button btnSearchStudent, btnAllocateGown, btnReturnGown;
        private TextView textStudentName, textRegNumber, textClearanceStatus;
        private LinearLayout studentDetailsLayout;

        private DatabaseReference graduantsRef;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_allocate_gown);

            // 🔗 Firebase Reference
            graduantsRef = FirebaseDatabase.getInstance().getReference("Graduants");

            // 🧩 Initialize Views
            editRegNumber = findViewById(R.id.editRegNumber);
            btnSearchStudent = findViewById(R.id.btnSearchStudent);
            btnAllocateGown = findViewById(R.id.btnAllocateGown);
            btnReturnGown = findViewById(R.id.btnReturnGown);

            textStudentName = findViewById(R.id.textStudentName);
            textRegNumber = findViewById(R.id.textRegNumber);
            textClearanceStatus = findViewById(R.id.textClearanceStatus);

            studentDetailsLayout = findViewById(R.id.studentDetailsLayout);

            // 🔍 Search Button Click
            btnSearchStudent.setOnClickListener(view -> {
                String regNo = editRegNumber.getText().toString().trim();
                if (!regNo.isEmpty()) {
                    searchGraduant(regNo);
                } else {
                    Toast.makeText(this, "Enter Reg Number", Toast.LENGTH_SHORT).show();
                }
            });

            btnAllocateGown.setOnClickListener(v -> {
                Toast.makeText(this, "Allocate Gown Clicked", Toast.LENGTH_SHORT).show();
                // You can add gown allocation logic here
            });

            btnReturnGown.setOnClickListener(v -> {
                Toast.makeText(this, "Return Gown Clicked", Toast.LENGTH_SHORT).show();
                // You can add gown return logic here
            });
        }

        private void searchGraduant(String regNoInput) {
            graduantsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    boolean found = false;
                    for (DataSnapshot child : snapshot.getChildren()) {
                        String regNo = child.child("regNo").getValue(String.class);
                        if (regNo != null && regNo.equalsIgnoreCase(regNoInput)) {
                            String name = child.child("name").getValue(String.class);
                            String clearance = child.child("clearanceStatus").getValue(String.class);

                            textStudentName.setText("Name: " + name);
                            textRegNumber.setText("Reg No: " + regNo);
                            textClearanceStatus.setText("Clearance: " + (clearance != null ? clearance : "Not Available"));

                            studentDetailsLayout.setVisibility(View.VISIBLE);
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        Toast.makeText(AllocateGownActivity.this, "Student not found", Toast.LENGTH_SHORT).show();
                        studentDetailsLayout.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(AllocateGownActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

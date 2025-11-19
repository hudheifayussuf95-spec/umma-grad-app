package com.frostdev.kutako;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddGraduantActivity extends AppCompatActivity {

    private EditText editName, editRegNo, editProgram, editClass;
    private Button btnSubmit;

    private DatabaseReference graduantRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_graduant);

        editName = findViewById(R.id.edit_name);
        editRegNo = findViewById(R.id.edit_reg_no);
        editProgram = findViewById(R.id.edit_program);
        editClass = findViewById(R.id.edit_class);
        btnSubmit = findViewById(R.id.btn_submit);

        // Initialize Firebase reference
        graduantRef = FirebaseDatabase.getInstance().getReference("Graduants");

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editName.getText().toString().trim();
                String regNo = editRegNo.getText().toString().trim();
                String program = editProgram.getText().toString().trim();
                String className = editClass.getText().toString().trim();

                if (TextUtils.isEmpty(name) || TextUtils.isEmpty(regNo) || TextUtils.isEmpty(program) || TextUtils.isEmpty(className)) {
                    Toast.makeText(AddGraduantActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                } else {
                    String id = graduantRef.push().getKey();
                    Graduant graduant = new Graduant(id, name, regNo, program, className);
                    graduantRef.child(id).setValue(graduant);

                    Toast.makeText(AddGraduantActivity.this, "Graduant added successfully!", Toast.LENGTH_SHORT).show();

                    editName.setText("");
                    editRegNo.setText("");
                    editProgram.setText("");
                    editClass.setText("");
                }
            }
        });
    }
}

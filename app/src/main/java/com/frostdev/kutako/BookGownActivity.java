package com.frostdev.kutako;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class BookGownActivity extends AppCompatActivity {

    private EditText editFullName, editStudentId, editPhoneNumber;
    private Button btnSubmitBooking;
    private TextView textBookingNotification;

    private DatabaseReference bookingsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_gown);

        // Initialize Firebase reference
        bookingsRef = FirebaseDatabase.getInstance().getReference("gown_bookings");

        // Bind views
        editFullName = findViewById(R.id.editFullName);
        editStudentId = findViewById(R.id.editStudentId);
        editPhoneNumber = findViewById(R.id.editPhoneNumber);
        btnSubmitBooking = findViewById(R.id.btn_submit_booking);
        textBookingNotification = findViewById(R.id.textBookingNotification);

        // Submit button logic
        btnSubmitBooking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitBooking();
            }
        });
    }

    private void submitBooking() {
        String fullName = editFullName.getText().toString().trim();
        String studentId = editStudentId.getText().toString().trim();
        String phoneNumber = editPhoneNumber.getText().toString().trim();

        if (fullName.isEmpty() || studentId.isEmpty() || phoneNumber.isEmpty()) {
            textBookingNotification.setText("Please fill in all fields.");
            return;
        }

        // Create booking object
        GownBooking booking = new GownBooking(fullName, studentId, phoneNumber);

        // Use studentId as key
        bookingsRef.child(studentId).setValue(booking)
                .addOnSuccessListener(aVoid -> {
                    textBookingNotification.setText("Gown booking submitted successfully.");
                    clearInputs();
                })
                .addOnFailureListener(e -> textBookingNotification.setText("Failed to submit booking: " + e.getMessage()));
    }

    private void clearInputs() {
        editFullName.setText("");
        editStudentId.setText("");
        editPhoneNumber.setText("");
    }

    // Inner class representing booking
    public static class GownBooking {
        public String fullName;
        public String studentId;
        public String phoneNumber;

        public GownBooking() {
        }

        public GownBooking(String fullName, String studentId, String phoneNumber) {
            this.fullName = fullName;
            this.studentId = studentId;
            this.phoneNumber = phoneNumber;
        }
    }
}

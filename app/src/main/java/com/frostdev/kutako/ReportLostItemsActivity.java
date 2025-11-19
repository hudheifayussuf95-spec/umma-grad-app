package com.frostdev.kutako;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;

public class ReportLostItemsActivity extends AppCompatActivity {

    private EditText editName, editDescription, editContact;
    private ImageView imagePreview;
    private Button btnUploadImage, btnReportItem;

    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;

    private StorageReference storageRef;
    private DatabaseReference databaseRef;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_lost_items);

        // Initialize views
        editName = findViewById(R.id.editTextName);
        editDescription = findViewById(R.id.editTextDescription);
        editContact = findViewById(R.id.editTextContact);
        imagePreview = findViewById(R.id.image_preview);
        btnUploadImage = findViewById(R.id.btn_upload_image);
        btnReportItem = findViewById(R.id.btn_report_item);

        // Firebase storage and database
        storageRef = FirebaseStorage.getInstance().getReference("lost_items");
        databaseRef = FirebaseDatabase.getInstance().getReference("LostItems");

        progressDialog = new ProgressDialog(this);

        // Allow clicking on image preview OR upload button
        imagePreview.setOnClickListener(v -> openImageChooser());
        btnUploadImage.setOnClickListener(v -> openImageChooser());

        // Submit lost item report
        btnReportItem.setOnClickListener(v -> {
            if (validateInputs()) {
                if (imageUri != null) {
                    uploadImageToFirebase();
                } else {
                    Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imagePreview.setImageURI(imageUri);
        }
    }

    private boolean validateInputs() {
        String name = editName.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String contact = editContact.getText().toString().trim();

        if (name.isEmpty() || description.isEmpty() || contact.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void uploadImageToFirebase() {
        progressDialog.setMessage("Uploading...");
        progressDialog.show();

        String fileName = System.currentTimeMillis() + ".jpg";
        StorageReference fileRef = storageRef.child(fileName);

        fileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot ->
                        fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                            saveReportToDatabase(uri.toString());
                            progressDialog.dismiss();
                            Toast.makeText(this, "Report submitted successfully", Toast.LENGTH_SHORT).show();
                        })
                )
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveReportToDatabase(String imageUrl) {
        String name = editName.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String contact = editContact.getText().toString().trim();

        String reportId = databaseRef.push().getKey();

        HashMap<String, String> report = new HashMap<>();
        report.put("id", reportId);
        report.put("name", name);
        report.put("description", description);
        report.put("contact", contact);
        report.put("imageUrl", imageUrl);

        if (reportId != null) {
            databaseRef.child(reportId).setValue(report);
        }

        // Reset form
        editName.setText("");
        editDescription.setText("");
        editContact.setText("");
        imagePreview.setImageDrawable(null);
        imageUri = null;
    }
}

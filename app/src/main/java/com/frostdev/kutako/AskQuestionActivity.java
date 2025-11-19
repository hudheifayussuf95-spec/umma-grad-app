package com.frostdev.kutako;

import android.app.ProgressDialog;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.MimeTypeMap;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.DateFormat;
import java.util.Date;
import java.util.HashMap;

public class AskQuestionActivity extends AppCompatActivity {

    private Spinner spinner;
    private EditText edtQuestion;
    private ImageView questionImage;
    private TextView btnCancel, btnPost;

    private ProgressDialog loader;
    private Uri imageViewUri;

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private DatabaseReference ref;
    private StorageReference storageReference;

    private String currentUserId, currentUserName, mData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_ask_question);

        spinner = findViewById(R.id.spinner);
        edtQuestion = findViewById(R.id.question_text);
        questionImage = findViewById(R.id.question_image);
        btnCancel = findViewById(R.id.btn_cancel);
        btnPost = findViewById(R.id.btn_post_question);

        loader = new ProgressDialog(this);
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentUserId = currentUser.getUid();
        currentUserName = currentUser.getEmail(); // or fetch from Firestore/Database
        mData = DateFormat.getDateTimeInstance().format(new Date());

        ref = FirebaseDatabase.getInstance().getReference("questions posts");
        storageReference = FirebaseStorage.getInstance().getReference("questions");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, getResources().getStringArray(R.array.Topics));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        questionImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, 1);
        });

        btnCancel.setOnClickListener(v -> finish());

        btnPost.setOnClickListener(v -> validateInputs());
    }

    private void validateInputs() {
        String question = edtQuestion.getText().toString().trim();
        String topic = spinner.getSelectedItem().toString();

        if (question.isEmpty()) {
            edtQuestion.setError("Question cannot be empty");
            return;
        }

        if (topic.equalsIgnoreCase("select topic")) {
            Toast.makeText(this, "Please select a valid topic", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageViewUri == null) {
            uploadWithoutImage(question, topic);
        } else {
            uploadWithImage(question, topic);
        }
    }

    private void uploadWithoutImage(String question, String topic) {
        loader.setMessage("Posting question...");
        loader.setCanceledOnTouchOutside(false);
        loader.show();

        String postId = ref.push().getKey();

        HashMap<String, Object> data = new HashMap<>();
        data.put("postId", postId);
        data.put("question", question);
        data.put("topic", topic);
        data.put("publisher", currentUserId);
        data.put("askedby", currentUserName);
        data.put("data", mData);
        data.put("questionimage", "none");

        ref.child(postId).setValue(data).addOnCompleteListener(task -> {
            loader.dismiss();
            if (task.isSuccessful()) {
                Toast.makeText(this, "Question posted successfully", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, HomeActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Failed to post question", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadWithImage(String question, String topic) {
        loader.setMessage("Uploading image...");
        loader.setCanceledOnTouchOutside(false);
        loader.show();

        StorageReference fileRef = storageReference.child(System.currentTimeMillis() + "." + getFileExtension(imageViewUri));
        fileRef.putFile(imageViewUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {

                    String postId = ref.push().getKey();

                    HashMap<String, Object> data = new HashMap<>();
                    data.put("postId", postId);
                    data.put("question", question);
                    data.put("topic", topic);
                    data.put("publisher", currentUserId);
                    data.put("askedby", currentUserName);
                    data.put("questionimage", uri.toString());
                    data.put("data", mData);

                    ref.child(postId).setValue(data).addOnCompleteListener(innerTask -> {
                        loader.dismiss();
                        if (innerTask.isSuccessful()) {
                            Toast.makeText(this, "Question posted with image", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(this, HomeActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Failed to post question", Toast.LENGTH_SHORT).show();
                        }
                    });

                }))
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private String getFileExtension(Uri uri) {
        ContentResolver resolver = getContentResolver();
        MimeTypeMap mimeTypeMap = MimeTypeMap.getSingleton();
        return mimeTypeMap.getExtensionFromMimeType(resolver.getType(uri));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageViewUri = data.getData();
            questionImage.setImageURI(imageViewUri);
        }
    }
}

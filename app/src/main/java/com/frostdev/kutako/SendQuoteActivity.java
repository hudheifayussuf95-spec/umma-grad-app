package com.frostdev.kutako;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.Objects;

public class SendQuoteActivity extends AppCompatActivity {

    private EditText editTextQuote;
    private Button buttonSend;
    private TextView textViewQuotes;

    private DatabaseReference quotesRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_quote);

        Toolbar toolbar = findViewById(R.id.send_quote_toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Send Quote");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        editTextQuote = findViewById(R.id.editText_quote);
        buttonSend = findViewById(R.id.button_send_quote);
        textViewQuotes = findViewById(R.id.textView_sent_quotes); // Add this TextView in XML

        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in", Toast.LENGTH_SHORT).show();
            finish(); // close the activity if not logged in
        }

        quotesRef = FirebaseDatabase.getInstance().getReference("quotes").child(currentUser.getUid());

        loadSentQuotes();

        buttonSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String quote = editTextQuote.getText().toString().trim();
                if (quote.isEmpty()) {
                    Toast.makeText(SendQuoteActivity.this, "Please enter a quote", Toast.LENGTH_SHORT).show();
                    return;
                }

                String quoteId = quotesRef.push().getKey();
                quotesRef.child(Objects.requireNonNull(quoteId)).setValue(quote)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(SendQuoteActivity.this, "Quote sent!", Toast.LENGTH_SHORT).show();
                            editTextQuote.setText("");
                            loadSentQuotes();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(SendQuoteActivity.this, "Failed to send quote", Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }

    private void loadSentQuotes() {
        quotesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder allQuotes = new StringBuilder();
                for (DataSnapshot quoteSnapshot : snapshot.getChildren()) {
                    String quote = quoteSnapshot.getValue(String.class);
                    allQuotes.append("• ").append(quote).append("\n\n");
                }
                textViewQuotes.setText(allQuotes.toString().trim());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SendQuoteActivity.this, "Could not load quotes", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

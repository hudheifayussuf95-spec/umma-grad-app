package com.frostdev.kutako;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.text.DateFormat;
import java.util.*;

public class MonitorGuestsActivity extends AppCompatActivity {

    private ListView lostItemListView;
    private ArrayAdapter<String> adapter;
    private List<String> lostItemKeys = new ArrayList<>();
    private List<String> lostItemList = new ArrayList<>();

    private LinearLayout actionLayout;
    private TextView selectedItemText;
    private Button btnPostToTimeline, btnDeleteItem;

    private DatabaseReference lostItemRef, questionsPostRef;
    private String selectedKey = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monitor_guests);

        lostItemListView = findViewById(R.id.lostItemListView);
        actionLayout = findViewById(R.id.actionLayout);
        selectedItemText = findViewById(R.id.selectedItemText);
        btnPostToTimeline = findViewById(R.id.btnPostToTimeline);
        btnDeleteItem = findViewById(R.id.btnDeleteItem);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lostItemList);
        lostItemListView.setAdapter(adapter);

        lostItemRef = FirebaseDatabase.getInstance().getReference("LostItems");
        questionsPostRef = FirebaseDatabase.getInstance().getReference("questions posts");

        loadLostItems();

        lostItemListView.setOnItemClickListener((parent, view, position, id) -> {
            selectedKey = lostItemKeys.get(position);
            selectedItemText.setText("Selected: " + lostItemList.get(position));
            actionLayout.setVisibility(View.VISIBLE);
        });

        btnPostToTimeline.setOnClickListener(v -> postLostItemToQuestions());

        btnDeleteItem.setOnClickListener(v -> {
            if (selectedKey != null) {
                lostItemRef.child(selectedKey).removeValue();
                Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                selectedKey = null;
                actionLayout.setVisibility(View.GONE);
                selectedItemText.setText("");
                loadLostItems();
            }
        });
    }

    private void loadLostItems() {
        lostItemKeys.clear();
        lostItemList.clear();
        adapter.notifyDataSetChanged();

        lostItemRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    String key = itemSnapshot.getKey();
                    String name = itemSnapshot.child("name").getValue(String.class);
                    String description = itemSnapshot.child("description").getValue(String.class);

                    if (name != null && description != null) {
                        lostItemKeys.add(key);
                        lostItemList.add(name + ": " + description);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MonitorGuestsActivity.this, "Failed to load items", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void postLostItemToQuestions() {
        if (selectedKey == null) {
            Toast.makeText(this, "No item selected", Toast.LENGTH_SHORT).show();
            return;
        }

        lostItemRef.child(selectedKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.child("name").getValue(String.class); // Topic
                String description = snapshot.child("description").getValue(String.class); // Question
                String contact = snapshot.child("contact").getValue(String.class); // AskedBy
                String imageUrl = snapshot.child("imageUrl").getValue(String.class); // Image
                String publisherUid = snapshot.child("publisher").getValue(String.class); // UID

                if (name != null && description != null && contact != null) {
                    String postId = questionsPostRef.push().getKey();
                    String datetime = DateFormat.getDateTimeInstance().format(new Date());

                    HashMap<String, Object> data = new HashMap<>();
                    data.put("postId", postId);
                    data.put("question", description);
                    data.put("topic", name);
                    data.put("publisher", publisherUid != null ? publisherUid : "unknown");
                    data.put("askedby", contact);
                    data.put("data", datetime);
                    data.put("questionimage", imageUrl != null ? imageUrl : "none");

                    questionsPostRef.child(postId).setValue(data).addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(MonitorGuestsActivity.this, "Posted to timeline", Toast.LENGTH_SHORT).show();
                            lostItemRef.child(selectedKey).removeValue();
                            selectedKey = null;
                            actionLayout.setVisibility(View.GONE);
                            selectedItemText.setText("");
                            loadLostItems();
                        } else {
                            Toast.makeText(MonitorGuestsActivity.this, "Post failed", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(MonitorGuestsActivity.this, "Missing fields in selected item", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MonitorGuestsActivity.this, "Operation cancelled", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

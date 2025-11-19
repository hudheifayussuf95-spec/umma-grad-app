package com.frostdev.kutako;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;

public class GraduantListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GraduantAdapter adapter;
    private ArrayList<Graduant> graduantList;
    private DatabaseReference graduantRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graduant_list);

        recyclerView = findViewById(R.id.recycler_graduant_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        graduantList = new ArrayList<>();
        adapter = new GraduantAdapter(graduantList);
        recyclerView.setAdapter(adapter);

        graduantRef = FirebaseDatabase.getInstance().getReference("Graduants");

        graduantRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                graduantList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Graduant graduant = snap.getValue(Graduant.class);
                    if (graduant != null) {
                        graduantList.add(graduant);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Optional: Show error message
            }
        });
    }
}

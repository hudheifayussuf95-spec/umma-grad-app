package com.frostdev.kutako;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.frostdev.kutako.Adapter.PostAdapter;
import com.frostdev.kutako.Model.Post;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar adminToolbar;

    private RecyclerView recyclerView;
    private PostAdapter postAdapter;
    private List<Post> postList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        drawerLayout = findViewById(R.id.admin_drawer_layout);
        navigationView = findViewById(R.id.admin_navigation_view);
        adminToolbar = findViewById(R.id.admin_toolbar);

        setSupportActionBar(adminToolbar);
        getSupportActionBar().setTitle("Admin Panel");

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                adminToolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);
        navigationView.setCheckedItem(R.id.nav_my_questions);

        // Initialize RecyclerView for posts
        recyclerView = findViewById(R.id.recyclerViewPosts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        postList = new ArrayList<>();
        postAdapter = new PostAdapter(this, postList);
        recyclerView.setAdapter(postAdapter);

        loadPostsFromFirebase();
    }

    private void loadPostsFromFirebase() {
        postList.clear();

        // Reference for "posts"
        DatabaseReference postsRef = FirebaseDatabase.getInstance().getReference("posts");
        postsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshotPosts) {
                for (DataSnapshot data : snapshotPosts.getChildren()) {
                    Post post = data.getValue(Post.class);
                    if (post != null) postList.add(post);
                }

                // Now fetch "questions posts"
                DatabaseReference questionsRef = FirebaseDatabase.getInstance().getReference("questions posts");
                questionsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshotQuestions) {
                        for (DataSnapshot dataQ : snapshotQuestions.getChildren()) {
                            Post postQ = dataQ.getValue(Post.class);
                            if (postQ != null) postList.add(postQ);
                        }
                        // After both lists loaded, update adapter
                        postAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AdminActivity.this, "Failed to load question posts", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminActivity.this, "Failed to load posts", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        int id = item.getItemId();

        switch (id) {
            case R.id.nav_my_questions:
                showMessage("Admin Home selected");
                break;

            case R.id.nav_post_schedule:
                startActivity(new Intent(this, AskQuestionActivity.class));
                break;

            case R.id.nav_add_graduants:
                startActivity(new Intent(this, AddGraduantActivity.class));
                break;

            case R.id.nav_view_graduants:
                startActivity(new Intent(this, GraduantListActivity.class));
                break;

            case R.id.nav_allocate_gown:
                startActivity(new Intent(this, AllocateGownActivity.class));
                break;

            case R.id.nav_clear_graduants:
                startActivity(new Intent(this, ClearGraduantsActivity.class));
                break;

            case R.id.nav_monitor_guests:
                startActivity(new Intent(this, MonitorGuestsActivity.class));
                break;

            case R.id.admin_logout:
                Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(AdminActivity.this, LoginActivity.class));
                finish();
                break;

            case R.id.admin_report_bug:
                showMessage("Report Bug clicked");
                break;

            default:
                showMessage("Unknown menu item");
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showMessage(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}

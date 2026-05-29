package com.example.mybarangay;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class VerifyMembers extends AppCompatActivity {

    FirebaseFirestore db;
    RecyclerView recyclerView;
    TextView tvEmpty;
    ProgressBar progressBar;

    List<User> userList;
    UserAdapter adapter;

    private ActivityResultLauncher<Intent> launcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_members);

        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.rvPendingMembers);
        tvEmpty = findViewById(R.id.tvEmptyState);
        progressBar = findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userList = new ArrayList<>();
        adapter = new UserAdapter(this, userList, "PENDING");
        recyclerView.setAdapter(adapter);


        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> loadUsers()
        );

        loadUsers();
    }

    private void loadUsers() {

        progressBar.setVisibility(View.VISIBLE);

        String currentUserId = "";
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        String finalCurrentUserId = currentUserId;

        db.collection("users")
                .whereEqualTo("verified", false)
                .addSnapshotListener((value, error) -> {

                    userList.clear();

                    if (error != null || value == null) {
                        progressBar.setVisibility(View.GONE);
                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentSnapshot doc : value) {

                        User user = doc.toObject(User.class);
                        if (user == null) continue;

                        user.setId(doc.getId());

                        Boolean verified = doc.getBoolean("verified");

                        if (Boolean.FALSE.equals(verified)) {
                            userList.add(user);
                        }
                    }

                    adapter.notifyDataSetChanged();
                    progressBar.setVisibility(View.GONE);

                    tvEmpty.setVisibility(userList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }
}
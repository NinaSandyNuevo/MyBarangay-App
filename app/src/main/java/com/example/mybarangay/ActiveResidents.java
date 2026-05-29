package com.example.mybarangay;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ActiveResidents extends AppCompatActivity {

    private ActivityResultLauncher<Intent> detailLauncher;

    RecyclerView recyclerView;
    UserAdapter adapter;
    List<User> userList;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_active_residents);

        recyclerView = findViewById(R.id.recyclerResidents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userList = new ArrayList<>();
        adapter = new UserAdapter(this, userList, "ACTIVE");
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();


        detailLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadResidents();
                    }
                }
        );

        loadResidents();
    }

    private void loadResidents() {

        db.collection("users")
                .whereEqualTo("verified", true)
                .addSnapshotListener((value, error) -> {

                    if (error != null || value == null) return;

                    userList.clear();

                    for (com.google.firebase.firestore.DocumentSnapshot doc : value) {

                        User user = doc.toObject(User.class);

                        if (user != null) {
                            user.setId(doc.getId());
                            userList.add(user);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}
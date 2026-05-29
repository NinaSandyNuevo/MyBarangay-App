package com.example.mybarangay;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.*;

public class PendingListActivity extends AppCompatActivity {
    RecyclerView rvPending;
    FirebaseFirestore db;
    List<Map<String, Object>> appList;
    MyApplicationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_list);

        rvPending = findViewById(R.id.rvPending);
        rvPending.setLayoutManager(new LinearLayoutManager(this));
        db = FirebaseFirestore.getInstance();
        appList = new ArrayList<>();

        String currentUserId = getSharedPreferences("user", MODE_PRIVATE).getString("uid", "");

        db.collection("skills_applications")
                .whereEqualTo("userId", currentUserId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    appList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        appList.add(data);
                    }
                    adapter = new MyApplicationAdapter(appList);
                    rvPending.setAdapter(adapter);
                });
    }
}
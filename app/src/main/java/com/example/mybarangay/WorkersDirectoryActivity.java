package com.example.mybarangay;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class WorkersDirectoryActivity extends AppCompatActivity {

    private RecyclerView rvWorkers;
    private TextView tvNoWorkers;
    private FirebaseFirestore db;
    private List<DocumentSnapshot> workerList;
    private WorkersAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workers_directory);

        rvWorkers = findViewById(R.id.rvWorkers);
        tvNoWorkers = findViewById(R.id.tvNoWorkers);
        ImageView btnBack = findViewById(R.id.btnBack);

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        db = FirebaseFirestore.getInstance();
        workerList = new ArrayList<>();

        rvWorkers.setLayoutManager(new LinearLayoutManager(this));

        adapter = new WorkersAdapter(workerList);
        rvWorkers.setAdapter(adapter);

        loadApprovedWorkers();
    }

    private void loadApprovedWorkers() {
        db.collection("workers_directory")

                .orderBy("approvedDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        android.util.Log.e("WORKERS_DIR", "Listen failed.", error);
                        return;
                    }

                    workerList.clear();
                    if (value != null && !value.isEmpty()) {
                        workerList.addAll(value.getDocuments());
                        tvNoWorkers.setVisibility(View.GONE);
                    } else {
                        tvNoWorkers.setVisibility(View.VISIBLE);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
package com.example.mybarangay;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.*;

public class SkillsApprovalActivity extends AppCompatActivity {
    RecyclerView rvSkills;
    FirebaseFirestore db;
    List<Map<String, Object>> appList;
    ApplicationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_skills_approval);

        rvSkills = findViewById(R.id.rvSkillsApproval);
        rvSkills.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();
        appList = new ArrayList<>();


        db.collection("skills_applications")
                .whereIn("status", Arrays.asList("Pending", "For Interview"))
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    appList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Map<String, Object> data = document.getData();
                        data.put("id", document.getId());
                        appList.add(data);
                    }

                    if (adapter == null) {
                        adapter = new ApplicationAdapter(appList);
                        rvSkills.setAdapter(adapter);
                    } else {
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            db.collection("skills_applications")
                    .whereIn("status", Arrays.asList("Pending", "For Interview"))
                    .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        appList.clear();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            Map<String, Object> data = document.getData();
                            data.put("id", document.getId());
                            appList.add(data);
                        }
                        adapter.notifyDataSetChanged();
                    });
        }
    }
}
package com.example.mybarangay;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class FindSkills extends AppCompatActivity {

    RecyclerView recyclerView;
    FindSkillsAdapter adapter;
    List<SkilledWorker> allWorkers = new ArrayList<>();
    EditText etSearch;
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    String currentUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_skills);

        recyclerView = findViewById(R.id.rvSkilledWorkers);
        etSearch = findViewById(R.id.etSearch);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        SharedPreferences sharedPref = getSharedPreferences("user", MODE_PRIVATE);
        currentUid = sharedPref.getString("uid", null);


        if (currentUid == null || currentUid.isEmpty()) {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                currentUid = user.getUid();
                sharedPref.edit().putString("uid", currentUid).apply();
            }
        }


        if (currentUid == null || currentUid.isEmpty()) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(FindSkills.this, LoginPage.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }


        adapter = new FindSkillsAdapter(allWorkers, currentUid);
        recyclerView.setAdapter(adapter);


        loadAllApprovedWorkers();


        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadAllApprovedWorkers() {
        db.collection("skills_applications")
                .whereEqualTo("status", "Approved")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allWorkers.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(this, "No skilled workers available", Toast.LENGTH_SHORT).show();
                        adapter.setWorkerList(allWorkers);
                        return;
                    }

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        SkilledWorker worker = doc.toObject(SkilledWorker.class);
                        if (worker != null) {
                            worker.setId(doc.getId());


                            String workerUserId = worker.getUserId();
                            if (workerUserId != null && !workerUserId.equals(currentUid)) {
                                allWorkers.add(worker);
                            }
                        }
                    }

                    adapter.setWorkerList(allWorkers);

                    if (allWorkers.isEmpty()) {
                        Toast.makeText(this, "No other workers available", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading workers: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void filterList(String text) {
        List<SkilledWorker> filteredList = new ArrayList<>();
        for (SkilledWorker worker : allWorkers) {
            String name = (worker.getName() != null) ? worker.getName().toLowerCase() : "";
            String skill = (worker.getSkill() != null) ? worker.getSkill().toLowerCase() : "";
            if (name.contains(text.toLowerCase()) || skill.contains(text.toLowerCase())) {
                filteredList.add(worker);
            }
        }
        adapter.setWorkerList(filteredList);
    }
}
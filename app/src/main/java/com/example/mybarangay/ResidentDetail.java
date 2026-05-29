package com.example.mybarangay;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class ResidentDetail extends AppCompatActivity {

    TextView tvName, tvMemberID, tvBarangay, tvStatus;
    Button btnDelete;

    FirebaseFirestore db;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resident_detail);

        db = FirebaseFirestore.getInstance();

        tvName = findViewById(R.id.tvName);
        tvMemberID = findViewById(R.id.tvMemberID);
        tvBarangay = findViewById(R.id.tvBarangay);
        tvStatus = findViewById(R.id.tvStatus);

        btnDelete = findViewById(R.id.btnDelete);

        userId = getIntent().getStringExtra("userId");

        if (userId == null) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadUser();

        btnDelete.setOnClickListener(v -> deleteUser());
    }

    private void loadUser() {

        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (!doc.exists()) {
                        Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    tvName.setText(doc.getString("name"));
                    tvMemberID.setText(doc.getString("memberID"));
                    tvBarangay.setText(doc.getString("barangayCode"));

                    Boolean verified = doc.getBoolean("verified");

                    tvStatus.setText(verified != null && verified ? "ACTIVE" : "INACTIVE");
                });
    }

    private void deleteUser() {

        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete this user? This action cannot be undone.")
                .setPositiveButton("Yes", (dialog, which) -> {

                    db.collection("users").document(userId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {

                                Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();

                                setResult(RESULT_OK);
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
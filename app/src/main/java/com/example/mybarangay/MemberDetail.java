package com.example.mybarangay;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class MemberDetail extends AppCompatActivity {

    TextView tvName, tvMemberID, tvBarangay, tvStatus;
    Button btnApprove, btnReject;

    FirebaseFirestore db;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_detail);

        db = FirebaseFirestore.getInstance();

        tvName = findViewById(R.id.tvName);
        tvMemberID = findViewById(R.id.tvMemberID);
        tvBarangay = findViewById(R.id.tvBarangay);
        tvStatus = findViewById(R.id.tvStatus);

        btnApprove = findViewById(R.id.btnApprove);
        btnReject = findViewById(R.id.btnReject);

        userId = getIntent().getStringExtra("userId");

        if (userId == null) {
            Toast.makeText(this, "User ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadUser();

        btnApprove.setOnClickListener(v -> approveUser());
        btnReject.setOnClickListener(v -> rejectUser());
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

                    if (verified != null && verified) {
                        tvStatus.setText("VERIFIED");
                    } else {
                        tvStatus.setText("PENDING");
                    }
                });
    }

    private void approveUser() {

        new AlertDialog.Builder(this)
                .setTitle("Approve User")
                .setMessage("Are you sure you want to approve this user?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    db.collection("users").document(userId)
                            .update(
                                    "verified", true,
                                    "status", "active"
                            )
                            .addOnSuccessListener(a -> {
                                setResult(RESULT_OK);
                                Toast.makeText(this, "User Approved", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void rejectUser() {

        new AlertDialog.Builder(this)
                .setTitle("Reject User")
                .setMessage("Are you sure you want to reject this user? This will delete their data.")
                .setPositiveButton("Yes", (dialog, which) -> {

                    db.collection("users").document(userId)
                            .delete()
                            .addOnSuccessListener(a -> {
                                setResult(RESULT_OK);
                                Toast.makeText(this, "User Rejected", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
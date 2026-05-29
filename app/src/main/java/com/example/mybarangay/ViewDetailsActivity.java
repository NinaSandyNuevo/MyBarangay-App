package com.example.mybarangay;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ViewDetailsActivity extends AppCompatActivity {
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    String docId;
    Button btnApproved, btnRejected, btnInterview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_details);

        docId = getIntent().getStringExtra("docId");
        String currentStatus = getIntent().getStringExtra("status");
        if (currentStatus == null) currentStatus = "Pending";

        TextView tvName   = findViewById(R.id.tvDetailName);
        TextView tvInfo   = findViewById(R.id.tvDetailInfo);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);

        String details = "Age: "          + getIntent().getStringExtra("age") +
                "\nGender: "     + getIntent().getStringExtra("gender") +
                "\nContact: "    + getIntent().getStringExtra("contact") +
                "\nAddress: "    + getIntent().getStringExtra("address") +
                "\nEducation: "  + getIntent().getStringExtra("education") +
                "\nSkill: "      + getIntent().getStringExtra("skill") +
                "\nLicense: "    + getIntent().getStringExtra("license") +
                "\nAvailability: " + getIntent().getStringExtra("workAvailability") +
                "\nSchedule: "   + getIntent().getStringExtra("interviewSchedule");

        tvName.setText(getIntent().getStringExtra("name"));
        tvInfo.setText(details);
        tvStatus.setText("Status: " + currentStatus);


        switch (currentStatus.toLowerCase()) {
            case "approved":
                tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50")); break;
            case "rejected":
                tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336")); break;
            case "for interview":
                tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800")); break;
            default:
                tvStatus.setTextColor(android.graphics.Color.GRAY); break;
        }

        btnApproved  = findViewById(R.id.btnApproved);
        btnRejected  = findViewById(R.id.btnRejected);
        btnInterview = findViewById(R.id.btnInterview);


        if (currentStatus.equalsIgnoreCase("Approved") ||
                currentStatus.equalsIgnoreCase("Rejected")) {
            btnApproved.setVisibility(View.GONE);
            btnRejected.setVisibility(View.GONE);
            btnInterview.setVisibility(View.GONE);

        } else if (currentStatus.equalsIgnoreCase("For Interview")) {
            btnInterview.setVisibility(View.GONE);
            btnApproved.setVisibility(View.VISIBLE);
            btnRejected.setVisibility(View.VISIBLE);

        } else {
            btnApproved.setVisibility(View.VISIBLE);
            btnRejected.setVisibility(View.VISIBLE);
            btnInterview.setVisibility(View.VISIBLE);
        }


        btnApproved.setOnClickListener(v -> showApproveDialog());


        btnRejected.setOnClickListener(v -> showRejectDialog());


        btnInterview.setOnClickListener(v -> updateStatus("For Interview", null));
    }


    private void showApproveDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Approve Application")
                .setMessage("Are you sure you want to approve " +
                        getIntent().getStringExtra("name") + "?")
                .setPositiveButton("Yes, Approve", (dialog, which) -> {
                    updateStatus("Approved", null);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }


    private void showRejectDialog() {

        EditText etReason = new EditText(this);
        etReason.setHint("Enter reason for rejection...");
        etReason.setPadding(40, 20, 40, 20);
        etReason.setMinLines(3);
        etReason.setGravity(android.view.Gravity.TOP);
        etReason.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                        android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        new AlertDialog.Builder(this)
                .setTitle("Reject Application")
                .setMessage("Please provide a reason for rejecting " +
                        getIntent().getStringExtra("name") + ":")
                .setView(etReason)
                .setPositiveButton("Reject", (dialog, which) -> {
                    String reason = etReason.getText().toString().trim();

                    if (reason.isEmpty()) {
                        Toast.makeText(this,
                                "Please enter a reason for rejection.",
                                Toast.LENGTH_SHORT).show();

                        showRejectDialog();
                        return;
                    }

                    updateStatus("Rejected", reason);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

    private void updateStatus(String status, String reason) {
        if (docId == null) return;

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);


        if (reason != null && !reason.isEmpty()) {
            updates.put("rejectionReason", reason);
        }

        db.collection("skills_applications").document(docId)
                .update(updates)
                .addOnSuccessListener(a -> {
                    Toast.makeText(this,
                            "Status updated to: " + status,
                            Toast.LENGTH_SHORT).show();

                    if (status.equalsIgnoreCase("Approved")) {
                        saveToWorkersDirectory();
                    } else {
                        finish();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }


    private void saveToWorkersDirectory() {
        Map<String, Object> worker = new HashMap<>();
        worker.put("name",         getIntent().getStringExtra("name"));
        worker.put("skill",        getIntent().getStringExtra("skill"));
        worker.put("contact",      getIntent().getStringExtra("contact"));
        worker.put("address",      getIntent().getStringExtra("address"));
        worker.put("userId",       getIntent().getStringExtra("userId"));
        worker.put("age",          getIntent().getStringExtra("age"));
        worker.put("gender",       getIntent().getStringExtra("gender"));
        worker.put("approvedDate", System.currentTimeMillis());

        db.collection("workers_directory")
                .document(docId)
                .set(worker)
                .addOnSuccessListener(a -> {
                    Toast.makeText(this,
                            "Saved to Workers Directory!",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error saving: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
}
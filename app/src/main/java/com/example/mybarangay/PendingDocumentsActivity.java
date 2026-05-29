package com.example.mybarangay;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PendingDocumentsActivity extends AppCompatActivity {

    LinearLayout llPendingList;
    FirebaseFirestore db;

    SharedPreferences prefs;
    String officialName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_documents);

        db = FirebaseFirestore.getInstance();
        llPendingList = findViewById(R.id.llPendingList);

        prefs = getSharedPreferences("user", MODE_PRIVATE);
        officialName = prefs.getString("name", "Unknown Official");

        loadDocuments();
    }

    private void loadDocuments() {

        db.collection("document_filing")
                .whereEqualTo("status", "Pending")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {

                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    llPendingList.removeAllViews();

                    if (value == null || value.isEmpty()) {
                        return;
                    }

                    for (DocumentSnapshot doc : value.getDocuments()) {

                        String id = doc.getId();

                        String name = doc.getString("fullName");
                        String type = doc.getString("documentType");
                        String purpose = doc.getString("purpose");

                        Timestamp ts = doc.getTimestamp("timestamp");

                        String status = doc.getString("status");

                        if (status == null || !status.equals("Pending")) {
                            continue;
                        }

                        String time = "";
                        if (ts != null) {
                            time = new SimpleDateFormat(
                                    "MMM dd, yyyy • hh:mm a",
                                    Locale.getDefault()
                            ).format(ts.toDate());
                        }

                        View view = getLayoutInflater()
                                .inflate(R.layout.item_pending_document, llPendingList, false);

                        TextView tvName = view.findViewById(R.id.tvName);
                        TextView tvDocType = view.findViewById(R.id.tvDocType);
                        TextView tvPurpose = view.findViewById(R.id.tvPurpose);
                        TextView tvTime = view.findViewById(R.id.tvTime);
                        TextView tvStatus = view.findViewById(R.id.tvStatus);

                        MaterialButton btnApprove = view.findViewById(R.id.btnApprove);
                        MaterialButton btnReject = view.findViewById(R.id.btnReject);

                        tvName.setText(name != null ? name : "No Name");
                        tvDocType.setText(type != null ? type : "No Type");
                        tvPurpose.setText(purpose != null ? purpose : "No Purpose");
                        tvTime.setText(time);

                        tvStatus.setText("PENDING");
                        tvStatus.setBackgroundColor(getColor(android.R.color.holo_orange_dark));

                        btnApprove.setEnabled(true);
                        btnReject.setEnabled(true);


                        btnApprove.setOnClickListener(v -> {

                            Timestamp now = Timestamp.now();

                            long twoDaysInMillis = 2L * 24 * 60 * 60 * 1000;
                            Timestamp getOn = new Timestamp(
                                    new java.util.Date(System.currentTimeMillis() + twoDaysInMillis)
                            );

                            Map<String, Object> update = new HashMap<>();
                            update.put("status", "Approved");
                            update.put("approvedBy", officialName);
                            update.put("approvedAt", Timestamp.now());
                            update.put("getOn", getOn);

                            db.collection("document_filing")
                                    .document(id)
                                    .update(update)
                                    .addOnSuccessListener(a -> {
                                        Toast.makeText(this, "Approved", Toast.LENGTH_SHORT).show();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Approve failed", Toast.LENGTH_SHORT).show()
                                    );
                        });


                        btnReject.setOnClickListener(v -> {

                            EditText input = new EditText(this);
                            input.setHint("Enter rejection reason");

                            new AlertDialog.Builder(this)
                                    .setTitle("Reject Document")
                                    .setView(input)
                                    .setPositiveButton("Reject", (dialog, which) -> {

                                        String reason = input.getText().toString().trim();

                                        if (reason.isEmpty()) {
                                            Toast.makeText(this, "Reason required", Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        Map<String, Object> update = new HashMap<>();
                                        update.put("status", "Rejected");
                                        update.put("rejectedBy", officialName);
                                        update.put("rejectedAt", Timestamp.now());
                                        update.put("rejectionReason", reason);

                                        db.collection("document_filing")
                                                .document(id)
                                                .update(update)
                                                .addOnSuccessListener(a -> {
                                                    Toast.makeText(this, "Rejected", Toast.LENGTH_SHORT).show();
                                                })
                                                .addOnFailureListener(e ->
                                                        Toast.makeText(this, "Reject failed", Toast.LENGTH_SHORT).show()
                                                );
                                    })
                                    .setNegativeButton("Cancel", null)
                                    .show();

                        });

                        llPendingList.addView(view);
                    }
                });
    }
}
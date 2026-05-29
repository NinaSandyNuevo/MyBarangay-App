package com.example.mybarangay;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class RecordsActivity extends AppCompatActivity {

    LinearLayout llRecordsList;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        db = FirebaseFirestore.getInstance();

        llRecordsList = findViewById(R.id.llRecordsList);

        loadRecords();
    }

    private void loadRecords() {

        db.collection("document_filing")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {

                    llRecordsList.removeAllViews();

                    if (value == null) return;

                    for (DocumentSnapshot doc : value) {

                        String status = doc.getString("status");

                        if (status == null) continue;


                        if (!status.equalsIgnoreCase("Approved") &&
                                !status.equalsIgnoreCase("Rejected")) {
                            continue;
                        }

                        String name = doc.getString("fullName");
                        String type = doc.getString("documentType");
                        String purpose = doc.getString("purpose");

                        String approvedBy = doc.getString("approvedBy");
                        String rejectedBy = doc.getString("rejectedBy");
                        String rejectionReason = doc.getString("rejectionReason");

                        Timestamp approvedAt = doc.getTimestamp("approvedAt");
                        Timestamp rejectedAt = doc.getTimestamp("rejectedAt");

                        View view = getLayoutInflater()
                                .inflate(R.layout.item_document_record, llRecordsList, false);

                        TextView tvName = view.findViewById(R.id.tvName);
                        TextView tvDocType = view.findViewById(R.id.tvDocType);
                        TextView tvPurpose = view.findViewById(R.id.tvPurpose);
                        TextView tvStatus = view.findViewById(R.id.tvStatus);
                        TextView tvActionBy = view.findViewById(R.id.tvActionBy);
                        TextView tvReason = view.findViewById(R.id.tvReason);
                        TextView tvDate = view.findViewById(R.id.tvDate);

                        tvName.setText(name);
                        tvDocType.setText("Document: " + type);
                        tvPurpose.setText("Purpose: " + purpose);

                        tvStatus.setText(status.toUpperCase());

                        if (status.equalsIgnoreCase("Approved")) {

                            tvStatus.setTextColor(getColor(android.R.color.holo_green_dark));

                            tvActionBy.setText("Approved by: " + approvedBy);

                            if (approvedAt != null) {
                                String date = new SimpleDateFormat(
                                        "MMM dd, yyyy",
                                        Locale.getDefault()
                                ).format(approvedAt.toDate());

                                tvDate.setText("Get By: " + date);
                            }

                            tvReason.setVisibility(View.GONE);

                        } else {

                            tvStatus.setTextColor(getColor(android.R.color.holo_red_dark));

                            tvActionBy.setText("Rejected by: " + rejectedBy);

                            tvReason.setVisibility(View.VISIBLE);
                            tvReason.setText("Reason: " + rejectionReason);

                            if (rejectedAt != null) {
                                String date = new SimpleDateFormat(
                                        "MMM dd, yyyy",
                                        Locale.getDefault()
                                ).format(rejectedAt.toDate());

                                tvDate.setText("Rejected At: " + date);
                            }
                        }

                        llRecordsList.addView(view);
                    }
                });
    }
}
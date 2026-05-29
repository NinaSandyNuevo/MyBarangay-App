package com.example.mybarangay;

import android.content.SharedPreferences;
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

public class MemberDocumentsActivity extends AppCompatActivity {

    LinearLayout llList;
    TextView tvEmpty;

    FirebaseFirestore db;

    SharedPreferences prefs;
    String currentUserName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_documents);

        db = FirebaseFirestore.getInstance();

        llList = findViewById(R.id.llMemberList);
        tvEmpty = findViewById(R.id.tvEmpty);

        prefs = getSharedPreferences("user", MODE_PRIVATE);

        currentUserName = prefs.getString("name", "Unknown");

        loadDocuments();
    }

    private void loadDocuments() {

        db.collection("document_filing")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {


                    llList.removeAllViews();




                    if (error != null) {

                        TextView t = new TextView(this);
                        t.setText("ERROR: " + error.getMessage());
                        t.setPadding(20, 20, 20, 20);

                        llList.addView(t);
                        return;
                    }

                    // EMPTY
                    if (value == null || value.isEmpty()) {

                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvEmpty.setVisibility(View.GONE);

                    boolean found = false;


                    for (DocumentSnapshot doc : value.getDocuments()) {

                        String name = safe(doc.getString("fullName"));


                        if (!name.trim().equalsIgnoreCase(currentUserName.trim())) {
                            continue;
                        }

                        found = true;

                        String type = safe(doc.getString("documentType"));
                        String purpose = safe(doc.getString("purpose"));
                        String status = safe(doc.getString("status"));

                        String approvedBy = doc.getString("approvedBy");
                        String rejectedBy = doc.getString("rejectedBy");
                        String rejectionReason = doc.getString("rejectionReason");

                        Timestamp approvedAt = doc.getTimestamp("approvedAt");
                        Timestamp ts = doc.getTimestamp("timestamp");

                        String time = "No date";

                        if (ts != null) {

                            time = new SimpleDateFormat(
                                    "MMM dd, yyyy • hh:mm a",
                                    Locale.getDefault()
                            ).format(ts.toDate());
                        }

                        String getBy = "";

                        if (approvedAt != null) {

                            getBy = "Get by: " +
                                    new SimpleDateFormat(
                                            "MMM dd, yyyy",
                                            Locale.getDefault()
                                    ).format(approvedAt.toDate());
                        }

                        View view = getLayoutInflater()
                                .inflate(
                                        R.layout.item_member_document,
                                        llList,
                                        false
                                );

                        TextView tvName = view.findViewById(R.id.tvName);
                        TextView tvDocType = view.findViewById(R.id.tvDocType);
                        TextView tvPurpose = view.findViewById(R.id.tvPurpose);
                        TextView tvTime = view.findViewById(R.id.tvTime);
                        TextView tvStatus = view.findViewById(R.id.tvStatus);
                        TextView tvApprovedBy = view.findViewById(R.id.tvApprovedBy);
                        TextView tvGetBy = view.findViewById(R.id.tvGetBy);

                        tvName.setText(name);
                        tvDocType.setText(type);
                        tvPurpose.setText(purpose);
                        tvTime.setText(time);


                        switch (status.toLowerCase()) {

                            case "approved":

                                tvStatus.setText("APPROVED");

                                tvStatus.setBackgroundColor(
                                        getColor(R.color.status_approved)
                                );

                                tvStatus.setTextColor(
                                        getColor(android.R.color.white)
                                );

                                tvApprovedBy.setText(
                                        "Approved by: " +
                                                safe(approvedBy)
                                );

                                tvGetBy.setText(getBy);
                                tvGetBy.setVisibility(View.VISIBLE);

                                break;

                            case "rejected":

                                tvStatus.setText("REJECTED");

                                tvStatus.setBackgroundColor(
                                        getColor(R.color.status_rejected)
                                );

                                tvStatus.setTextColor(
                                        getColor(android.R.color.white)
                                );

                                tvApprovedBy.setText(
                                        "Rejected by: " +
                                                safe(rejectedBy)
                                );

                                tvGetBy.setText(
                                        "Reason: " +
                                                safe(rejectionReason)
                                );

                                tvGetBy.setVisibility(View.VISIBLE);

                                break;

                            default:

                                tvStatus.setText("PENDING");

                                tvStatus.setBackgroundColor(
                                        getColor(R.color.status_pending)
                                );

                                tvStatus.setTextColor(
                                        getColor(android.R.color.white)
                                );

                                tvApprovedBy.setText("Waiting for approval");

                                tvGetBy.setVisibility(View.GONE);

                                break;
                        }

                        llList.addView(view);
                    }

                    // NO MATCHING USER DOCS
                    if (!found) {

                        tvEmpty.setVisibility(View.VISIBLE);
                    }
                });
    }

    // SAFE NULL HANDLER
    private String safe(String value) {

        if (value == null || value.trim().isEmpty()) {
            return "N/A";
        }

        return value;
    }
}
package com.example.mybarangay;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class OfficialAlertsActivity extends AppCompatActivity {

    LinearLayout llAlertsList;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_official_alerts);

        db = FirebaseFirestore.getInstance();

        llAlertsList = findViewById(R.id.llAlertsList);

        loadAlerts();
    }

    private void loadAlerts() {

        db.collection("emergency_alerts")
                .whereEqualTo("status", "Pending")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {

                    if (error != null || value == null) return;

                    llAlertsList.removeAllViews();

                    if (value.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("No Active Alerts");
                        empty.setPadding(20, 20, 20, 20);
                        llAlertsList.addView(empty);
                        return;
                    }

                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : value) {

                        String sender = doc.getString("senderName");
                        String message = doc.getString("message");
                        String docId = doc.getId();

                        if (sender == null) sender = "Unknown Member";

                        View view = getLayoutInflater().inflate(
                                R.layout.item_alert,
                                llAlertsList,
                                false
                        );

                        TextView tvSender = view.findViewById(R.id.tvSender);
                        TextView tvMessage = view.findViewById(R.id.tvMessage);
                        TextView tvTime = view.findViewById(R.id.tvTime);
                        Button btnHelp = view.findViewById(R.id.btnHelp);

                        tvSender.setText("🚨 " + sender);
                        tvMessage.setText(message);

                        com.google.firebase.Timestamp ts = doc.getTimestamp("timestamp");

                        if (ts != null) {
                            java.text.SimpleDateFormat sdf =
                                    new java.text.SimpleDateFormat(
                                            "MMM dd • hh:mm a",
                                            java.util.Locale.getDefault()
                                    );
                            tvTime.setText(sdf.format(ts.toDate()));
                        }

                        // ================= RESOLVE BUTTON =================
                        btnHelp.setOnClickListener(v -> {

                            db.collection("emergency_alerts")
                                    .document(docId)
                                    .update("status", "Resolved")
                                    .addOnSuccessListener(unused -> {
                                        // optional instant remove (Firestore listener already handles it)
                                        llAlertsList.removeView(view);
                                    });

                        });

                        llAlertsList.addView(view);
                    }
                });
    }
}
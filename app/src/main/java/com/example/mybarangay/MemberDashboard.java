package com.example.mybarangay;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import com.google.firebase.auth.FirebaseAuth;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class MemberDashboard extends AppCompatActivity {

    TextView tvHelloName;
    LinearLayout llAnnouncementsList;
    LinearLayout llAlertsList;
    TextView tvEmptyAnnouncements;
    LinearLayout btnApplySkills;
    ImageView ivProfile;
    ImageView btnLogout;
    FirebaseFirestore db;
    String userName;
    String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_dashboard);

        db = FirebaseFirestore.getInstance();

        SharedPreferences sharedPref = getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sharedPref.getString("uid", null);
        String savedName = sharedPref.getString("name", "Member");

        if (currentUserId == null) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(MemberDashboard.this, LoginPage.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        tvHelloName          = findViewById(R.id.tvHelloName);
        llAnnouncementsList  = findViewById(R.id.llAnnouncementsList);
        llAlertsList         = findViewById(R.id.llAlertsList);
        tvEmptyAnnouncements = findViewById(R.id.tvEmptyAnnouncements);
        TextView tvViewAll   = findViewById(R.id.tvViewAllAnnouncements);
        ivProfile            = findViewById(R.id.ivProfile);
        btnLogout            = findViewById(R.id.btnLogout);


        if (tvViewAll != null) {
            tvViewAll.setOnClickListener(v -> {
                Intent intent = new Intent(MemberDashboard.this, AllAnnouncementsMember.class);
                startActivity(intent);
            });
        }

        userName = getIntent().getStringExtra("USER_NAME");
        if (userName == null || userName.trim().isEmpty()) {
            userName = savedName;
        }
        tvHelloName.setText("Hello, " + userName);


        findViewById(R.id.cvSos).setOnClickListener(v -> {
            Intent intent = new Intent(MemberDashboard.this, EmergencySOS.class);
            intent.putExtra("USER_NAME", userName);
            startActivity(intent);
        });


        LinearLayout btnFindSkills = findViewById(R.id.btnFindSkills);
        if (btnFindSkills != null) {
            btnFindSkills.setOnClickListener(v -> {
                startActivity(new Intent(MemberDashboard.this, FindSkills.class));
            });
        }



        findViewById(R.id.btnDocuments).setOnClickListener(v -> {
            Intent intent = new Intent(MemberDashboard.this, DocumentFiling.class);
            intent.putExtra("USER_NAME", userName);
            startActivity(intent);
        });

        btnApplySkills = findViewById(R.id.btnApplySkills);
        if (btnApplySkills != null) {
            btnApplySkills.setOnClickListener(v -> {
                Intent intent = new Intent(MemberDashboard.this, ApplySkills.class);
                intent.putExtra("USER_NAME", userName);
                startActivity(intent);
            });
        }


        LinearLayout btnBookings = findViewById(R.id.btnBookings);
        if (btnBookings != null) {
            btnBookings.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(MemberDashboard.this, MyBookings.class);
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(MemberDashboard.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            });
        }


        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                sharedPref.edit().clear().apply();
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MemberDashboard.this, LoginPage.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

        loadAnnouncements();
        loadAlerts();
    }

    private void loadAlerts() {
        db.collection("emergency_alerts")
                .whereEqualTo("status", "Pending")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (llAlertsList == null) return;
                    llAlertsList.removeAllViews();

                    if (value == null || value.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("No active alerts");
                        empty.setPadding(20, 20, 20, 20);
                        llAlertsList.addView(empty);
                        return;
                    }

                    for (DocumentSnapshot doc : value) {
                        String message = doc.getString("message");
                        String sender  = doc.getString("senderName");
                        if (sender == null || sender.trim().isEmpty()) sender = "Unknown Member";

                        Timestamp ts = doc.getTimestamp("timestamp");
                        String time  = "Just now";
                        if (ts != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat(
                                    "MMM dd • hh:mm a", Locale.getDefault());
                            time = sdf.format(ts.toDate());
                        }

                        TextView alert = new TextView(this);
                        alert.setText("🚨 " + sender + "\n\n" + message + "\n\n" + time);
                        alert.setTextSize(14);
                        alert.setPadding(25, 25, 25, 25);
                        llAlertsList.addView(alert);
                    }
                });
    }

    private void loadAnnouncements() {
        db.collection("announcements")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(3)
                .addSnapshotListener((value, error) -> {
                    if (llAnnouncementsList == null) return;
                    llAnnouncementsList.removeAllViews();

                    if (value == null || value.isEmpty()) {
                        if (tvEmptyAnnouncements != null)
                            tvEmptyAnnouncements.setVisibility(View.VISIBLE);
                        return;
                    }

                    if (tvEmptyAnnouncements != null)
                        tvEmptyAnnouncements.setVisibility(View.GONE);

                    for (QueryDocumentSnapshot doc : value) {
                        String title    = doc.getString("title");
                        String message  = doc.getString("message");
                        String postedBy = doc.getString("postedName");
                        if (postedBy == null || postedBy.isEmpty())
                            postedBy = "Barangay Official";

                        Timestamp ts = doc.getTimestamp("timestamp");
                        String formattedTime = "";
                        if (ts != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat(
                                    "MMM dd, yyyy • hh:mm a", Locale.getDefault());
                            formattedTime = sdf.format(ts.toDate());
                        }

                        View view = getLayoutInflater().inflate(
                                R.layout.item_announcement, llAnnouncementsList, false);

                        TextView t1 = view.findViewById(R.id.tvTitle);
                        TextView t2 = view.findViewById(R.id.tvMessage);
                        TextView t3 = view.findViewById(R.id.tvPostedBy);
                        TextView t4 = view.findViewById(R.id.tvTimestamp);

                        if (t1 != null) t1.setText(title != null ? title : "Announcement");
                        if (t2 != null) t2.setText(message != null ? message : "");
                        if (t3 != null) t3.setText("By: " + postedBy);
                        if (t4 != null) t4.setText(formattedTime);

                        llAnnouncementsList.addView(view);
                    }
                });
    }
}
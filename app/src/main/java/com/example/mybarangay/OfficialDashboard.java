package com.example.mybarangay;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import android.widget.ImageView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class OfficialDashboard extends AppCompatActivity {

    FirebaseFirestore db;

    CardView cardVerifyMembers, cardResidents, cardPostAnnouncement, cardAlerts, cardSkillsApplication;
    TextView tvPendingCount, tvResidentsCount, tvAlertsCount, tvPendingDocsCount, tvSkillsApplyCount;

    LinearLayout llAnnouncementsList;
    TextView tvEmptyAnnouncements;
    LinearLayout btnRecords, btnConfirmSkills;
    CardView cardPendingDocs;
    LinearLayout btnFind, btnBook;
    ImageView btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_official_dashboard);

        db = FirebaseFirestore.getInstance();


        btnFind = findViewById(R.id.btnFind);
        btnBook = findViewById(R.id.btnBook);
        cardPendingDocs = findViewById(R.id.cardPendingDocs);
        btnRecords = findViewById(R.id.btnRecords);
        btnConfirmSkills = findViewById(R.id.btnConfirmSkills);
        btnLogout = findViewById(R.id.btnLogout);

        cardVerifyMembers = findViewById(R.id.cardVerifyMembers);
        cardResidents = findViewById(R.id.cardResidents);
        cardPostAnnouncement = findViewById(R.id.cardPostAnnouncement);
        cardAlerts = findViewById(R.id.cardAlerts);
        cardSkillsApplication = findViewById(R.id.cardSkillsApplication);

        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvResidentsCount = findViewById(R.id.tvResidentsCount);
        tvAlertsCount = findViewById(R.id.tvAlertsCount);
        tvPendingDocsCount = findViewById(R.id.tvPendingDocsCount);
        tvSkillsApplyCount = findViewById(R.id.tvSkillsApplyCount);

        llAnnouncementsList = findViewById(R.id.llAnnouncementsList);
        tvEmptyAnnouncements = findViewById(R.id.tvEmptyAnnouncements);
        TextView tvViewAll = findViewById(R.id.tvViewAllAnnouncements);


        btnFind.setOnClickListener(v -> {
            Intent intent = new Intent(OfficialDashboard.this, FindSkills.class);
            startActivity(intent);
        });

        btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(OfficialDashboard.this, BookingManagementActivity.class);
            startActivity(intent);
        });

        btnRecords.setOnClickListener(v -> {
            startActivity(new Intent(this, RecordsActivity.class));
        });

        btnConfirmSkills.setOnClickListener(v -> {
            startActivity(new Intent(this, WorkersDirectoryActivity.class));
        });

        cardPendingDocs.setOnClickListener(v -> {
            startActivity(new Intent(this, PendingDocumentsActivity.class));
        });

        cardSkillsApplication.setOnClickListener(v -> {
            startActivity(new Intent(OfficialDashboard.this, SkillsApprovalActivity.class));
        });

        cardPostAnnouncement.setOnClickListener(v ->
                startActivity(new Intent(this, PostAnnouncement.class)));

        cardResidents.setOnClickListener(v ->
                startActivity(new Intent(this, ActiveResidents.class)));

        cardVerifyMembers.setOnClickListener(v ->
                startActivity(new Intent(this, VerifyMembers.class)));

        cardAlerts.setOnClickListener(v ->
                startActivity(new Intent(this, OfficialAlertsActivity.class)));

        tvViewAll.setText(android.text.Html.fromHtml("<u>View All</u>"));
        tvViewAll.setOnClickListener(v ->
                startActivity(new Intent(this, AllAnnouncements.class)));

        // ================= LOGOUT LOGIC =================
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(OfficialDashboard.this, LoginPage.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });


        loadPendingDocsCount();
        loadCounts();
        loadAnnouncements();
        loadAlerts();
        loadPendingMembersCount();
        loadPendingSkillsCount();
    }

    private void loadPendingSkillsCount() {
        db.collection("skills_applications")
                .whereEqualTo("status", "Pending")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) {
                        if (tvSkillsApplyCount != null) {
                            tvSkillsApplyCount.setText("(0) new residents applying");
                        }
                        return;
                    }
                    int count = value.size();
                    if (tvSkillsApplyCount != null) {
                        tvSkillsApplyCount.setText("(" + count + ") new residents applying");
                    }
                });
    }

    private void loadPendingDocsCount() {
        db.collection("document_filing")
                .whereEqualTo("status", "Pending")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) {
                        if (tvPendingDocsCount != null) {
                            tvPendingDocsCount.setText("(0)");
                        }
                        return;
                    }
                    int count = value.size();
                    if (tvPendingDocsCount != null) {
                        tvPendingDocsCount.setText("(" + count + ")");
                    }
                });
    }

    private void loadCounts() {
        db.collection("users")
                .whereEqualTo("verified", true)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) {
                        tvResidentsCount.setText("(0)");
                        return;
                    }
                    tvResidentsCount.setText("(" + value.size() + ")");
                });
    }

    private void loadPendingMembersCount() {
        db.collection("users")
                .whereEqualTo("verified", false)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) {
                        if (tvPendingCount != null) {
                            tvPendingCount.setText("(0)");
                        }
                        return;
                    }
                    int count = value.size();
                    if (tvPendingCount != null) {
                        tvPendingCount.setText("(" + count + ")");
                    }
                });
    }

    private void loadAlerts() {
        db.collection("emergency_alerts")
                .whereEqualTo("status", "Pending")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) {
                        tvAlertsCount.setText("(0)");
                        return;
                    }
                    tvAlertsCount.setText("(" + value.size() + ")");
                });
    }

    private void loadAnnouncements() {
        db.collection("announcements")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading announcements", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    llAnnouncementsList.removeAllViews();

                    if (value == null || value.isEmpty()) {
                        tvEmptyAnnouncements.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvEmptyAnnouncements.setVisibility(View.GONE);

                    int count = 0;

                    for (QueryDocumentSnapshot doc : value) {
                        if (count >= 3) break;

                        String title = doc.getString("title");
                        String message = doc.getString("message");
                        String postedName = doc.getString("postedName");

                        if (postedName == null || postedName.isEmpty()) {
                            postedName = "Barangay Official";
                        }

                        com.google.firebase.Timestamp ts = doc.getTimestamp("timestamp");
                        String formattedTime = "No date";

                        if (ts != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault());
                            formattedTime = sdf.format(ts.toDate());
                        }

                        View view = getLayoutInflater().inflate(R.layout.item_announcement, llAnnouncementsList, false);

                        TextView t1 = view.findViewById(R.id.tvTitle);
                        TextView t2 = view.findViewById(R.id.tvMessage);
                        TextView t3 = view.findViewById(R.id.tvPostedBy);
                        TextView t4 = view.findViewById(R.id.tvTimestamp);

                        t1.setText(title != null ? title : "Announcement");
                        t2.setText(message != null ? message : "");
                        t3.setText("By: " + postedName);
                        t4.setText(formattedTime);

                        llAnnouncementsList.addView(view);
                        count++;
                    }
                });
    }
}
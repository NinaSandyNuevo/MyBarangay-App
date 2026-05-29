package com.example.mybarangay;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class AllAnnouncementsMember extends AppCompatActivity {

    LinearLayout llAnnouncementsList;
    TextView tvEmpty;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_announcements_member);

        db = FirebaseFirestore.getInstance();

        llAnnouncementsList = findViewById(R.id.llAnnouncementsList);
        tvEmpty = findViewById(R.id.tvEmpty);

        loadAllAnnouncements();
    }

    private void loadAllAnnouncements() {

        db.collection("announcements")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {

                    llAnnouncementsList.removeAllViews();

                    if (error != null || value == null || value.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvEmpty.setVisibility(View.GONE);

                    for (QueryDocumentSnapshot doc : value) {

                        String title = doc.getString("title");
                        String message = doc.getString("message");
                        String postedName = doc.getString("postedName");

                        if (postedName == null) postedName = "Barangay Official";

                        com.google.firebase.Timestamp ts = doc.getTimestamp("timestamp");

                        String formattedTime = "";
                        if (ts != null) {
                            java.text.SimpleDateFormat sdf =
                                    new java.text.SimpleDateFormat(
                                            "MMM dd, yyyy • hh:mm a",
                                            java.util.Locale.getDefault()
                                    );
                            formattedTime = sdf.format(ts.toDate());
                        }

                        Boolean edited = doc.getBoolean("edited");
                        if (edited != null && edited) {
                            formattedTime = "Edited • " + formattedTime;
                        }

                        View view = getLayoutInflater().inflate(
                                R.layout.item_announcement,
                                llAnnouncementsList,
                                false
                        );

                        TextView t1 = view.findViewById(R.id.tvTitle);
                        TextView t2 = view.findViewById(R.id.tvMessage);
                        TextView t3 = view.findViewById(R.id.tvPostedBy);
                        TextView t4 = view.findViewById(R.id.tvTimestamp);

                        t1.setText(title != null ? title : "Announcement");
                        t2.setText(message != null ? message : "");
                        t3.setText("By: " + postedName);
                        t4.setText(formattedTime);

                        llAnnouncementsList.addView(view);
                    }
                });
    }
}
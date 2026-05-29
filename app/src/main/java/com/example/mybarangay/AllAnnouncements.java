package com.example.mybarangay;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import android.content.Intent;
import java.util.Locale;

public class AllAnnouncements extends AppCompatActivity {

    LinearLayout llAnnouncementsList;
    TextView tvEmpty;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_announcements);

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

                    if (value == null || value.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvEmpty.setVisibility(View.GONE);

                    for (QueryDocumentSnapshot doc : value) {


                        String docId = doc.getId();
                        String title = doc.getString("title");
                        String message = doc.getString("message");
                        String postedName = doc.getString("postedName");

                        if (postedName == null) postedName = "Barangay Official";

                        com.google.firebase.Timestamp ts = doc.getTimestamp("timestamp");

                        String formattedTime = "";

                        if (ts != null) {
                            SimpleDateFormat sdf =
                                    new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault());
                            formattedTime = sdf.format(ts.toDate());
                        }

                        Boolean edited = doc.getBoolean("edited");

                        if (edited != null && edited) {
                            formattedTime = "Edited • " + formattedTime;
                        }

                        View view = getLayoutInflater().inflate(
                                R.layout.item_announcement_admin,
                                llAnnouncementsList,
                                false
                        );

                        TextView t1 = view.findViewById(R.id.tvTitle);
                        TextView t2 = view.findViewById(R.id.tvMessage);
                        TextView t3 = view.findViewById(R.id.tvPostedBy);
                        TextView t4 = view.findViewById(R.id.tvTimestamp);

                        TextView btnDelete = view.findViewById(R.id.btnDelete);
                        TextView btnEdit = view.findViewById(R.id.btnEdit);

                        t1.setText(title != null ? title : "Announcement");
                        t2.setText(message != null ? message : "");
                        t3.setText("By: " + postedName);
                        t4.setText(formattedTime);


                        btnDelete.setOnClickListener(v -> {

                            new AlertDialog.Builder(AllAnnouncements.this)
                                    .setTitle("Delete Announcement")
                                    .setMessage("Are you sure you want to delete this announcement?")
                                    .setPositiveButton("Yes", (dialog, which) -> {

                                        db.collection("announcements")
                                                .document(docId)
                                                .delete()
                                                .addOnSuccessListener(unused ->
                                                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
                                                );
                                    })
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        });

                        btnEdit.setOnClickListener(v -> {

                            Intent intent = new Intent(AllAnnouncements.this, EditAnnouncement.class);
                            intent.putExtra("docId", docId);
                            intent.putExtra("title", title);
                            intent.putExtra("message", message);

                            startActivity(intent);
                        });

                        llAnnouncementsList.addView(view);
                    }
                });
    }
}
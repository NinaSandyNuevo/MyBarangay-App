package com.example.mybarangay;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class PostAnnouncement extends AppCompatActivity {

    TextInputEditText etAnnouncementContent;
    MaterialButton btnPost, btnCancel;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_announcement);

        db = FirebaseFirestore.getInstance();

        etAnnouncementContent = findViewById(R.id.etAnnouncementContent);
        btnPost = findViewById(R.id.btnPost);
        btnCancel = findViewById(R.id.btnCancel);

        btnCancel.setOnClickListener(v -> finish());

        btnPost.setOnClickListener(v -> postAnnouncement());
    }

    private void postAnnouncement() {

        String message = etAnnouncementContent.getText() != null
                ? etAnnouncementContent.getText().toString().trim()
                : "";

        if (TextUtils.isEmpty(message)) {
            etAnnouncementContent.setError("Enter announcement");
            return;
        }

        String postedName = getSharedPreferences("user", MODE_PRIVATE)
                .getString("name", "Unknown");

        Map<String, Object> announcement = new HashMap<>();
        announcement.put("title", "Barangay Announcement");
        announcement.put("message", message);
        announcement.put("postedName", postedName);
        announcement.put("timestamp", Timestamp.now());
        announcement.put("edited", false);


        btnPost.setEnabled(false);
        btnPost.setText("Posted");

        btnPost.setBackgroundTintList(
                ContextCompat.getColorStateList(this, android.R.color.darker_gray)
        );

        db.collection("announcements")
                .add(announcement)
                .addOnSuccessListener(doc -> {
                    Toast.makeText(this, "Posted Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnPost.setEnabled(true);
                    btnPost.setText("Post");

                    Toast.makeText(this,
                            "Failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
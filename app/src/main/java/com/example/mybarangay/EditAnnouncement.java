package com.example.mybarangay;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.Timestamp;

import java.util.HashMap;

public class EditAnnouncement extends AppCompatActivity {

    EditText etTitle, etMessage;
    Button btnUpdate;

    FirebaseFirestore db;
    String docId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_announcement);

        db = FirebaseFirestore.getInstance();

        etTitle = findViewById(R.id.etTitle);
        etMessage = findViewById(R.id.etMessage);
        btnUpdate = findViewById(R.id.btnUpdate);

        Intent intent = getIntent();
        docId = intent.getStringExtra("docId");

        etTitle.setText(intent.getStringExtra("title"));
        etMessage.setText(intent.getStringExtra("message"));

        btnUpdate.setOnClickListener(v -> updateAnnouncement());
    }

    private void updateAnnouncement() {

        if (docId == null || docId.isEmpty()) {
            Toast.makeText(this, "Missing document ID", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = etTitle.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> map = new HashMap<>();
        map.put("title", title);
        map.put("message", message);
        map.put("timestamp", Timestamp.now());
        map.put("edited", true);


        btnUpdate.setEnabled(false);

        db.collection("announcements")
                .document(docId)
                .set(map, SetOptions.merge())
                .addOnCompleteListener(task -> {

                    btnUpdate.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();


                        finish();

                    } else {
                        Toast.makeText(this,
                                "Failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
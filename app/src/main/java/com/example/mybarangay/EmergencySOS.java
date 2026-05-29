package com.example.mybarangay;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EmergencySOS extends AppCompatActivity {

    EditText etEmergency;
    Button btnSendSOS;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_sos);

        db = FirebaseFirestore.getInstance();

        etEmergency = findViewById(R.id.etEmergency);
        btnSendSOS = findViewById(R.id.btnSendSOS);

        // ✅ BEST FIX: use SharedPreferences instead of only Intent
        String senderName = getSharedPreferences("user", MODE_PRIVATE)
                .getString("name", "Unknown User");

        btnSendSOS.setOnClickListener(v -> {

            String emergencyText = etEmergency.getText().toString().trim();

            if (emergencyText.isEmpty()) {
                etEmergency.setError("Required");
                return;
            }

            Map<String, Object> sos = new HashMap<>();
            sos.put("message", emergencyText);
            sos.put("senderName", senderName);
            sos.put("timestamp", Timestamp.now());
            sos.put("status", "Pending"); // ✅ Swak na sa "Pending" na hinahanap ng dashboard mo

            db.collection("emergency_alerts")
                    .add(sos)
                    .addOnSuccessListener(doc -> {
                        Toast.makeText(
                                this,
                                "SOS Sent Successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        // ✅ BACK TO DASHBOARD CLEANLY
                        Intent intent = new Intent(EmergencySOS.this, MemberDashboard.class);
                        intent.putExtra("USER_NAME", senderName);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        // KUNG MAG-ERROR MAN, SASABIHIN NG APP KUNG BAKIT AT HINDI LANG MAGHAHANG
                        Toast.makeText(this, "Failed to send SOS: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }); // ✅ FIXED: Dito banda may kulang na closing tags kanina sa code mo
    }
}
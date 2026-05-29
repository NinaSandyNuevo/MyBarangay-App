package com.example.mybarangay;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginPage extends AppCompatActivity {

    EditText etBarangayCode, etMemberId;
    Button btnSignIn;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_page);

        db = FirebaseFirestore.getInstance();
        etBarangayCode = findViewById(R.id.etBarangayCode);
        etMemberId = findViewById(R.id.etMemberId);
        btnSignIn = findViewById(R.id.btnSignIn);

        btnSignIn.setOnClickListener(v -> {
            String barangayCode = etBarangayCode.getText().toString().trim();
            String memberId = etMemberId.getText().toString().trim();

            if (barangayCode.isEmpty() || memberId.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            db.collection("users")
                    .whereEqualTo("barangayCode", barangayCode)
                    .whereEqualTo("memberID", memberId)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                String role = doc.getString("role");
                                String status = doc.getString("status");
                                Boolean verified = doc.getBoolean("verified");
                                String name = doc.getString("name");

                                if (name == null) name = "User";

                                // CHECK KUNG VERIFIED
                                if (verified == null || !verified) {
                                    Toast.makeText(this, "Account not verified yet. Please wait for approval.", Toast.LENGTH_LONG).show();
                                    return;
                                }

                                // CHECK KUNG ACTIVE ANG STATUS
                                if (status == null || !status.equalsIgnoreCase("active")) {
                                    Toast.makeText(this, "Account not active", Toast.LENGTH_LONG).show();
                                    return;
                                }

                                // I-SAVE ANG ROLE SA SHAREDPREFERENCES
                                getSharedPreferences("user", MODE_PRIVATE)
                                        .edit()
                                        .putString("uid", doc.getId())
                                        .putString("name", name)
                                        .putString("role", role)  // IDAGDAG ITO
                                        .apply();

                                if (role != null && role.equalsIgnoreCase("Official")) {
                                    startActivity(new Intent(this, OfficialDashboard.class));
                                    finish();
                                } else if (role != null && role.equalsIgnoreCase("Member")) {
                                    Intent intent = new Intent(this, MemberDashboard.class);
                                    intent.putExtra("USER_NAME", name);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    Toast.makeText(this, "Role not defined", Toast.LENGTH_SHORT).show();
                                }
                            }
                        } else {
                            Toast.makeText(this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
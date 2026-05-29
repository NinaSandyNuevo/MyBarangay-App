package com.example.mybarangay;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.*;

public class WorkerBookingActivity extends AppCompatActivity {

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String currentUserId;
    private String currentUserName;
    private String currentUserRole;  // BAGO: para malaman kung Official o Member

    private String workerId, workerUserId, workerName, workerSkill;
    private List<String> availableDays = new ArrayList<>();

    private EditText etDay, etAddress, etNotes;
    private Button btnSubmitBooking;
    private String selectedDay = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worker_booking);

        SharedPreferences sharedPref = getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sharedPref.getString("uid", null);
        currentUserName = sharedPref.getString("name", "Resident");
        currentUserRole = sharedPref.getString("role", "Member");  // BAGO: kunin ang role

        if (currentUserId == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, LoginPage.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        workerId = getIntent().getStringExtra("workerId");
        workerUserId = getIntent().getStringExtra("workerUserId");
        workerName = getIntent().getStringExtra("workerName");
        workerSkill = getIntent().getStringExtra("workerSkill");

        if (workerUserId != null && workerUserId.equals(currentUserId)) {
            Toast.makeText(this, "You cannot book yourself!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        TextView tvWorkerName = findViewById(R.id.tvWorkerNameLabel);
        TextView tvWorkerSkill = findViewById(R.id.tvWorkerSkillLabel);
        if (tvWorkerName != null) tvWorkerName.setText("Worker: " + workerName);
        if (tvWorkerSkill != null) tvWorkerSkill.setText("Skill: " + workerSkill);

        etDay = findViewById(R.id.etBookingDay);
        etAddress = findViewById(R.id.etServiceAddress);
        etNotes = findViewById(R.id.etNotes);
        btnSubmitBooking = findViewById(R.id.btnSubmitBooking);

        loadWorkerAvailableDays();

        btnSubmitBooking.setOnClickListener(v -> showBookingConfirmationDialog());
    }

    private void loadWorkerAvailableDays() {
        db.collection("skills_applications").document(workerId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        availableDays = (List<String>) doc.get("workAvailability");
                        if (availableDays == null || availableDays.isEmpty()) {
                            availableDays = Arrays.asList("Monday", "Tuesday", "Wednesday", "Thursday", "Friday");
                        }

                        etDay.setOnClickListener(v -> showDayPicker());
                        etDay.setHint("Tap to select day (Available: " + android.text.TextUtils.join(", ", availableDays) + ")");
                    } else {
                        availableDays = Arrays.asList("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
                        etDay.setOnClickListener(v -> showDayPicker());
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading availability: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    availableDays = Arrays.asList("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
                    etDay.setOnClickListener(v -> showDayPicker());
                });
    }

    private void showDayPicker() {
        if (availableDays == null || availableDays.isEmpty()) {
            Toast.makeText(this, "No available days for this worker", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] daysArray = availableDays.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle("Select Available Day")
                .setItems(daysArray, (dialog, which) -> {
                    selectedDay = daysArray[which];
                    etDay.setText(selectedDay);
                })
                .show();
    }

    private void showBookingConfirmationDialog() {
        String address = etAddress.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (selectedDay.isEmpty()) {
            Toast.makeText(this, "Please select a day", Toast.LENGTH_SHORT).show();
            return;
        }

        if (address.isEmpty()) {
            Toast.makeText(this, "Please enter service address", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirm Booking")
                .setMessage("Book " + workerName + " on " + selectedDay + "?\n\nAddress: " + address)
                .setPositiveButton("Yes, Book Now", (dialog, which) -> {
                    btnSubmitBooking.setEnabled(false);
                    btnSubmitBooking.setText("Saving...");
                    submitBookingToFirestore(address, notes);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void submitBookingToFirestore(String address, String notes) {
        Map<String, Object> booking = new HashMap<>();
        booking.put("workerId", workerId);
        booking.put("workerUserId", workerUserId);
        booking.put("workerName", workerName);
        booking.put("skill", workerSkill);
        booking.put("clientId", currentUserId);
        booking.put("clientName", currentUserName);
        booking.put("date", selectedDay);
        booking.put("address", address);
        booking.put("notes", notes);
        booking.put("status", "Pending");
        booking.put("createdAt", System.currentTimeMillis());
        booking.put("updatedAt", System.currentTimeMillis());

        db.collection("bookings").add(booking)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Booking saved successfully!", Toast.LENGTH_LONG).show();

                    db.collection("skills_applications").document(workerId)
                            .update("workAvailability", com.google.firebase.firestore.FieldValue.arrayRemove(selectedDay))
                            .addOnSuccessListener(a -> {
                                Toast.makeText(this, "Worker's availability updated", Toast.LENGTH_SHORT).show();
                            });

                    // BALIK SA TAMANG DASHBOARD BASE SA ROLE
                    Intent intent;
                    if ("Official".equalsIgnoreCase(currentUserRole)) {
                        intent = new Intent(WorkerBookingActivity.this, OfficialDashboard.class);
                    } else {
                        intent = new Intent(WorkerBookingActivity.this, MemberDashboard.class);
                    }
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnSubmitBooking.setEnabled(true);
                    btnSubmitBooking.setText("Book Now");
                });
    }
}
package com.example.mybarangay;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkilledWorkerProfileActivity extends AppCompatActivity {

    private SkilledWorker worker;
    private FirebaseFirestore db;
    private String selectedDay = null;
    private String currentUserId = "";

    private Spinner spinnerAvailability;
    private TextView tvSelectedDay, tvBookingStatus;
    private MaterialButton btnBookNow;

    private Map<String, Integer> bookingCountPerDay = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worker_details);

        db = FirebaseFirestore.getInstance();

        spinnerAvailability = findViewById(R.id.spinnerAvailability);
        tvSelectedDay       = findViewById(R.id.tvSelectedDay);
        tvBookingStatus     = findViewById(R.id.tvBookingStatus);
        btnBookNow          = findViewById(R.id.btnBookNow);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());

        String workerId = getIntent().getStringExtra("workerId");
        if (workerId != null) {
            fetchWorkerProfile(workerId);
        } else {
            Toast.makeText(this, "Worker ID missing!", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnBookNow.setOnClickListener(v -> {
            if (selectedDay == null) {
                Toast.makeText(this,
                        "Please select an available day first.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            showConfirmationDialog();
        });
    }

    private void fetchWorkerProfile(String workerId) {
        db.collection("skills_applications").document(workerId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        worker = documentSnapshot.toObject(SkilledWorker.class);

                        if (worker != null) {
                            worker.setId(documentSnapshot.getId());

                            setText(R.id.tvDetailName,      worker.getName());
                            setText(R.id.tvDetailAge,       "Age: " + worker.getAge());
                            setText(R.id.tvDetailGender,    "Gender: " + worker.getGender());
                            setText(R.id.tvDetailContact,   "Contact: " + worker.getContact());
                            setText(R.id.tvDetailAddress,   "Address: " + worker.getAddress());
                            setText(R.id.tvDetailEducation, "Education: " + worker.getEducation());
                            setText(R.id.tvDetailSkill,     worker.getSkill());
                            setText(R.id.tvDetailLicense,   "License: " + worker.getLicense());


                            boolean isMe = worker.getUserId() != null &&
                                    worker.getUserId().equals(currentUserId);

                            if (isMe) {
                                disableBooking("This is your own profile.");
                                return;
                            }

                            if (worker.getWorkAvailability() != null &&
                                    !worker.getWorkAvailability().isEmpty()) {
                                loadBookingCountsThenSetupSpinner(
                                        worker.getWorkAvailability());
                            } else {
                                findViewById(R.id.tvNoAvailability)
                                        .setVisibility(View.VISIBLE);
                                spinnerAvailability.setVisibility(View.GONE);
                                disableBooking("No available days.");
                            }
                        }
                    } else {
                        Toast.makeText(this,
                                "Worker not found.", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                            "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void loadBookingCountsThenSetupSpinner(List<String> availableDays) {
        db.collection("bookings")
                .whereEqualTo("workerId", worker.getUserId())
                .whereEqualTo("status", "Pending")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookingCountPerDay.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String day = doc.getString("selectedTime");
                        if (day != null) {
                            bookingCountPerDay.put(day,
                                    bookingCountPerDay.getOrDefault(day, 0) + 1);
                        }
                    }
                    setupSpinnerWithBookingCheck(availableDays);
                })
                .addOnFailureListener(e ->
                        setupSpinnerWithBookingCheck(availableDays));
    }

    private void setupSpinnerWithBookingCheck(List<String> availableDays) {
        List<String> displayDays   = new ArrayList<>();
        List<String> selectableDays = new ArrayList<>();

        for (String day : availableDays) {
            int count     = bookingCountPerDay.getOrDefault(day, 0);
            int maxPerDay = 1;

            if (count >= maxPerDay) {
                displayDays.add(day + " (Full)");
            } else {
                displayDays.add(day);
                selectableDays.add(day);
            }
        }

        if (selectableDays.isEmpty()) {
            disableBooking("All available days are fully booked.");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, displayDays);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerAvailability.setAdapter(adapter);

        spinnerAvailability.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view,
                                               int position, long id) {
                        String chosen    = availableDays.get(position);
                        int count        = bookingCountPerDay.getOrDefault(chosen, 0);
                        int maxPerDay    = 1;

                        if (count >= maxPerDay) {
                            selectedDay = null;
                            tvSelectedDay.setText("This day is fully booked.");
                            tvSelectedDay.setTextColor(
                                    android.graphics.Color.parseColor("#F44336"));
                            tvSelectedDay.setVisibility(View.VISIBLE);
                            disableBooking("Selected day is fully booked.");
                        } else {
                            selectedDay = chosen;
                            tvSelectedDay.setText("Selected: " + selectedDay);
                            tvSelectedDay.setTextColor(
                                    android.graphics.Color.parseColor("#4CAF50"));
                            tvSelectedDay.setVisibility(View.VISIBLE);
                            enableBooking();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        selectedDay = null;
                        tvSelectedDay.setVisibility(View.GONE);
                    }
                });
    }

    private void disableBooking(String reason) {
        btnBookNow.setEnabled(false);
        btnBookNow.setAlpha(0.5f);
        btnBookNow.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.GRAY));
        tvBookingStatus.setText(reason);
        tvBookingStatus.setVisibility(View.VISIBLE);
    }

    private void enableBooking() {
        btnBookNow.setEnabled(true);
        btnBookNow.setAlpha(1.0f);
        btnBookNow.setBackgroundTintList(null);
        tvBookingStatus.setVisibility(View.GONE);
    }

    private void showConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Booking")
                .setMessage("Mag-book kay " + worker.getName()
                        + " para sa " + worker.getSkill()
                        + " on " + selectedDay + "?")
                .setPositiveButton("Yes, Book Now",
                        (dialog, which) -> saveBookingToFirestore())
                .setNegativeButton("Cancel",
                        (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void saveBookingToFirestore() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        String bookerId = currentUser.getUid();

        db.collection("members").document(bookerId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String bookerName    = documentSnapshot.getString("name");
                    String bookerContact = documentSnapshot.getString("contactNumber");

                    Map<String, Object> booking = new HashMap<>();
                    booking.put("bookerId",      bookerId);
                    booking.put("bookerName",    bookerName    != null ? bookerName    : "Unknown");
                    booking.put("bookerContact", bookerContact != null ? bookerContact : "N/A");
                    booking.put("workerId",      worker.getUserId());
                    booking.put("workerName",    worker.getName());
                    booking.put("skill",         worker.getSkill());
                    booking.put("selectedTime",  selectedDay);
                    booking.put("status",        "Pending");
                    booking.put("timestamp",     Timestamp.now());

                    db.collection("bookings")
                            .add(booking)
                            .addOnSuccessListener(documentReference -> {
                                Toast.makeText(this,
                                        "Booking request sent! Waiting for approval.",
                                        Toast.LENGTH_LONG).show();


                                Intent intent = new Intent(this, MyBookings.class);
                                intent.setFlags(
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                                Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Error: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not fetch your info.",
                                Toast.LENGTH_SHORT).show());
    }

    private void setText(int viewId, String value) {
        TextView tv = findViewById(viewId);
        if (tv != null) tv.setText(value != null ? value : "N/A");
    }
}
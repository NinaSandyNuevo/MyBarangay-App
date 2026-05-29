package com.example.mybarangay;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private SkilledWorker worker;
    private String selectedDay;

    private TextView tvServiceType, tvWorkerName, tvScheduleDetails;
    private MaterialButton btnBookNow, btnViewPending;
    private RecyclerView rvBookingHistory;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        db = FirebaseFirestore.getInstance();

        tvServiceType     = findViewById(R.id.tvServiceType);
        tvWorkerName      = findViewById(R.id.tvRequesterName);
        tvScheduleDetails = findViewById(R.id.tvScheduleDetails);
        btnBookNow        = findViewById(R.id.btnApproveBooking);
        btnViewPending    = findViewById(R.id.btnViewPending);
        rvBookingHistory  = findViewById(R.id.rvBookingHistory);
        rvBookingHistory.setLayoutManager(new LinearLayoutManager(this));

        worker      = (SkilledWorker) getIntent().getSerializableExtra("worker");
        selectedDay = getIntent().getStringExtra("selectedDay");

        if (worker != null) {
            tvServiceType.setText("Service: " + worker.getSkill());
            tvWorkerName.setText("Worker: " + worker.getName());
        }
        if (selectedDay != null) {
            tvScheduleDetails.setText("Date: " + selectedDay);
        }

        // BAGO: Confirmation dialog bago mag-book
        btnBookNow.setOnClickListener(v -> showBookingConfirmationDialog());

        btnViewPending.setOnClickListener(v ->
                startActivity(new Intent(BookingActivity.this, PendingBookingsActivity.class)));

        loadHistory();
    }

    // BAGO: "Are you sure?" dialog
    private void showBookingConfirmationDialog() {
        if (worker == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Confirm Booking")
                .setMessage("Sigurado ka bang gusto mong mag-book kay " + worker.getName()
                        + " para sa " + worker.getSkill()
                        + (selectedDay != null ? " on " + selectedDay : "") + "?")
                .setPositiveButton("Yes, Book Now", (dialog, which) -> saveBookingToFirestore())
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void saveBookingToFirestore() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (worker == null || currentUser == null) return;

        String bookerId = currentUser.getUid();

        // BAGO: Kunin muna ang booker info (name + contact) mula sa members collection
        db.collection("members").document(bookerId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String bookerName    = documentSnapshot.getString("name");
                    String bookerContact = documentSnapshot.getString("contactNumber");

                    // BAGO: Kasama na ang bookerName, bookerContact, at timestamp
                    Map<String, Object> booking = new HashMap<>();
                    booking.put("bookerId",      bookerId);
                    booking.put("bookerName",    bookerName    != null ? bookerName    : "Unknown");
                    booking.put("bookerContact", bookerContact != null ? bookerContact : "N/A");
                    booking.put("workerId",      worker.getId());
                    booking.put("workerName",    worker.getName());
                    booking.put("skill",         worker.getSkill());
                    booking.put("selectedTime",  selectedDay != null ? selectedDay : "");
                    booking.put("status",        "Pending");
                    booking.put("timestamp",     Timestamp.now()); // BAGO: para sa sorting

                    db.collection("bookings")
                            .add(booking)
                            .addOnSuccessListener(documentReference -> {
                                Toast.makeText(this, "Booking request sent!", Toast.LENGTH_SHORT).show();
                                loadHistory();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Could not fetch your info: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadHistory() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;
        String myUid = currentUser.getUid();

        // BAGO: orderBy timestamp descending (newest first)
        db.collection("bookings")
                .whereEqualTo("bookerId", myUid)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Booking> historyList = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Booking b = doc.toObject(Booking.class);
                        b.setBookingId(doc.getId());
                        historyList.add(b);
                    }
                    MyBookingsAdapter adapter = new MyBookingsAdapter(historyList);
                    rvBookingHistory.setAdapter(adapter);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading history", Toast.LENGTH_SHORT).show());
    }
}
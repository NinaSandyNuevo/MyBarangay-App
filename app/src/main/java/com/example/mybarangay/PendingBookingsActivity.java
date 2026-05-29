package com.example.mybarangay;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class PendingBookingsActivity extends AppCompatActivity {

    private RecyclerView rvPendingBookings;
    private PendingBookingsAdapter adapter;
    private List<Booking> bookingList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_bookings);

        db = FirebaseFirestore.getInstance();
        rvPendingBookings = findViewById(R.id.rvPendingBookings);
        rvPendingBookings.setLayoutManager(new LinearLayoutManager(this));

        bookingList = new ArrayList<>();

        adapter = new PendingBookingsAdapter(bookingList, true, new PendingBookingsAdapter.BookingActionListener() {
            @Override
            public void onApprove(Booking booking) { approveBooking(booking); }

            @Override
            public void onReject(Booking booking) { rejectBooking(booking); }
        });

        rvPendingBookings.setAdapter(adapter);
        fetchPendingBookings();
    }

    private void fetchPendingBookings() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();


        db.collection("bookings")
                .whereEqualTo("workerUserId", currentUserId)
                .whereEqualTo("status", "Pending")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookingList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Booking booking = document.toObject(Booking.class);
                        if (booking != null) {
                            booking.setBookingId(document.getId());
                            bookingList.add(booking);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void approveBooking(Booking booking) {

        db.collection("bookings").document(booking.getBookingId())
                .update("status", "Approved", "updatedAt", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {

                    db.collection("skills_applications")
                            .whereEqualTo("userId", booking.getWorkerUserId())
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                if (!queryDocumentSnapshots.isEmpty()) {
                                    String skillsDocId = queryDocumentSnapshots.getDocuments().get(0).getId();


                                    String selectedDay = booking.getDate();
                                    if (selectedDay != null && !selectedDay.isEmpty()) {
                                        db.collection("skills_applications").document(skillsDocId)
                                                .update("workAvailability",
                                                        FieldValue.arrayRemove(selectedDay))
                                                .addOnSuccessListener(aVoid2 -> {
                                                    Toast.makeText(this,
                                                            "Booking Approved! Day removed from availability.",
                                                            Toast.LENGTH_SHORT).show();
                                                    fetchPendingBookings();
                                                })
                                                .addOnFailureListener(e ->
                                                        Toast.makeText(this, "Approved but could not update availability: "
                                                                + e.getMessage(), Toast.LENGTH_SHORT).show());
                                    } else {
                                        Toast.makeText(this, "Booking Approved! (No day to remove)", Toast.LENGTH_SHORT).show();
                                        fetchPendingBookings();
                                    }
                                } else {
                                    Toast.makeText(this, "Booking Approved!", Toast.LENGTH_SHORT).show();
                                    fetchPendingBookings();
                                }
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error finding worker profile: "
                                            + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void rejectBooking(Booking booking) {
        db.collection("bookings").document(booking.getBookingId())
                .update("status", "Rejected", "updatedAt", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Booking Rejected.", Toast.LENGTH_SHORT).show();
                    fetchPendingBookings();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
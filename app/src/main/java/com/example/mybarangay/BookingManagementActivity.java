package com.example.mybarangay;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.*;
import java.util.*;

public class BookingManagementActivity extends AppCompatActivity {

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String currentUserId;

    private RecyclerView rvMyBookings, rvHistory;
    private TextView tvNoMyBookings, tvNoHistory;

    private List<Booking> myBookingsList = new ArrayList<>();
    private List<Booking> historyList = new ArrayList<>();

    private MyBookingsAdapter myBookingsAdapter;
    private HistoryAdapter historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_management);


        SharedPreferences sharedPref = getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sharedPref.getString("uid", null);

        if (currentUserId == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        rvMyBookings = findViewById(R.id.rvMyBookings);
        rvHistory = findViewById(R.id.rvHistory);

        tvNoMyBookings = findViewById(R.id.tvNoMyBookings);
        tvNoHistory = findViewById(R.id.tvNoHistory);


        TextView tvRequestsLabel = findViewById(R.id.tvRequestsLabel);
        RecyclerView rvRequestsForMe = findViewById(R.id.rvRequestsForMe);
        TextView tvNoRequestsForMe = findViewById(R.id.tvNoRequestsForMe);

        if (tvRequestsLabel != null) tvRequestsLabel.setVisibility(View.GONE);
        if (rvRequestsForMe != null) rvRequestsForMe.setVisibility(View.GONE);
        if (tvNoRequestsForMe != null) tvNoRequestsForMe.setVisibility(View.GONE);


        rvMyBookings.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setLayoutManager(new LinearLayoutManager(this));


        myBookingsAdapter = new MyBookingsAdapter(myBookingsList);
        historyAdapter = new HistoryAdapter(historyList);

        rvMyBookings.setAdapter(myBookingsAdapter);
        rvHistory.setAdapter(historyAdapter);

        loadMyBookings();
        loadHistory();
    }

    private void loadMyBookings() {

        db.collection("bookings")
                .whereEqualTo("clientId", currentUserId)
                .whereEqualTo("status", "Pending")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    myBookingsList.clear();
                    if (value != null && !value.isEmpty()) {
                        for (DocumentSnapshot doc : value) {
                            Booking b = doc.toObject(Booking.class);
                            if (b != null) {
                                b.setBookingId(doc.getId());
                                myBookingsList.add(b);
                            }
                        }
                        tvNoMyBookings.setVisibility(View.GONE);
                        rvMyBookings.setVisibility(View.VISIBLE);
                    } else {
                        tvNoMyBookings.setVisibility(View.VISIBLE);
                        rvMyBookings.setVisibility(View.GONE);
                    }
                    myBookingsAdapter.notifyDataSetChanged();
                });
    }

    private void loadHistory() {

        db.collection("bookings")
                .whereEqualTo("clientId", currentUserId)
                .whereIn("status", Arrays.asList("Approved", "Rejected", "Cancelled"))
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    historyList.clear();
                    if (value != null && !value.isEmpty()) {
                        for (DocumentSnapshot doc : value) {
                            Booking b = doc.toObject(Booking.class);
                            if (b != null) {
                                b.setBookingId(doc.getId());
                                historyList.add(b);
                            }
                        }
                        tvNoHistory.setVisibility(View.GONE);
                        rvHistory.setVisibility(View.VISIBLE);
                    } else {
                        tvNoHistory.setVisibility(View.VISIBLE);
                        rvHistory.setVisibility(View.GONE);
                    }
                    historyAdapter.notifyDataSetChanged();
                });
    }


    class MyBookingsAdapter extends RecyclerView.Adapter<MyBookingsAdapter.ViewHolder> {
        private List<Booking> bookings;
        MyBookingsAdapter(List<Booking> bookings) { this.bookings = bookings; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_my_bookings_official, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Booking b = bookings.get(position);

            holder.tvWorkerName.setText("Worker: " + (b.getWorkerName() != null ? b.getWorkerName() : "Unknown"));
            holder.tvSkill.setText("Skill: " + (b.getSkill() != null ? b.getSkill() : "N/A"));
            holder.tvDate.setText("Day: " + (b.getDate() != null ? b.getDate() : "N/A"));
            holder.tvAddress.setText("Address: " + (b.getAddress() != null ? b.getAddress() : "N/A"));
            holder.tvStatus.setText("Status: " + (b.getStatus() != null ? b.getStatus() : "Pending"));

            holder.btnCancel.setOnClickListener(v -> {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Cancel Booking")
                        .setMessage("Cancel your booking request for " + b.getWorkerName() + "?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            db.collection("bookings").document(b.getBookingId())
                                    .update("status", "Cancelled", "updatedAt", System.currentTimeMillis())
                                    .addOnSuccessListener(a -> {
                                        Toast.makeText(v.getContext(), "Booking cancelled", Toast.LENGTH_SHORT).show();
                                        loadMyBookings();
                                        loadHistory();
                                    });
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return bookings.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvWorkerName, tvSkill, tvDate, tvAddress, tvStatus;
            Button btnCancel;
            ViewHolder(View itemView) {
                super(itemView);
                tvWorkerName = itemView.findViewById(R.id.tvWorkerName);
                tvSkill = itemView.findViewById(R.id.tvSkill);
                tvDate = itemView.findViewById(R.id.tvDate);
                tvAddress = itemView.findViewById(R.id.tvAddress);
                tvStatus = itemView.findViewById(R.id.tvStatus);
                btnCancel = itemView.findViewById(R.id.btnCancel);
            }
        }
    }


    class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
        private List<Booking> bookings;
        HistoryAdapter(List<Booking> bookings) { this.bookings = bookings; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_booking_history, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Booking b = bookings.get(position);
            holder.tvTitle.setText("You booked " + (b.getWorkerName() != null ? b.getWorkerName() : "Unknown"));
            holder.tvSkill.setText("Skill: " + (b.getSkill() != null ? b.getSkill() : "N/A"));
            holder.tvDate.setText("Day: " + (b.getDate() != null ? b.getDate() : "N/A"));
            holder.tvStatus.setText(b.getStatus() != null ? b.getStatus() : "Unknown");

            if ("Approved".equals(b.getStatus())) {
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"));
            } else if ("Rejected".equals(b.getStatus())) {
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"));
            } else {
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"));
            }

            if (b.getRejectionReason() != null && !b.getRejectionReason().isEmpty()) {
                holder.tvReason.setVisibility(View.VISIBLE);
                holder.tvReason.setText("Reason: " + b.getRejectionReason());
            } else {
                holder.tvReason.setVisibility(View.GONE);
            }
        }

        @Override
        public int getItemCount() {
            return bookings.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvSkill, tvDate, tvStatus, tvReason;
            ViewHolder(View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvHistoryTitle);
                tvSkill = itemView.findViewById(R.id.tvHistorySkill);
                tvDate = itemView.findViewById(R.id.tvHistoryDate);
                tvStatus = itemView.findViewById(R.id.tvHistoryStatus);
                tvReason = itemView.findViewById(R.id.tvHistoryReason);
            }
        }
    }
}
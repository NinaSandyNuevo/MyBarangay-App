package com.example.mybarangay;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.*;
import java.util.*;

public class MyBookings extends AppCompatActivity {

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String currentUserId;

    private RecyclerView rvRequestsForMe, rvMyBookings, rvHistory;
    private TextView tvNoRequestsForMe, tvNoMyBookings, tvNoHistory;

    private List<Booking> incomingList = new ArrayList<>();
    private List<Booking> pendingList = new ArrayList<>();
    private List<Booking> historyList = new ArrayList<>();

    private IncomingAdapter incomingAdapter;
    private PendingAdapter pendingAdapter;
    private HistoryAdapter historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        SharedPreferences sharedPref = getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sharedPref.getString("uid", null);

        if (currentUserId == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        rvRequestsForMe = findViewById(R.id.rvRequestsForMe);
        rvMyBookings = findViewById(R.id.rvMyBookings);
        rvHistory = findViewById(R.id.rvHistory);

        tvNoRequestsForMe = findViewById(R.id.tvNoRequestsForMe);
        tvNoMyBookings = findViewById(R.id.tvNoMyBookings);
        tvNoHistory = findViewById(R.id.tvNoHistory);

        rvRequestsForMe.setLayoutManager(new LinearLayoutManager(this));
        rvMyBookings.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        incomingAdapter = new IncomingAdapter(incomingList);
        pendingAdapter = new PendingAdapter(pendingList);
        historyAdapter = new HistoryAdapter(historyList, currentUserId);

        rvRequestsForMe.setAdapter(incomingAdapter);
        rvMyBookings.setAdapter(pendingAdapter);
        rvHistory.setAdapter(historyAdapter);

        loadIncomingRequests();
        loadMyPendingBookings();
        loadHistory();
    }

    private void loadIncomingRequests() {
        db.collection("bookings")
                .whereEqualTo("workerUserId", currentUserId)
                .whereEqualTo("status", "Pending")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    incomingList.clear();
                    if (value != null && !value.isEmpty()) {
                        for (DocumentSnapshot doc : value) {
                            Booking b = doc.toObject(Booking.class);
                            if (b != null) {
                                b.setBookingId(doc.getId());
                                incomingList.add(b);
                            }
                        }
                        tvNoRequestsForMe.setVisibility(View.GONE);
                        rvRequestsForMe.setVisibility(View.VISIBLE);
                    } else {
                        tvNoRequestsForMe.setVisibility(View.VISIBLE);
                        rvRequestsForMe.setVisibility(View.GONE);
                    }
                    incomingAdapter.notifyDataSetChanged();
                });
    }

    private void loadMyPendingBookings() {
        db.collection("bookings")
                .whereEqualTo("clientId", currentUserId)
                .whereEqualTo("status", "Pending")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    pendingList.clear();
                    if (value != null && !value.isEmpty()) {
                        for (DocumentSnapshot doc : value) {
                            Booking b = doc.toObject(Booking.class);
                            if (b != null) {
                                b.setBookingId(doc.getId());
                                pendingList.add(b);
                            }
                        }
                        tvNoMyBookings.setVisibility(View.GONE);
                        rvMyBookings.setVisibility(View.VISIBLE);
                    } else {
                        tvNoMyBookings.setVisibility(View.VISIBLE);
                        rvMyBookings.setVisibility(View.GONE);
                    }
                    pendingAdapter.notifyDataSetChanged();
                });
    }

    private void loadHistory() {

        db.collection("bookings")
                .whereEqualTo("clientId", currentUserId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "History Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }

                    historyList.clear();

                    if (value != null && !value.isEmpty()) {
                        for (DocumentSnapshot doc : value) {
                            Booking b = doc.toObject(Booking.class);
                            if (b != null) {
                                String status = b.getStatus();

                                if ("Approved".equals(status) || "Rejected".equals(status) || "Cancelled".equals(status)) {
                                    b.setBookingId(doc.getId());
                                    historyList.add(b);
                                }
                            }
                        }

                        if (!historyList.isEmpty()) {
                            tvNoHistory.setVisibility(View.GONE);
                            rvHistory.setVisibility(View.VISIBLE);
                        } else {
                            tvNoHistory.setVisibility(View.VISIBLE);
                            rvHistory.setVisibility(View.GONE);
                        }
                    } else {
                        tvNoHistory.setVisibility(View.VISIBLE);
                        rvHistory.setVisibility(View.GONE);
                    }
                    historyAdapter.updateData(historyList);
                });
    }

    private void goBackToDashboard() {
        Intent intent = new Intent(MyBookings.this, MemberDashboard.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }


    class IncomingAdapter extends RecyclerView.Adapter<IncomingAdapter.ViewHolder> {
        private List<Booking> bookings;
        IncomingAdapter(List<Booking> bookings) { this.bookings = bookings; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_incoming_booking, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Booking b = bookings.get(position);
            holder.tvClientName.setText("Booker: " + (b.getClientName() != null ? b.getClientName() : "Unknown"));
            holder.tvSkill.setText("Skill: " + (b.getSkill() != null ? b.getSkill() : "N/A"));
            holder.tvDate.setText("Day: " + (b.getDate() != null ? b.getDate() : "N/A"));
            holder.tvAddress.setText("Address: " + (b.getAddress() != null ? b.getAddress() : "N/A"));

            holder.btnApprove.setOnClickListener(v -> {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Approve Booking")
                        .setMessage("Are you sure you want to approve this booking from " + b.getClientName() + "?")
                        .setPositiveButton("Yes, Approve", (dialog, which) -> {
                            db.collection("bookings").document(b.getBookingId())
                                    .update("status", "Approved", "updatedAt", System.currentTimeMillis())
                                    .addOnSuccessListener(a -> {
                                        Toast.makeText(v.getContext(), "Booking approved!", Toast.LENGTH_SHORT).show();
                                        goBackToDashboard();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            holder.btnReject.setOnClickListener(v -> {
                EditText etReason = new EditText(v.getContext());
                etReason.setHint("Enter reason for rejection...");
                etReason.setMinLines(2);

                new AlertDialog.Builder(v.getContext())
                        .setTitle("Reject Booking")
                        .setMessage("Reason for rejecting " + b.getClientName() + ":")
                        .setView(etReason)
                        .setPositiveButton("Reject", (dialog, which) -> {
                            String reason = etReason.getText().toString().trim();
                            if (reason.isEmpty()) {
                                Toast.makeText(v.getContext(), "Please enter a reason", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            db.collection("bookings").document(b.getBookingId())
                                    .update("status", "Rejected", "rejectionReason", reason, "updatedAt", System.currentTimeMillis())
                                    .addOnSuccessListener(a -> {
                                        Toast.makeText(v.getContext(), "Booking rejected", Toast.LENGTH_SHORT).show();
                                        goBackToDashboard();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return bookings.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvClientName, tvSkill, tvDate, tvAddress;
            Button btnApprove, btnReject;
            ViewHolder(View itemView) {
                super(itemView);
                tvClientName = itemView.findViewById(R.id.tvClientName);
                tvSkill = itemView.findViewById(R.id.tvSkill);
                tvDate = itemView.findViewById(R.id.tvDate);
                tvAddress = itemView.findViewById(R.id.tvAddress);
                btnApprove = itemView.findViewById(R.id.btnApprove);
                btnReject = itemView.findViewById(R.id.btnReject);
            }
        }
    }


    class PendingAdapter extends RecyclerView.Adapter<PendingAdapter.ViewHolder> {
        private List<Booking> bookings;
        PendingAdapter(List<Booking> bookings) { this.bookings = bookings; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_pending_booking, parent, false);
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
                                        goBackToDashboard();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
}
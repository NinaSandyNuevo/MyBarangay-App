package com.example.mybarangay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IncomingAdapter extends RecyclerView.Adapter<IncomingAdapter.ViewHolder> {
    private List<Booking> bookings;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String currentUserId;
    private String currentUserName;

    IncomingAdapter(List<Booking> bookings, String currentUserId, String currentUserName) {
        this.bookings = bookings;
        this.currentUserId = currentUserId;
        this.currentUserName = currentUserName;
    }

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

        holder.tvClientName.setText(b.getClientName() != null ? b.getClientName() : "Someone");
        holder.tvSkill.setText("Skill: " + (b.getSkill() != null ? b.getSkill() : "N/A"));
        holder.tvDate.setText("Date: " + b.getDate());
        holder.tvTimeSlot.setText("Time: " + b.getTimeSlot());
        holder.tvAddress.setText("Address: " + (b.getAddress() != null ? b.getAddress() : "Not specified"));

        // Approve Button
        holder.btnApprove.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Approve Booking")
                    .setMessage("Are you sure you want to approve this booking from " + b.getClientName() + "?")
                    .setPositiveButton("Yes, Approve", (dialog, which) -> {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("status", "Approved");
                        updates.put("updatedAt", System.currentTimeMillis());

                        db.collection("bookings").document(b.getBookingId())
                                .update(updates)
                                .addOnSuccessListener(a -> {
                                    Toast.makeText(v.getContext(), "Booking approved!", Toast.LENGTH_SHORT).show();
                                    sendNotification(b.getClientId(), "Your booking has been APPROVED by " + currentUserName);
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });


        holder.btnReject.setOnClickListener(v -> {
            EditText etReason = new EditText(v.getContext());
            etReason.setHint("Enter reason for rejection...");
            etReason.setMinLines(2);

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Reject Booking")
                    .setMessage("Please provide a reason for rejecting " + b.getClientName() + ":")
                    .setView(etReason)
                    .setPositiveButton("Reject", (dialog, which) -> {
                        String reason = etReason.getText().toString().trim();
                        if (reason.isEmpty()) {
                            Toast.makeText(v.getContext(), "Please enter a reason", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Map<String, Object> updates = new HashMap<>();
                        updates.put("status", "Rejected");
                        updates.put("rejectionReason", reason);
                        updates.put("updatedAt", System.currentTimeMillis());

                        db.collection("bookings").document(b.getBookingId())
                                .update(updates)
                                .addOnSuccessListener(a -> {
                                    Toast.makeText(v.getContext(), "Booking rejected", Toast.LENGTH_SHORT).show();
                                    sendNotification(b.getClientId(), "Your booking was REJECTED. Reason: " + reason);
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

    // Method to update data
    public void updateData(List<Booking> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }

    private void sendNotification(String userId, String message) {
        Map<String, Object> notif = new HashMap<>();
        notif.put("userId", userId);
        notif.put("title", "Booking Update");
        notif.put("message", message);
        notif.put("read", false);
        notif.put("timestamp", System.currentTimeMillis());
        db.collection("notifications").add(notif);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvClientName, tvSkill, tvDate, tvTimeSlot, tvAddress;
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
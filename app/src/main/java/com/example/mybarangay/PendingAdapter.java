package com.example.mybarangay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PendingAdapter extends RecyclerView.Adapter<PendingAdapter.ViewHolder> {
    private List<Booking> bookings;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    PendingAdapter(List<Booking> bookings) {
        this.bookings = bookings;
    }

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

        holder.tvWorkerName.setText(b.getWorkerName());
        holder.tvSkill.setText("Skill: " + (b.getSkill() != null ? b.getSkill() : "N/A"));
        holder.tvDate.setText("Date: " + b.getDate());
        holder.tvTimeSlot.setText("Time: " + b.getTimeSlot());


        holder.btnCancel.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Cancel Booking")
                    .setMessage("Are you sure you want to cancel this booking request?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("status", "Cancelled");
                        updates.put("updatedAt", System.currentTimeMillis());

                        db.collection("bookings").document(b.getBookingId())
                                .update(updates)
                                .addOnSuccessListener(a -> {
                                    Toast.makeText(v.getContext(), "Booking cancelled", Toast.LENGTH_SHORT).show();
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


    public void updateData(List<Booking> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvWorkerName, tvSkill, tvDate, tvTimeSlot;
        Button btnCancel;

        ViewHolder(View itemView) {
            super(itemView);
            tvWorkerName = itemView.findViewById(R.id.tvWorkerName);
            tvSkill = itemView.findViewById(R.id.tvSkill);
            tvDate = itemView.findViewById(R.id.tvDate);

            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}
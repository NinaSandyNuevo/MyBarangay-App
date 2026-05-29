package com.example.mybarangay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private List<Booking> bookings;
    private String currentUserId;

    HistoryAdapter(List<Booking> bookings, String currentUserId) {
        this.bookings = bookings;
        this.currentUserId = currentUserId;
    }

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


        String title;
        if (b.getClientId() != null && b.getClientId().equals(currentUserId)) {
            title = "You booked " + b.getWorkerName();
        } else {
            title = (b.getClientName() != null ? b.getClientName() : "Someone") + " booked you";
        }

        holder.tvTitle.setText(title);
        holder.tvSkill.setText("Skill: " + (b.getSkill() != null ? b.getSkill() : "N/A"));
        holder.tvDate.setText("Date: " + b.getDate());
        holder.tvStatus.setText(b.getStatus());


        String status = b.getStatus();
        if ("Approved".equals(status)) {
            holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"));
        } else if ("Rejected".equals(status)) {
            holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"));
        } else if ("Cancelled".equals(status)) {
            holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"));
        } else {
            holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#9E9E9E"));
        }


        if (b.getRejectionReason() != null && !b.getRejectionReason().isEmpty()) {
            holder.tvReason.setVisibility(View.VISIBLE);
            holder.tvReason.setText("Reason: " + b.getRejectionReason());
        } else {
            holder.tvReason.setVisibility(View.GONE);
        }


        if (b.getUpdatedAt() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault());
            holder.tvTimestamp.setText(sdf.format(new Date(b.getUpdatedAt())));
        } else {
            holder.tvTimestamp.setText("");
        }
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
        TextView tvTitle, tvSkill, tvDate, tvStatus, tvReason, tvTimestamp;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvHistoryTitle);
            tvSkill = itemView.findViewById(R.id.tvHistorySkill);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvStatus = itemView.findViewById(R.id.tvHistoryStatus);
            tvReason = itemView.findViewById(R.id.tvHistoryReason);
            tvTimestamp = itemView.findViewById(R.id.tvHistoryTimestamp);
        }
    }
}
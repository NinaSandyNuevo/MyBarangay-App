package com.example.mybarangay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MyBookingsAdapter extends RecyclerView.Adapter<MyBookingsAdapter.ViewHolder> {

    private final List<Booking> bookingList;

    public MyBookingsAdapter(List<Booking> bookingList) {
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_bookings, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        holder.tvWorkerName.setText("Worker: " + booking.getWorkerName());
        holder.tvSkill.setText("Service: " + booking.getSkill());

        // AYUSIN: Day lang ang gamitin (Monday, Tuesday, etc.)
        String day = booking.getDate() != null ? booking.getDate() : "Not specified";
        holder.tvSelectedTime.setText("Day: " + day);

        holder.tvStatus.setText("Status: " + booking.getStatus());

        // Color-code ang status
        String status = booking.getStatus() != null ? booking.getStatus() : "";
        switch (status) {
            case "Approved":
                holder.tvStatus.setTextColor(
                        holder.itemView.getContext().getResources().getColor(android.R.color.holo_green_dark));
                break;
            case "Rejected":
                holder.tvStatus.setTextColor(
                        holder.itemView.getContext().getResources().getColor(android.R.color.holo_red_dark));
                break;
            default: // Pending
                holder.tvStatus.setTextColor(
                        holder.itemView.getContext().getResources().getColor(android.R.color.holo_orange_dark));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvWorkerName, tvSkill, tvSelectedTime, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvWorkerName   = itemView.findViewById(R.id.tvWorkerName);
            tvSkill        = itemView.findViewById(R.id.tvSkill);
            tvSelectedTime = itemView.findViewById(R.id.tvSelectedTime);
            tvStatus       = itemView.findViewById(R.id.tvStatus);
        }
    }
}
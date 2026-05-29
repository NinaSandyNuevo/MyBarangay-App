package com.example.mybarangay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PendingBookingsAdapter extends RecyclerView.Adapter<PendingBookingsAdapter.ViewHolder> {

    public interface BookingActionListener {
        void onApprove(Booking booking);
        void onReject(Booking booking);
    }

    private final List<Booking> bookingList;
    private final boolean isWorker;
    private final BookingActionListener listener;

    public PendingBookingsAdapter(List<Booking> bookingList, boolean isWorker, BookingActionListener listener) {
        this.bookingList = bookingList;
        this.isWorker    = isWorker;
        this.listener    = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pending_booking_worker, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        String clientName = booking.getClientName() != null ? booking.getClientName() : "Unknown";
        holder.tvBookerName.setText("Booker: " + clientName);

        String skill = booking.getSkill() != null ? booking.getSkill() : "N/A";
        holder.tvSkill.setText("Skill: " + skill);

        String day = booking.getDate() != null ? booking.getDate() : "Not specified";
        holder.tvDate.setText("Day: " + day);

        holder.btnApprove.setOnClickListener(v -> listener.onApprove(booking));
        holder.btnReject.setOnClickListener(v -> listener.onReject(booking));
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookerName, tvSkill, tvDate;
        Button btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookerName = itemView.findViewById(R.id.tvBookerName);
            tvSkill = itemView.findViewById(R.id.tvSkill);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
package com.example.mybarangay;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AvailabilityAdapter extends RecyclerView.Adapter<AvailabilityAdapter.ViewHolder> {

    public interface OnDaySelectedListener {
        void onDaySelected(String day);
    }

    private final List<String> dayList;
    private final OnDaySelectedListener listener;
    private int selectedPosition = -1;

    public AvailabilityAdapter(List<String> dayList, OnDaySelectedListener listener) {
        this.dayList  = dayList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_availability_day, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String day = dayList.get(position);
        holder.tvDay.setText(day);


        if (position == selectedPosition) {
            holder.cardDay.setCardBackgroundColor(Color.parseColor("#2196F3")); // Blue = selected
            holder.tvDay.setTextColor(Color.WHITE);
        } else {
            holder.cardDay.setCardBackgroundColor(Color.parseColor("#F0F0F0")); // Gray = default
            holder.tvDay.setTextColor(Color.BLACK);
        }

        holder.itemView.setOnClickListener(v -> {
            int prev = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(prev);
            notifyItemChanged(selectedPosition);
            listener.onDaySelected(day);
        });
    }

    @Override
    public int getItemCount() { return dayList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardDay;
        TextView tvDay;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardDay = itemView.findViewById(R.id.cardDay);
            tvDay   = itemView.findViewById(R.id.tvDay);
        }
    }
}
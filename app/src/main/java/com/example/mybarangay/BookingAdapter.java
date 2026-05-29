package com.example.mybarangay;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {


    public static final String TYPE_REQUESTS = "REQUESTS";
    public static final String TYPE_MADE     = "MADE";
    public static final String TYPE_HISTORY  = "HISTORY";

    private List<Booking> bookingList;
    private String type;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String currentUserId; // Para malaman kung sino ang naka-login


    public interface OnStatusUpdated {
        void onUpdated();
    }
    private OnStatusUpdated onStatusUpdated;

    public BookingAdapter(List<Booking> bookingList, String type, String currentUserId,
                          OnStatusUpdated onStatusUpdated) {
        this.bookingList     = bookingList;
        this.type            = type;
        this.currentUserId   = currentUserId;
        this.onStatusUpdated = onStatusUpdated;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking b = bookingList.get(position);


        if (b.getCreatedAt() > 0) {
            Date date = new Date(b.getCreatedAt());
            SimpleDateFormat sdf = new SimpleDateFormat(
                    "MMM dd, yyyy - hh:mm a", Locale.getDefault());
            holder.tvDate.setText("Booked on: " + sdf.format(date));
        } else {
            holder.tvDate.setText("Date: N/A");
        }


        if (type.equals(TYPE_REQUESTS)) {
            holder.tvWorkerName.setText("From: " + safe(b.getClientName()));
            holder.tvSkill.setText("Skill: " + safe(b.getSkill()));

            String schedule = b.getDate() != null ? b.getDate() : "N/A";
            holder.tvSchedule.setText("Day: " + schedule);
            holder.tvStatus.setText("Status: " + safe(b.getStatus()));
            holder.tvRejectionReason.setVisibility(View.GONE);


            if ("Pending".equals(b.getStatus())) {
                holder.llActions.setVisibility(View.VISIBLE);
                holder.btnApprove.setOnClickListener(v ->
                        showApproveDialog(v.getContext(), b.getBookingId()));
                holder.btnReject.setOnClickListener(v ->
                        showRejectDialog(v.getContext(), b.getBookingId(), b.getClientName()));
            } else {
                holder.llActions.setVisibility(View.GONE);
            }
        }


        else if (type.equals(TYPE_MADE)) {
            holder.tvWorkerName.setText("Worker: " + safe(b.getWorkerName()));
            holder.tvSkill.setText("Skill: " + safe(b.getSkill()));
            String day = b.getDate() != null ? b.getDate() : "N/A";
            holder.tvSchedule.setText("Day: " + day);
            holder.tvStatus.setText("Status: " + safe(b.getStatus()));
            holder.tvRejectionReason.setVisibility(View.GONE);
            holder.llActions.setVisibility(View.GONE);


            setStatusColor(holder.tvStatus, b.getStatus());
        }


        else if (type.equals(TYPE_HISTORY)) {

            boolean isClient = b.getClientId() != null && b.getClientId().equals(currentUserId);

            if (isClient) {

                holder.tvWorkerName.setText("Worker: " + safe(b.getWorkerName()));
            } else {

                holder.tvWorkerName.setText("Booker: " + safe(b.getClientName()));
            }

            holder.tvSkill.setText("Skill: " + safe(b.getSkill()));
            String day = b.getDate() != null ? b.getDate() : "N/A";
            holder.tvSchedule.setText("Day: " + day);
            holder.tvStatus.setText("Status: " + safe(b.getStatus()));
            holder.llActions.setVisibility(View.GONE);


            setStatusColor(holder.tvStatus, b.getStatus());


            if ("Rejected".equalsIgnoreCase(b.getStatus()) &&
                    b.getRejectionReason() != null &&
                    !b.getRejectionReason().isEmpty()) {
                holder.tvRejectionReason.setText(
                        "Reason: " + b.getRejectionReason());
                holder.tvRejectionReason.setVisibility(View.VISIBLE);
            } else {
                holder.tvRejectionReason.setVisibility(View.GONE);
            }
        }
    }


    private void showApproveDialog(Context context, String bookingId) {
        new AlertDialog.Builder(context)
                .setTitle("Approve Booking")
                .setMessage("Are you sure you want to approve this booking?")
                .setPositiveButton("Yes, Approve", (dialog, which) ->
                        updateStatus(bookingId, "Approved", null, context))
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .show();
    }


    private void showRejectDialog(Context context, String bookingId, String clientName) {
        EditText etReason = new EditText(context);
        etReason.setHint("Enter reason for rejection...");
        etReason.setPadding(40, 20, 40, 20);
        etReason.setMinLines(3);
        etReason.setGravity(android.view.Gravity.TOP);
        etReason.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                        android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        new AlertDialog.Builder(context)
                .setTitle("Reject Booking")
                .setMessage("Please provide a reason for rejecting " + clientName + ":")
                .setView(etReason)
                .setPositiveButton("Reject", (dialog, which) -> {
                    String reason = etReason.getText().toString().trim();
                    if (reason.isEmpty()) {
                        Toast.makeText(context,
                                "Please enter a reason.",
                                Toast.LENGTH_SHORT).show();

                        showRejectDialog(context, bookingId, clientName);
                        return;
                    }
                    updateStatus(bookingId, "Rejected", reason, context);
                })
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .show();
    }


    private void updateStatus(String bookingId, String status,
                              String reason, Context context) {
        com.google.firebase.firestore.DocumentReference docRef =
                db.collection("bookings").document(bookingId);

        if (reason != null && !reason.isEmpty()) {
            docRef.update("status", status, "rejectionReason", reason, "updatedAt", System.currentTimeMillis())
                    .addOnSuccessListener(a -> {
                        Toast.makeText(context,
                                "Booking " + status + "!",
                                Toast.LENGTH_SHORT).show();
                        // I-refresh ang activity
                        if (onStatusUpdated != null) onStatusUpdated.onUpdated();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(context,
                                    "Error: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show());
        } else {
            docRef.update("status", status, "updatedAt", System.currentTimeMillis())
                    .addOnSuccessListener(a -> {
                        Toast.makeText(context,
                                "Booking " + status + "!",
                                Toast.LENGTH_SHORT).show();
                        if (onStatusUpdated != null) onStatusUpdated.onUpdated();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(context,
                                    "Error: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show());
        }
    }


    private String safe(String val) {
        return val != null ? val : "N/A";
    }

    private void setStatusColor(TextView tv, String status) {
        if (status == null) {
            tv.setTextColor(android.graphics.Color.GRAY);
            return;
        }
        switch (status.toLowerCase()) {
            case "approved":
                tv.setTextColor(android.graphics.Color.parseColor("#4CAF50"));
                break;
            case "completed":
                tv.setTextColor(android.graphics.Color.parseColor("#4CAF50"));
                break;
            case "rejected":
                tv.setTextColor(android.graphics.Color.parseColor("#F44336"));
                break;
            case "pending":
                tv.setTextColor(android.graphics.Color.parseColor("#FF9800"));
                break;
            default:
                tv.setTextColor(android.graphics.Color.GRAY);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvWorkerName, tvSkill, tvSchedule, tvStatus,
                tvDate, tvRejectionReason;
        LinearLayout llActions;
        Button btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvWorkerName      = itemView.findViewById(R.id.tvWorkerName);
            tvSkill           = itemView.findViewById(R.id.tvSkill);
            tvSchedule        = itemView.findViewById(R.id.tvSchedule);
            tvStatus          = itemView.findViewById(R.id.tvStatus);
            tvDate            = itemView.findViewById(R.id.tvDate);
            tvRejectionReason = itemView.findViewById(R.id.tvRejectionReason);
            llActions         = itemView.findViewById(R.id.llActions);
            btnApprove        = itemView.findViewById(R.id.btnApprove);
            btnReject         = itemView.findViewById(R.id.btnReject);
        }
    }
}
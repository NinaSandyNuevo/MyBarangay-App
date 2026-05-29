package com.example.mybarangay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;

public class MyApplicationAdapter extends RecyclerView.Adapter<MyApplicationAdapter.ViewHolder> {

    private List<Map<String, Object>> applicationList;

    public MyApplicationAdapter(List<Map<String, Object>> list) {
        this.applicationList = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_application, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> data = applicationList.get(position);

        holder.tvName.setText(
                data.get("name") != null ? data.get("name").toString() : "N/A");
        holder.tvSkills.setText(
                "Skill: " + (data.get("skill") != null ? data.get("skill").toString() : "N/A"));
        holder.tvSchedule.setText(
                "Schedule: " + (data.get("interviewSchedule") != null ? data.get("interviewSchedule").toString() : "N/A"));


        String status = data.get("status") != null ? data.get("status").toString() : "Pending";
        holder.tvStatus.setText("Status: " + status);


        if (status.equalsIgnoreCase("Rejected")) {
            holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"));
        } else if (status.equalsIgnoreCase("Approved")) {
            holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"));
        } else if (status.equalsIgnoreCase("For Interview")) {
            holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"));
        } else {
            holder.tvStatus.setTextColor(android.graphics.Color.GRAY);
        }


        if (status.equalsIgnoreCase("Rejected")) {
            String reason = data.get("rejectionReason") != null
                    ? data.get("rejectionReason").toString()
                    : "No reason provided";
            holder.tvRejectionReason.setText("Reason: " + reason);
            holder.tvRejectionReason.setVisibility(View.VISIBLE);
        } else {

            holder.tvRejectionReason.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return applicationList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSkills, tvSchedule, tvStatus, tvRejectionReason;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName            = itemView.findViewById(R.id.tvMemberName);
            tvSkills          = itemView.findViewById(R.id.tvMemberSkills);
            tvSchedule        = itemView.findViewById(R.id.tvMemberSchedule);
            tvStatus          = itemView.findViewById(R.id.tvMemberStatus);
            tvRejectionReason = itemView.findViewById(R.id.tvRejectionReason); // BAGO
        }
    }
}
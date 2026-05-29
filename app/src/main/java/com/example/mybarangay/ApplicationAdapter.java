package com.example.mybarangay;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;

public class ApplicationAdapter extends RecyclerView.Adapter<ApplicationAdapter.ViewHolder> {
    private List<Map<String, Object>> applicationList;

    public ApplicationAdapter(List<Map<String, Object>> list) {
        this.applicationList = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> data = applicationList.get(position);

        holder.name.setText(data.get("name") != null ? data.get("name").toString() : "Unknown");


        String status = data.get("status") != null ? data.get("status").toString() : "Pending";
        holder.tvStatus.setText("Status: " + status);


        if (status.equalsIgnoreCase("For Interview")) {
            holder.tvStatus.setTextColor(android.graphics.Color.BLUE);
        } else {
            holder.tvStatus.setTextColor(android.graphics.Color.GRAY);
        }

        holder.btnView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ViewDetailsActivity.class);
            intent.putExtra("docId",            data.get("id")               != null ? data.get("id").toString()               : "");
            intent.putExtra("name",             data.get("name")             != null ? data.get("name").toString()             : "N/A");
            intent.putExtra("age",              data.get("age")              != null ? data.get("age").toString()              : "N/A");
            intent.putExtra("gender",           data.get("gender")           != null ? data.get("gender").toString()           : "N/A");
            intent.putExtra("contact",          data.get("contact")          != null ? data.get("contact").toString()          : "N/A");
            intent.putExtra("address",          data.get("address")          != null ? data.get("address").toString()          : "N/A");
            intent.putExtra("education",        data.get("education")        != null ? data.get("education").toString()        : "N/A");
            intent.putExtra("skill",            data.get("skill")            != null ? data.get("skill").toString()            : "N/A");
            intent.putExtra("license",          data.get("license")          != null ? data.get("license").toString()          : "N/A");
            intent.putExtra("workAvailability", data.get("workAvailability") != null ? data.get("workAvailability").toString() : "N/A");
            intent.putExtra("interviewSchedule",data.get("interviewSchedule")!= null ? data.get("interviewSchedule").toString(): "N/A");


            intent.putExtra("status", status);

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return applicationList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, tvStatus;
        Button btnView;

        public ViewHolder(View itemView) {
            super(itemView);
            name     = itemView.findViewById(R.id.tvApplicantName);
            tvStatus = itemView.findViewById(R.id.tvApplicantStatus); // idagdag sa item_application.xml
            btnView  = itemView.findViewById(R.id.buttonViewDetails);
        }
    }
}
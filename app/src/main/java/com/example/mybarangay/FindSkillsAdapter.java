package com.example.mybarangay;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class FindSkillsAdapter extends RecyclerView.Adapter<FindSkillsAdapter.FindViewHolder> {

    private List<SkilledWorker> workerList;
    private String currentUserId;

    public FindSkillsAdapter(List<SkilledWorker> workerList, String currentUserId) {
        this.workerList = workerList;
        this.currentUserId = currentUserId;
    }

    public void setWorkerList(List<SkilledWorker> list) {
        this.workerList = new ArrayList<>(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FindViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_skilled_worker, parent, false);
        return new FindViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FindViewHolder holder, int position) {
        SkilledWorker worker = workerList.get(position);

        holder.tvName.setText(worker.getName() != null ? worker.getName() : "Unknown");
        holder.tvAge.setText("Age: " + (worker.getAge() != null ? worker.getAge() : "N/A"));
        holder.tvSkill.setText("Skill: " + (worker.getSkill() != null ? worker.getSkill() : "N/A"));

        boolean isMe = (worker.getUserId() != null && worker.getUserId().equals(currentUserId));

        if (isMe) {
            holder.btnViewDetails.setEnabled(false);
            holder.btnViewDetails.setText("Your Profile");
            holder.btnViewDetails.setAlpha(0.5f);
        } else {
            holder.btnViewDetails.setEnabled(true);
            holder.btnViewDetails.setAlpha(1.0f);
            holder.btnViewDetails.setText("View Details");
            holder.btnViewDetails.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), WorkerBookingActivity.class);
                intent.putExtra("workerId", worker.getId());
                intent.putExtra("workerUserId", worker.getUserId());
                intent.putExtra("workerName", worker.getName());
                intent.putExtra("workerSkill", worker.getSkill());
                v.getContext().startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return workerList != null ? workerList.size() : 0;
    }

    public static class FindViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAge, tvSkill;
        MaterialButton btnViewDetails;

        public FindViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvWorkerName);
            tvAge = itemView.findViewById(R.id.tvWorkerAge);
            tvSkill = itemView.findViewById(R.id.tvWorkerSkill);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}
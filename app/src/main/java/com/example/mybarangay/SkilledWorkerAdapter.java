package com.example.mybarangay;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class SkilledWorkerAdapter extends RecyclerView.Adapter<SkilledWorkerAdapter.WorkerViewHolder> {

    private List<SkilledWorker> workerList;

    public SkilledWorkerAdapter(List<SkilledWorker> workerList) {
        this.workerList = workerList;
    }

    public void setWorkerList(List<SkilledWorker> workerList) {
        this.workerList = workerList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WorkerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_application, parent, false);
        return new WorkerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkerViewHolder holder, int position) {
        SkilledWorker worker = workerList.get(position);


        holder.tvApplicantName.setText(worker.getName());


        holder.btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), SkillsApprovalActivity.class);

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return workerList != null ? workerList.size() : 0;
    }

    static class WorkerViewHolder extends RecyclerView.ViewHolder {
        TextView tvApplicantName;
        MaterialButton btnViewDetails;

        public WorkerViewHolder(@NonNull View itemView) {
            super(itemView);

            tvApplicantName = itemView.findViewById(R.id.tvApplicantName);
            btnViewDetails = itemView.findViewById(R.id.buttonViewDetails);
        }
    }
}
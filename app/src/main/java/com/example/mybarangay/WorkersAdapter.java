package com.example.mybarangay;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.List;

public class WorkersAdapter extends RecyclerView.Adapter<WorkersAdapter.ViewHolder> {
    private List<DocumentSnapshot> workerList;

    public WorkersAdapter(List<DocumentSnapshot> list) {
        this.workerList = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_worker, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DocumentSnapshot doc = workerList.get(position);


        holder.tvName.setText(doc.getString("name"));


        String age = doc.getString("age") != null ? doc.getString("age") : "N/A";
        String gender = doc.getString("gender") != null ? doc.getString("gender") : "N/A";
        holder.tvAgeGender.setText("Age: " + age + " | Gender: " + gender);

        holder.tvSkills.setText("Skills: " + (doc.getString("skill") != null ? doc.getString("skill") : "N/A"));
    }

    @Override
    public int getItemCount() { return workerList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvAgeGender, tvSkills;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvWorkerName);
            tvAgeGender = itemView.findViewById(R.id.tvWorkerAgeGender);
            tvSkills = itemView.findViewById(R.id.tvWorkerSkills);
        }
    }
}
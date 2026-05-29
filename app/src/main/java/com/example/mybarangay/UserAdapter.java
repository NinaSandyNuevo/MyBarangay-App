package com.example.mybarangay;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    private Context context;
    private List<User> list;


    private String mode;

    public UserAdapter(Context context, List<User> list, String mode) {
        this.context = context;
        this.list = list;
        this.mode = mode;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.resident_item, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        User user = list.get(position);

        holder.tvName.setText(user.getName());

        String role = user.getRole();
        holder.tvRole.setText(role != null ? role.toUpperCase() : "RESIDENT");


        holder.itemView.setOnClickListener(v -> {

            Intent intent;

            if ("PENDING".equals(mode)) {
                intent = new Intent(v.getContext(), MemberDetail.class);
            } else {
                intent = new Intent(v.getContext(), ResidentDetail.class);
            }

            intent.putExtra("userId", user.getId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvRole;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvRole = itemView.findViewById(R.id.tvRole);
        }
    }
}
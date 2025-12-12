package com.example.planactivity.adapter;



import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.planactivity.database.PlanEntity;

import java.util.List;

public class PlanAdapter extends RecyclerView.Adapter<PlanAdapter.PlanViewHolder> {

    private List<PlanEntity> plans;
    private OnPlanClickListener listener;

    public interface OnPlanClickListener {
        void onPlanClick(PlanEntity plan);
    }

    public PlanAdapter(List<PlanEntity> plans, OnPlanClickListener listener) {
        this.plans = plans;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        return new PlanViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PlanViewHolder holder, int position) {
        PlanEntity plan = plans.get(position);
        holder.tvName.setText(plan.name);
        holder.itemView.setOnClickListener(v -> listener.onPlanClick(plan));
    }

    @Override
    public int getItemCount() {
        return plans.size();
    }

    public interface PlanClickListener {

        void onApproveClick(PlanEntity plan);

        void onDeleteClick(PlanEntity plan);
    }

    public static class PlanViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        public PlanViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(android.R.id.text1);
        }
    }
}

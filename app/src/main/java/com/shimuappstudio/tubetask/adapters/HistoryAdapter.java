package com.shimuappstudio.tubetask.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shimuappstudio.tubetask.R;
import com.shimuappstudio.tubetask.models.Task;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private Context context;
    private List<Task> historyList;

    public HistoryAdapter(Context context, List<Task> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = historyList.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvReward.setText("$" + String.format("%.2f", task.getReward()));
        holder.tvStatus.setText(task.getStatus());

        if (task.getStatus().equalsIgnoreCase("approved")) {
            holder.tvStatus.setTextColor(Color.parseColor("#27AE60"));
        } else if (task.getStatus().equalsIgnoreCase("rejected")) {
            holder.tvStatus.setTextColor(Color.parseColor("#C0392B"));
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#F39C12"));
        }
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvReward, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvReward = itemView.findViewById(R.id.tvReward);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
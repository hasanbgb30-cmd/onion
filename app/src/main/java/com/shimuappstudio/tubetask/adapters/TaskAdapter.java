package com.shimuappstudio.tubetask.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shimuappstudio.tubetask.R;
import com.shimuappstudio.tubetask.models.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    private Context context;
    private List<Task> taskList;
    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public TaskAdapter(Context context, List<Task> taskList, OnTaskClickListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getShortDescription());
        holder.tvReward.setText("$" + String.format("%.2f", task.getReward()));
        holder.tvTime.setText(task.getTimeEstimate());
        holder.tvSubscribers.setText(task.getSubscriberCount());
        holder.tvDifficulty.setText(task.getDifficulty());

        Glide.with(context).load(task.getImage()).placeholder(R.drawable.ic_youtube).into(holder.ivTask);

        if (task.isCompleted()) {
            holder.btnAction.setVisibility(View.GONE);
            holder.tvCompleted.setVisibility(View.VISIBLE);
            holder.tvCompleted.setText("Completed");
            holder.tvDifficulty.setText("Completed");
            holder.tvDifficulty.setBackgroundColor(ContextCompat.getColor(context, R.color.card_green));
            holder.tvDifficulty.setTextColor(ContextCompat.getColor(context, R.color.white));
        } else {
            holder.btnAction.setVisibility(View.VISIBLE);
            holder.tvCompleted.setVisibility(View.GONE);
            holder.btnAction.setOnClickListener(v -> listener.onTaskClick(task));
            
            holder.tvDifficulty.setBackgroundColor(Color.parseColor("#FFF5F5"));
            holder.tvDifficulty.setTextColor(ContextCompat.getColor(context, R.color.yt_red));
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivTask;
        TextView tvTitle, tvDescription, tvReward, tvCompleted, tvTime, tvSubscribers, tvDifficulty;
        Button btnAction;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivTask = itemView.findViewById(R.id.ivTask);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvReward = itemView.findViewById(R.id.tvReward);
            tvCompleted = itemView.findViewById(R.id.tvCompleted);
            btnAction = itemView.findViewById(R.id.btnAction);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvSubscribers = itemView.findViewById(R.id.tvSubscribers);
            tvDifficulty = itemView.findViewById(R.id.tvDifficulty);
        }
    }
}
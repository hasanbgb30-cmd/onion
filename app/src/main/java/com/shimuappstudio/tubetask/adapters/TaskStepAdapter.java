package com.shimuappstudio.tubetask.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shimuappstudio.tubetask.R;
import com.shimuappstudio.tubetask.models.TaskStep;

import java.util.List;

public class TaskStepAdapter extends RecyclerView.Adapter<TaskStepAdapter.ViewHolder> {

    private Context context;
    private List<TaskStep> stepList;

    public TaskStepAdapter(Context context, List<TaskStep> stepList) {
        this.context = context;
        this.stepList = stepList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task_step, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TaskStep step = stepList.get(position);
        holder.tvStepNumberTitle.setText(step.getStepNumber() + " " + step.getTitle());
        holder.tvStepDesc.setText(step.getDescription());

        if (step.getColor() != null && !step.getColor().isEmpty()) {
            try {
                holder.tvStepNumberTitle.getBackground().setTint(Color.parseColor(step.getColor()));
            } catch (Exception ignored) {}
        }

        Glide.with(context).load(step.getImage()).placeholder(R.drawable.ic_youtube).into(holder.ivStepImage);
    }

    @Override
    public int getItemCount() {
        return stepList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStepNumberTitle, tvStepDesc;
        ImageView ivStepImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStepNumberTitle = itemView.findViewById(R.id.tvStepNumberTitle);
            tvStepDesc = itemView.findViewById(R.id.tvStepDesc);
            ivStepImage = itemView.findViewById(R.id.ivStepImage);
        }
    }
}
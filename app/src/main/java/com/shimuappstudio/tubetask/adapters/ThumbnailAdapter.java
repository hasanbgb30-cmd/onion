package com.shimuappstudio.tubetask.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shimuappstudio.tubetask.R;

import java.util.List;

public class ThumbnailAdapter extends RecyclerView.Adapter<ThumbnailAdapter.ViewHolder> {

    private Context context;
    private List<String> screenshotList;
    private int selectedPosition = 0;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public ThumbnailAdapter(Context context, List<String> screenshotList, OnItemClickListener listener) {
        this.context = context;
        this.screenshotList = screenshotList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_thumbnail, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Glide.with(context).load(screenshotList.get(position)).into(holder.ivThumbnail);

        if (selectedPosition == position) {
            holder.cardThumbnail.setStrokeColor(Color.parseColor("#E50914"));
            holder.cardThumbnail.setStrokeWidth(2);
        } else {
            holder.cardThumbnail.setStrokeWidth(0);
        }

        holder.itemView.setOnClickListener(v -> {
            int oldPosition = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(oldPosition);
            notifyItemChanged(selectedPosition);
            listener.onItemClick(selectedPosition);
        });
    }

    public void updateSelectedPosition(int position) {
        int oldPosition = selectedPosition;
        selectedPosition = position;
        notifyItemChanged(oldPosition);
        notifyItemChanged(selectedPosition);
    }

    @Override
    public int getItemCount() {
        return screenshotList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        com.google.android.material.card.MaterialCardView cardThumbnail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            cardThumbnail = (com.google.android.material.card.MaterialCardView) itemView.findViewById(R.id.cardThumbnail);
        }
    }
}
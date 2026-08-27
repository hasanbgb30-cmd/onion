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
import com.shimuappstudio.tubetask.models.BuySellItem;

import java.util.List;

public class MyListingsAdapter extends RecyclerView.Adapter<MyListingsAdapter.ViewHolder> {

    private Context context;
    private List<BuySellItem> itemList;
    private OnActionClickListener listener;

    public interface OnActionClickListener {
        void onSoldClick(BuySellItem item);
        void onEditClick(BuySellItem item);
        void onDeleteClick(BuySellItem item);
    }

    public MyListingsAdapter(Context context, List<BuySellItem> itemList, OnActionClickListener listener) {
        this.context = context;
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_my_listing, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BuySellItem item = itemList.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvStatus.setText(item.getStatus().toUpperCase());

        if (item.getStatus().equalsIgnoreCase("sold")) {
            holder.tvStatus.setTextColor(Color.GRAY);
            holder.btnMarkSold.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#27AE60"));
            holder.btnMarkSold.setVisibility(View.VISIBLE);
        }

        Glide.with(context).load(item.getThumbnail()).placeholder(R.drawable.market_bg).into(holder.ivThumbnail);

        holder.btnMarkSold.setOnClickListener(v -> listener.onSoldClick(item));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(item));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvStatus;
        ImageView ivThumbnail;
        View btnMarkSold, btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            btnMarkSold = itemView.findViewById(R.id.btnMarkSold);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}

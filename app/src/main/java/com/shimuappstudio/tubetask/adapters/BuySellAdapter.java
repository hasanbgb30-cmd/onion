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
import com.shimuappstudio.tubetask.utils.TimeUtils;

import java.util.List;

public class BuySellAdapter extends RecyclerView.Adapter<BuySellAdapter.ViewHolder> {

    private Context context;
    private List<BuySellItem> itemList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(BuySellItem item);
    }

    public BuySellAdapter(Context context, List<BuySellItem> itemList, OnItemClickListener listener) {
        this.context = context;
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_buy_sell, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BuySellItem item = itemList.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvCategory.setText(item.getCategory());
        holder.tvTimeAgo.setText(item.getTimeAgo());
        
        String unit = "YouTube".equalsIgnoreCase(item.getCategory()) ? " Subscribers" : " Followers";
        holder.tvSubInfo.setText(item.getSubscribers() + unit);
        holder.tvStatSubCount.setText(item.getSubscribers());
        holder.tvStatSubLabel.setText(unit.trim());

        holder.tvStatViews.setText(item.getViewsCount());
        
        if ("YouTube".equalsIgnoreCase(item.getCategory())) {
            holder.ivPlatformIcon.setImageResource(R.drawable.ic_youtube);
            holder.ivStatIcon3.setImageResource(R.drawable.ic_play_circle);
            holder.tvStatLabel3.setText("Videos");
            holder.tvStatCount3.setText(item.getVideosCount());
            holder.btnViewDetails.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E50914")));
        } else if ("Facebook".equalsIgnoreCase(item.getCategory())) {
            holder.ivPlatformIcon.setImageResource(R.drawable.ic_facebook);
            holder.ivStatIcon3.setImageResource(R.drawable.ic_like);
            holder.tvStatLabel3.setText("Likes");
            holder.tvStatCount3.setText(item.getLikesCount());
            holder.btnViewDetails.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#1877F2")));
        } else {
            holder.ivPlatformIcon.setImageResource(R.drawable.ic_instagram);
            holder.ivStatIcon3.setImageResource(R.drawable.ic_heart);
            holder.tvStatLabel3.setText("Posts");
            holder.tvStatCount3.setText(item.getVideosCount());
            holder.btnViewDetails.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E1306C")));
        }

        holder.tvPrice.setText("৳" + String.format("%.0f", item.getPrice()));
        holder.tvAccountAgeChip.setText(item.getAccountAge());
        
        holder.tvSellerName.setText(item.getSellerName());
        holder.tvSellerRating.setText(item.getSellerRating() + " (" + item.getSellerReviews() + ")");
        
        String status = TimeUtils.getTimeAgo(item.getSellerLastActive());
        holder.tvSellerStatus.setText(status);
        
        if ("Online".equalsIgnoreCase(status)) {
            holder.tvSellerStatus.setTextColor(Color.parseColor("#27AE60"));
        } else {
            holder.tvSellerStatus.setTextColor(Color.GRAY);
        }

        holder.ivSellerVerified.setVisibility(item.isSellerVerified() ? View.VISIBLE : View.GONE);

        Glide.with(context).load(item.getThumbnail()).placeholder(R.drawable.market_bg).into(holder.ivThumbnail);
        Glide.with(context).load(item.getSellerImage()).placeholder(R.drawable.ic_person).circleCrop().into(holder.ivSellerAvatar);

        holder.btnViewDetails.setOnClickListener(v -> listener.onItemClick(item));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvSubInfo, tvStatSubCount, tvStatSubLabel, tvStatViews, tvStatCount3, tvStatLabel3;
        TextView tvPrice, tvAccountAgeChip, tvSellerName, tvSellerRating, tvSellerStatus, tvTimeAgo;
        ImageView ivThumbnail, ivPlatformIcon, ivStatIcon3, ivSellerAvatar, ivSellerVerified;
        View btnViewDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvSubInfo = itemView.findViewById(R.id.tvSubInfo);
            tvStatSubCount = itemView.findViewById(R.id.tvStatSubCount);
            tvStatSubLabel = itemView.findViewById(R.id.tvStatSubLabel);
            tvStatViews = itemView.findViewById(R.id.tvStatViews);
            tvStatCount3 = itemView.findViewById(R.id.tvStatCount3);
            tvStatLabel3 = itemView.findViewById(R.id.tvStatLabel3);
            
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvAccountAgeChip = itemView.findViewById(R.id.tvAccountAgeChip);
            tvSellerName = itemView.findViewById(R.id.tvSellerName);
            tvSellerRating = itemView.findViewById(R.id.tvSellerRating);
            tvSellerStatus = itemView.findViewById(R.id.tvSellerStatus);
            tvTimeAgo = itemView.findViewById(R.id.tvTimeAgo);
            
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            ivPlatformIcon = itemView.findViewById(R.id.ivPlatformIcon);
            ivStatIcon3 = itemView.findViewById(R.id.ivStatIcon3);
            ivSellerAvatar = itemView.findViewById(R.id.ivSellerAvatar);
            ivSellerVerified = itemView.findViewById(R.id.ivSellerVerified);
            
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}

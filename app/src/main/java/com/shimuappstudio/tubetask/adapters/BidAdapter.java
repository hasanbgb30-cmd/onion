package com.shimuappstudio.tubetask.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shimuappstudio.tubetask.R;
import com.shimuappstudio.tubetask.models.BidItem;
import com.shimuappstudio.tubetask.utils.TimeUtils;

import java.util.List;

public class BidAdapter extends RecyclerView.Adapter<BidAdapter.ViewHolder> {

    private Context context;
    private List<BidItem> bidList;
    private boolean isSeller;
    private OnBidClickListener listener;

    public interface OnBidClickListener {
        void onConfirmClick(BidItem bid);
    }

    public BidAdapter(Context context, List<BidItem> bidList, boolean isSeller, OnBidClickListener listener) {
        this.context = context;
        this.bidList = bidList;
        this.isSeller = isSeller;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BidItem bid = bidList.get(position);
        holder.tvUserName.setText(bid.getUserName());
        holder.tvBidAmount.setText("৳" + String.format("%.0f", bid.getAmount()));
        holder.tvTime.setText(TimeUtils.getTimeAgo(bid.getCreatedAt()));

        if (isSeller) {
            holder.btnConfirmDeal.setVisibility(View.VISIBLE);
            holder.btnConfirmDeal.setOnClickListener(v -> listener.onConfirmClick(bid));
        } else {
            holder.btnConfirmDeal.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return bidList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvBidAmount, tvTime;
        View btnConfirmDeal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvBidAmount = itemView.findViewById(R.id.tvBidAmount);
            tvTime = itemView.findViewById(R.id.tvTime);
            btnConfirmDeal = itemView.findViewById(R.id.btnConfirmDeal);
        }
    }
}
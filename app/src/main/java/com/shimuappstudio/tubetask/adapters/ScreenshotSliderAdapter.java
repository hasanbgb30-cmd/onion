package com.shimuappstudio.tubetask.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shimuappstudio.tubetask.R;

import java.util.List;

public class ScreenshotSliderAdapter extends RecyclerView.Adapter<ScreenshotSliderAdapter.ViewHolder> {

    private Context context;
    private List<String> screenshotList;

    public ScreenshotSliderAdapter(Context context, List<String> screenshotList) {
        this.context = context;
        this.screenshotList = screenshotList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_screenshot_slider, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Glide.with(context).load(screenshotList.get(position)).into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return screenshotList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}
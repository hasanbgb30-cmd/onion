package com.shimuappstudio.tubetask.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shimuappstudio.tubetask.R;
import com.shimuappstudio.tubetask.models.ScreenshotUpload;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

public class ScreenshotUploadAdapter extends RecyclerView.Adapter<ScreenshotUploadAdapter.ViewHolder> {

    private Context context;
    private List<ScreenshotUpload> uploadList;
    private OnUploadClickListener listener;

    public interface OnUploadClickListener {
        void onUploadClick(int position);
        void onRemoveClick(int position);
    }

    public ScreenshotUploadAdapter(Context context, List<ScreenshotUpload> uploadList, OnUploadClickListener listener) {
        this.context = context;
        this.uploadList = uploadList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_upload_screenshot, parent, false);
        
        // Dynamic width to fit 2 items on screen, maintaining portrait aspect ratio
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int itemWidth = (screenWidth - 48) / 2; 
        
        // Setting height to ensure portrait look
        int itemHeight = (int) (itemWidth * 1.3);
        view.setLayoutParams(new RecyclerView.LayoutParams(itemWidth, itemHeight));

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScreenshotUpload upload = uploadList.get(position);
        holder.tvUploadTitle.setText(upload.getLabel());

        if (upload.getUri() != null) {
            holder.ivScreenshotPreview.setImageURI(upload.getUri());
            holder.ivScreenshotPreview.setVisibility(View.VISIBLE);
            holder.llUploadHint.setVisibility(View.GONE);
            holder.btnRemove.setVisibility(View.VISIBLE);
        } else {
            holder.ivScreenshotPreview.setVisibility(View.GONE);
            holder.llUploadHint.setVisibility(View.VISIBLE);
            holder.btnRemove.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onUploadClick(holder.getAdapterPosition()));
        holder.btnRemove.setOnClickListener(v -> listener.onRemoveClick(holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return uploadList.size();
    }

    public void updateScreenshot(int position, Uri uri) {
        uploadList.get(position).setUri(uri);
        encodeImageInBackground(position, uri);
        notifyItemChanged(position);
    }

    private void encodeImageInBackground(int position, Uri uri) {
        new Thread(() -> {
            try {
                InputStream inputStream = context.getContentResolver().openInputStream(uri);
                Bitmap original = BitmapFactory.decodeStream(inputStream);
                
                int width = original.getWidth();
                int height = original.getHeight();
                float ratio = (float) width / height;
                int newWidth = 600;
                int newHeight = (int) (600 / ratio);
                
                Bitmap resized = Bitmap.createScaledBitmap(original, newWidth, newHeight, true);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                resized.compress(Bitmap.CompressFormat.JPEG, 70, baos);
                byte[] bytes = baos.toByteArray();
                String base64 = Base64.encodeToString(bytes, Base64.DEFAULT);
                uploadList.get(position).setBase64(base64);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUploadTitle;
        ImageView ivScreenshotPreview;
        LinearLayout llUploadHint;
        ImageButton btnRemove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUploadTitle = itemView.findViewById(R.id.tvUploadTitle);
            ivScreenshotPreview = itemView.findViewById(R.id.ivScreenshotPreview);
            llUploadHint = itemView.findViewById(R.id.llUploadHint);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.shimuappstudio.tubetask.models.NotificationItem;

public class NotificationDetailsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_details);

        NotificationItem notification = (NotificationItem) getIntent().getSerializableExtra("notification");
        if (notification == null) {
            finish();
            return;
        }

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvMessage = findViewById(R.id.tvMessage);
        TextView tvTime = findViewById(R.id.tvTime);
        ImageView ivImage = findViewById(R.id.ivImage);
        View btnAction = findViewById(R.id.btnAction);

        tvTitle.setText(notification.getTitle());
        tvMessage.setText(notification.getMessage());
        tvTime.setText(notification.getCreatedAt());

        if (notification.getImage() != null && !notification.getImage().isEmpty()) {
            ivImage.setVisibility(View.VISIBLE);
            Glide.with(this).load(notification.getImage()).into(ivImage);
        } else {
            ivImage.setVisibility(View.GONE);
        }

        if (notification.getLink() != null && !notification.getLink().isEmpty()) {
            btnAction.setVisibility(View.VISIBLE);
            btnAction.setOnClickListener(v -> {
                String link = notification.getLink();
                if (link.startsWith("tubetask://")) {
                    // Handle deep link internally if needed, or just browser
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                    startActivity(intent);
                } else {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                    startActivity(intent);
                }
            });
        } else {
            btnAction.setVisibility(View.GONE);
        }
    }
}

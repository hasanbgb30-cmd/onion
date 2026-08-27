package com.shimuappstudio.tubetask;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.shimuappstudio.tubetask.adapters.ThumbnailAdapter;
import com.shimuappstudio.tubetask.adapters.TaskStepAdapter;
import com.shimuappstudio.tubetask.models.TaskStep;
import com.shimuappstudio.tubetask.adapters.ScreenshotUploadAdapter;
import com.shimuappstudio.tubetask.models.ScreenshotUpload;
import java.util.ArrayList;
import java.util.List;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.shimuappstudio.tubetask.adapters.ScreenshotSliderAdapter;
import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.models.Task;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskDetailsActivity extends BaseActivity {

    private ViewPager2 viewPagerScreenshots;
    private TextView tvChannelName, tvReward, tvVideoTitle;
    private View ivCopy, btnCopyVideoTitle, cardVideoTitle, cardChannel;
    private EditText etSecretCode;
    private View llSecretCode, btnVideoLink;
    private Button btnTutorial, btnSubmit, btnVerifyApi;
    private TextView tvVerifiedStatus;
    private WebView webViewTutorial;
    private CardView cardTutorialVideo;
    private RecyclerView rvThumbnails, rvUploads, rvSteps;
    private ThumbnailAdapter thumbnailAdapter;
    private ScreenshotUploadAdapter uploadAdapter;
    private List<ScreenshotUpload> uploadList = new ArrayList<>();
    private Task task;
    private int currentUploadPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        task = (Task) getIntent().getSerializableExtra("task");
        if (task == null) {
            finish();
            return;
        }

        initViews();
        setupData();
        setupListeners();
    }

    private void initViews() {
        viewPagerScreenshots = findViewById(R.id.viewPagerScreenshots);
        tvChannelName = findViewById(R.id.tvChannelName);
        tvReward = findViewById(R.id.tvReward);
        tvVideoTitle = findViewById(R.id.tvVideoTitle);
        ivCopy = findViewById(R.id.ivCopy);
        btnCopyVideoTitle = findViewById(R.id.btnCopyVideoTitle);
        cardVideoTitle = findViewById(R.id.cardVideoTitle);
        cardChannel = findViewById(R.id.cardChannel);
        etSecretCode = findViewById(R.id.etSecretCode);
        llSecretCode = findViewById(R.id.llSecretCode);
        btnTutorial = findViewById(R.id.btnTutorial);
        btnVideoLink = findViewById(R.id.btnVideoLink);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnVerifyApi = findViewById(R.id.btnVerifyApi);
        tvVerifiedStatus = findViewById(R.id.tvVerifiedStatus);
        webViewTutorial = findViewById(R.id.webViewTutorial);
        cardTutorialVideo = findViewById(R.id.cardTutorialVideo);
        rvThumbnails = findViewById(R.id.rvThumbnails);
        rvUploads = findViewById(R.id.rvUploads);
        rvSteps = findViewById(R.id.rvSteps);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
    }

    private void setupData() {
        tvChannelName.setText(task.getChannelName());
        tvReward.setText("$" + String.format("%.2f", task.getReward()));

        if ("views".equalsIgnoreCase(task.getType())) {
            cardVideoTitle.setVisibility(View.VISIBLE);
            tvVideoTitle.setText(task.getVideoTitle());
            // Optionally hide channel card if it's strictly a views task without channel focus
            // cardChannel.setVisibility(View.GONE);
        } else {
            cardVideoTitle.setVisibility(View.GONE);
            cardChannel.setVisibility(View.VISIBLE);
        }

        if (task.getScreenshots() != null && !task.getScreenshots().isEmpty()) {
            ScreenshotSliderAdapter adapter = new ScreenshotSliderAdapter(this, task.getScreenshots());
            viewPagerScreenshots.setAdapter(adapter);

            setupThumbnails();
        }

        if (task.isRequireSecretCode()) {
            llSecretCode.setVisibility(View.VISIBLE);
        }

        setupTutorialVideo();

        if (task.getVideoLinkOptional() != null && !task.getVideoLinkOptional().isEmpty()) {
            if (task.isRequireSecretCode()) {
                btnVideoLink.setVisibility(View.VISIBLE);
            }
        }

        // Show Verify API button based on task configuration
        if ("subscribe".equalsIgnoreCase(task.getType())) {
            if (task.getVerificationMethod() == 1 || task.getVerificationMethod() == 2) {
                btnVerifyApi.setVisibility(View.VISIBLE);
            }
        }

        setupUploadSection();
        setupSteps();
    }

    private void setupSteps() {
        if (task.getSteps() != null && !task.getSteps().isEmpty()) {
            TaskStepAdapter adapter = new TaskStepAdapter(this, task.getSteps());
            rvSteps.setAdapter(adapter);
        }
    }

    private void setupUploadSection() {
        // Clear list to avoid duplicates if setupData is called multiple times
        uploadList.clear();

        // Assume task.getScreenshots() in Task model refers to instruction images
        // We'll provide 2 upload boxes by default if more than 1 image is shown, or 1 otherwise
        // Or we can use a fixed number or logic based on task title/description.
        // For this demo, let's use 2 upload boxes if it's a subscribe task, or 1.
        
        int uploadCount = (task.getScreenshots() != null && task.getScreenshots().size() > 1) ? 2 : 1;
        
        for (int i = 0; i < uploadCount; i++) {
            String label = "Upload Screenshot " + (i + 1) + " (Required)";
            uploadList.add(new ScreenshotUpload(label));
        }

        uploadAdapter = new ScreenshotUploadAdapter(this, uploadList, new ScreenshotUploadAdapter.OnUploadClickListener() {
            @Override
            public void onUploadClick(int position) {
                currentUploadPosition = position;
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, 102);
            }

            @Override
            public void onRemoveClick(int position) {
                uploadList.get(position).setUri(null);
                uploadList.get(position).setBase64(null);
                uploadAdapter.notifyItemChanged(position);
            }
        });
        
        rvUploads.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvUploads.setAdapter(uploadAdapter);
    }

    private void setupThumbnails() {
        thumbnailAdapter = new ThumbnailAdapter(this, task.getScreenshots(), position -> {
            viewPagerScreenshots.setCurrentItem(position, true);
        });
        rvThumbnails.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvThumbnails.setAdapter(thumbnailAdapter);

        viewPagerScreenshots.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                thumbnailAdapter.updateSelectedPosition(position);
                rvThumbnails.smoothScrollToPosition(position);
            }
        });
    }

    private void setupTutorialVideo() {
        String videoUrl = task.getTutorialVideoLink();
        if (videoUrl != null && !videoUrl.isEmpty()) {
            if (videoUrl.contains("youtube.com") || videoUrl.contains("youtu.be")) {
                cardTutorialVideo.setVisibility(View.VISIBLE);
                webViewTutorial.getSettings().setJavaScriptEnabled(true);
                webViewTutorial.setWebViewClient(new WebViewClient());
                
                String videoId = extractYoutubeId(videoUrl);
                String iframe = "<html><body style='margin:0;padding:0;'><iframe width=\"100%\" height=\"100%\" src=\"https://www.youtube.com/embed/" + videoId + "\" frameborder=\"0\" allowfullscreen></iframe></body></html>";
                webViewTutorial.loadData(iframe, "text/html", "utf-8");
            } else {
                btnTutorial.setVisibility(View.VISIBLE);
            }
        }
    }

    private String extractYoutubeId(String url) {
        String videoId = "";
        if (url.contains("v=")) {
            videoId = url.substring(url.indexOf("v=") + 2);
            if (videoId.contains("&")) {
                videoId = videoId.substring(0, videoId.indexOf("&"));
            }
        } else if (url.contains("youtu.be/")) {
            videoId = url.substring(url.indexOf("youtu.be/") + 9);
            if (videoId.contains("?")) {
                videoId = videoId.substring(0, videoId.indexOf("?"));
            }
        }
        return videoId;
    }

    private void setupListeners() {
        ivCopy.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Channel Name", task.getChannelName());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Channel name copied!", Toast.LENGTH_SHORT).show();
        });

        btnCopyVideoTitle.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Video Title", task.getVideoTitle());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Video title copied!", Toast.LENGTH_SHORT).show();
        });

        btnTutorial.setOnClickListener(v -> openUrl(task.getTutorialVideoLink()));
        btnVideoLink.setOnClickListener(v -> openUrl(task.getVideoLinkOptional()));
        btnVerifyApi.setOnClickListener(v -> verifyWithApi());

        btnSubmit.setOnClickListener(v -> validateAndSubmit());
    }

    private void verifyWithApi() {
        if (!SharedPrefManager.getInstance(this).isYoutubeConnected()) {
            startActivity(new Intent(this, YouTubeConnectActivity.class));
            return;
        }

        btnVerifyApi.setEnabled(false);
        btnVerifyApi.setText("Verifying...");

        int userId = SharedPrefManager.getInstance(this).getUserId();
        String deviceId = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);

        RetrofitClient.getInstance().getApi().verifyYoutubeSub(userId, deviceId, task.getId()).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                btnVerifyApi.setEnabled(true);
                btnVerifyApi.setText("Verify via YouTube API (Secure)");
                
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse res = response.body();
                    if (!res.isError()) {
                        btnVerifyApi.setVisibility(View.GONE);
                        tvVerifiedStatus.setVisibility(View.VISIBLE);
                        Toast.makeText(TaskDetailsActivity.this, "Verified Successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(TaskDetailsActivity.this, res.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                btnVerifyApi.setEnabled(true);
                btnVerifyApi.setText("Verify via YouTube API (Secure)");
                Toast.makeText(TaskDetailsActivity.this, "Network error during verification", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openUrl(String url) {
        if (url != null && !url.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 102 && resultCode == RESULT_OK && data != null && currentUploadPosition != -1) {
            Uri uri = data.getData();
            uploadAdapter.updateScreenshot(currentUploadPosition, uri);
        }
    }


    private void validateAndSubmit() {
        String secretCode = etSecretCode.getText().toString().trim();

        StringBuilder base64Screenshots = new StringBuilder();
        for (ScreenshotUpload upload : uploadList) {
            if (upload.getUri() == null) {
                Toast.makeText(this, "Please upload all required screenshots", Toast.LENGTH_SHORT).show();
                return;
            }
            if (upload.getBase64() != null) {
                if (base64Screenshots.length() > 0) base64Screenshots.append(",");
                base64Screenshots.append(upload.getBase64());
            }
        }

        if (task.isRequireSecretCode() && secretCode.isEmpty()) {
            Toast.makeText(this, "Secret code is required", Toast.LENGTH_SHORT).show();
            return;
        }

        // UX Check for API Verification before allowing submit if required
        if ("subscribe".equalsIgnoreCase(task.getType()) && (task.getVerificationMethod() == 1 || task.getVerificationMethod() == 2)) {
            if (tvVerifiedStatus.getVisibility() != View.VISIBLE) {
                Toast.makeText(this, "Please verify your subscription via YouTube API first", Toast.LENGTH_LONG).show();
                return;
            }
        }

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Submitting...");

        int userId = SharedPrefManager.getInstance(this).getUserId();
        String deviceId = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);

        Integer taskId = null;
        Integer viewTaskId = null;
        
        if ("views".equalsIgnoreCase(task.getType())) {
            viewTaskId = task.getId();
        } else {
            taskId = task.getId();
        }
        
        RetrofitClient.getInstance().getApi().submitTask(userId, deviceId, taskId, viewTaskId, secretCode, base64Screenshots.toString())
                .enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText("Complete Task");
                        
                        if (response.isSuccessful() && response.body() != null) {
                            if (!response.body().isError()) {
                                Toast.makeText(TaskDetailsActivity.this, "Task submitted successfully!", Toast.LENGTH_LONG).show();
                                finish();
                            } else {
                                Toast.makeText(TaskDetailsActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<AuthResponse> call, Throwable t) {
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText("Complete Task");
                        Toast.makeText(TaskDetailsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
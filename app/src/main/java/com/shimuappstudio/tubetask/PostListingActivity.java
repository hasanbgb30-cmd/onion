package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shimuappstudio.tubetask.adapters.ScreenshotUploadAdapter;
import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.models.ScreenshotUpload;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PostListingActivity extends BaseActivity {

    private EditText etTitle, etPrice, etSubscribers, etViews, etVideos, etAccountAge, etDescription;
    private Spinner spinnerCategory;
    private CheckBox cbMonetized;
    private RecyclerView rvUploads;
    private ScreenshotUploadAdapter uploadAdapter;
    private List<ScreenshotUpload> uploadList = new ArrayList<>();
    private int currentUploadPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_listing);

        initViews();
        setupUploadSection();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etPrice = findViewById(R.id.etPrice);
        etSubscribers = findViewById(R.id.etSubscribers);
        etViews = findViewById(R.id.etViews);
        etVideos = findViewById(R.id.etVideos);
        etAccountAge = findViewById(R.id.etAccountAge);
        etDescription = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        cbMonetized = findViewById(R.id.cbMonetized);
        rvUploads = findViewById(R.id.rvUploads);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        // Setup Category Spinner
        String[] categories = {"YouTube", "Facebook", "Instagram"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        findViewById(R.id.btnSubmitListing).setOnClickListener(v -> validateAndSubmit());
    }

    private void setupUploadSection() {
        // Add 3 default upload slots
        for (int i = 0; i < 3; i++) {
            uploadList.add(new ScreenshotUpload("Screenshot " + (i + 1)));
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 102 && resultCode == RESULT_OK && data != null && currentUploadPosition != -1) {
            Uri uri = data.getData();
            uploadAdapter.updateScreenshot(currentUploadPosition, uri);
        }
    }

    private void validateAndSubmit() {
        String title = etTitle.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String subs = etSubscribers.getText().toString().trim();
        String views = etViews.getText().toString().trim();
        String videos = etVideos.getText().toString().trim();
        String age = etAccountAge.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        int isMonetized = cbMonetized.isChecked() ? 1 : 0;

        if (title.isEmpty() || priceStr.isEmpty() || subs.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        int sellerId = SharedPrefManager.getInstance(this).getUserId();

        // Prepare screenshots
        StringBuilder sb = new StringBuilder();
        for (ScreenshotUpload upload : uploadList) {
            if (upload.getBase64() != null) {
                if (sb.length() > 0) sb.append(",");
                sb.append(upload.getBase64());
            }
        }

        RetrofitClient.getInstance().getApi().postListing(sellerId, title, desc, price, category, subs, views, videos, "0", age, isMonetized, sb.toString())
                .enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isError()) {
                    Toast.makeText(PostListingActivity.this, "Listing published!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(PostListingActivity.this, "Error publishing listing", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(PostListingActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

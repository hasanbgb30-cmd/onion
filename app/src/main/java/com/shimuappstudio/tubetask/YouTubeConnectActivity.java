package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;

import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class YouTubeConnectActivity extends BaseActivity {

    private TextView tvStatusTitle, tvStatusDesc, tvChannelName, tvChannelId;
    private View cardChannelInfo;
    private Button btnConnect, btnDisconnect;
    private ProgressBar progressBar;
    private SharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_youtube_connect);

        prefManager = SharedPrefManager.getInstance(this);

        initViews();
        checkStatus();
    }

    private void initViews() {
        tvStatusTitle = findViewById(R.id.tvStatusTitle);
        tvStatusDesc = findViewById(R.id.tvStatusDesc);
        tvChannelName = findViewById(R.id.tvChannelName);
        tvChannelId = findViewById(R.id.tvChannelId);
        cardChannelInfo = findViewById(R.id.cardChannelInfo);
        btnConnect = findViewById(R.id.btnConnect);
        btnDisconnect = findViewById(R.id.btnDisconnect);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        btnConnect.setOnClickListener(v -> startOAuth());
        btnDisconnect.setOnClickListener(v -> disconnect());
    }

    private void checkStatus() {
        progressBar.setVisibility(View.VISIBLE);
        int userId = prefManager.getUserId();
        String deviceId = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);

        RetrofitClient.getInstance().getApi().getYoutubeStatus(userId, deviceId).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse res = response.body();
                    updateUI(res.isYoutubeConnected(), res.getYoutubeChannelName());
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                // Fallback to local cache if network fails
                updateUI(prefManager.isYoutubeConnected(), prefManager.getYoutubeChannelName());
            }
        });
    }

    private void updateUI(boolean connected, String channelName) {
        prefManager.setYoutubeConnected(connected, channelName);

        if (connected) {
            tvStatusTitle.setText("✓ YouTube Connected");
            tvStatusTitle.setTextColor(getResources().getColor(R.color.success_green, null));
            tvStatusDesc.setText("Your account is linked. You can complete tasks.");
            cardChannelInfo.setVisibility(View.VISIBLE);
            tvChannelName.setText(channelName);
            btnConnect.setVisibility(View.GONE);
            btnDisconnect.setVisibility(View.VISIBLE);
        } else {
            tvStatusTitle.setText("YouTube Account Required");
            tvStatusTitle.setTextColor(getResources().getColor(R.color.black, null));
            tvStatusDesc.setText("Connect your YouTube account to complete subscription tasks.");
            cardChannelInfo.setVisibility(View.GONE);
            btnConnect.setVisibility(View.VISIBLE);
            btnDisconnect.setVisibility(View.GONE);
        }
    }

    private void startOAuth() {
        int userId = prefManager.getUserId();
        String url = "https://arshihadislam.blog/api/youtube_init.php?user_id=" + userId;
        
        CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
        CustomTabsIntent customTabsIntent = builder.build();
        customTabsIntent.launchUrl(this, Uri.parse(url));
    }

    private void disconnect() {
        // Implement disconnect API if needed, for now just local
        prefManager.setYoutubeConnected(false, "");
        updateUI(false, "");
        Toast.makeText(this, "Disconnected", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-check status when returning from browser
        checkStatus();
    }
}

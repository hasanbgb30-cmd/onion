package com.shimuappstudio.tubetask;

import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;
import com.shimuappstudio.tubetask.utils.LocaleHelper;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Handler;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.models.AuthResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BaseActivity extends AppCompatActivity {
    private static final long ONLINE_UPDATE_INTERVAL = 30000; // 30 seconds
    private final Handler onlineHandler = new Handler();
    private final Runnable onlineRunnable = new Runnable() {
        @Override
        public void run() {
            updateUserOnlineStatus();
            onlineHandler.postDelayed(this, ONLINE_UPDATE_INTERVAL);
        }
    };

    @Override
    protected void attachBaseContext(Context newBase) {
        String language = SharedPrefManager.getInstance(newBase).getLanguage();
        String langCode = (language.equalsIgnoreCase("Bengali") || language.equalsIgnoreCase("bn")) ? "bn" : "en";
        super.attachBaseContext(LocaleHelper.setLocale(newBase, langCode));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        updateStatusBarColor();
    }

    @Override
    protected void onResume() {
        super.onResume();
        onlineHandler.post(onlineRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        onlineHandler.removeCallbacks(onlineRunnable);
    }

    private void updateUserOnlineStatus() {
        int userId = SharedPrefManager.getInstance(this).getUserId();
        if (userId != -1) {
            RetrofitClient.getInstance().getApi().updateOnlineStatus(userId).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {}
                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {}
            });
        }
    }

    private void updateStatusBarColor() {
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
    }
}

package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.shimuappstudio.tubetask.fragments.HomeFragment;
import com.shimuappstudio.tubetask.fragments.ProfileFragment;
import com.shimuappstudio.tubetask.fragments.TaskFragment;
import com.shimuappstudio.tubetask.fragments.WithdrawFragment;
import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.models.User;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.CurrencyFormatter;
import com.google.firebase.messaging.FirebaseMessaging;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.MenuItem;

import com.shimuappstudio.tubetask.adapters.NotificationAdapter;
import com.shimuappstudio.tubetask.models.NotificationItem;
import com.shimuappstudio.tubetask.models.NotificationResponse;
import java.util.ArrayList;
import java.util.List;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.ProgressBar;
import com.shimuappstudio.tubetask.utils.LocaleHelper;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AlertDialog;
import java.util.concurrent.TimeUnit;

public class MainActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private TextView tvToolbarBalance, tvToolbarName;
    private ImageView ivToolbarUserImage;
    private SharedPrefManager prefManager;
    private NavigationView navigationView;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                // Permissions handled
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        prefManager = SharedPrefManager.getInstance(this);

        // Firebase Messaging Setup
        FirebaseMessaging.getInstance().subscribeToTopic("all_users");
        updateFcmTokenOnServer();

        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Custom Toolbar Controls
        ImageView ivMenu = findViewById(R.id.ivMenu);
        ImageView ivNotification = findViewById(R.id.ivNotification);
        ivToolbarUserImage = findViewById(R.id.ivToolbarUserImage);
        tvToolbarBalance = findViewById(R.id.tvToolbarBalance);
        tvToolbarName = findViewById(R.id.tvToolbarName);

        prefManager = SharedPrefManager.getInstance(this);

        // Load Cached Data First for immediate response
        loadCachedUserData();

        // Fetch Live Data from Database
        fetchLiveUserData();

        ivMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        ivNotification.setOnClickListener(v -> showNotificationPopup());
        tvToolbarBalance.setOnClickListener(v -> {
            tvToolbarBalance.setText("Loading...");
            fetchLiveUserData();
        });

        // Sidebar Logout
        findViewById(R.id.llLogout).setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            showLogoutDialog();
        });

        setupCustomBottomNav();

        // Set default fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new HomeFragment()).commit();
        }

        // Set Navigation Header Data (initial load)
        updateNavHeader();

        // Check if we should show welcome dialog
        if (getIntent().getBooleanExtra("show_welcome", false)) {
            showWelcomeDialog(prefManager.getUserName());
        }

        handleActionLink(getIntent().getStringExtra("action_link"));

        checkAndRequestPermissions();
    }

    private void checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean hasNotificationPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
            boolean hasStoragePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;

            if (!hasNotificationPermission || !hasStoragePermission) {
                if (shouldAskPermissionToday()) {
                    showPermissionExplanationDialog();
                }
            }
        } else {
            boolean hasStoragePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
            if (!hasStoragePermission) {
                if (shouldAskPermissionToday()) {
                    showPermissionExplanationDialog();
                }
            }
        }
    }

    private boolean shouldAskPermissionToday() {
        long lastRequest = prefManager.getLastPermissionRequestTime();
        long currentTime = System.currentTimeMillis();
        return (currentTime - lastRequest) > TimeUnit.DAYS.toMillis(1);
    }

    private void showPermissionExplanationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_permission_request, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        view.findViewById(R.id.btnAllow).setOnClickListener(v -> {
            dialog.dismiss();
            prefManager.setLastPermissionRequestTime(System.currentTimeMillis());
            requestNecessaryPermissions();
        });

        view.findViewById(R.id.btnMaybeLater).setOnClickListener(v -> {
            dialog.dismiss();
            prefManager.setLastPermissionRequestTime(System.currentTimeMillis());
        });

        dialog.show();
    }

    private void requestNecessaryPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.POST_NOTIFICATIONS,
                    Manifest.permission.READ_MEDIA_IMAGES
            });
        } else {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.READ_EXTERNAL_STORAGE
            });
        }
    }

    private void handleActionLink(String link) {
        if (link == null || link.isEmpty()) return;
        
        if (link.contains("history")) {
            startActivity(new Intent(this, TaskHistoryActivity.class));
        } else if (link.contains("tasks")) {
            startActivity(new Intent(this, SubscribeTaskActivity.class));
        } else if (link.contains("profile")) {
            selectTab(4);
        } else if (link.contains("youtube/connected")) {
            startActivity(new Intent(this, YouTubeConnectActivity.class));
            Toast.makeText(this, "YouTube Account Connected!", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateFcmTokenOnServer() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                String token = task.getResult();
                prefManager.setFcmToken(token);
                
                int userId = prefManager.getUserId();
                if (userId != -1) {
                    RetrofitClient.getInstance().getApi().updateFcmToken(userId, token).enqueue(new Callback<AuthResponse>() {
                        @Override
                        public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {}
                        @Override
                        public void onFailure(Call<AuthResponse> call, Throwable t) {}
                    });
                }
            }
        });
    }

    private void setupCustomBottomNav() {
        LinearLayout navTask = findViewById(R.id.nav_task_btn);
        LinearLayout navTeam = findViewById(R.id.nav_team_btn);
        LinearLayout navWithdraw = findViewById(R.id.nav_withdraw_btn);
        LinearLayout navProfile = findViewById(R.id.nav_profile_btn);
        androidx.cardview.widget.CardView fabHome = findViewById(R.id.fab_home);
        androidx.cardview.widget.CardView fabSupport = findViewById(R.id.fab_support);

        navTask.setOnClickListener(v -> selectTab(1));
        navTeam.setOnClickListener(v -> selectTab(2));
        navWithdraw.setOnClickListener(v -> selectTab(3));
        navProfile.setOnClickListener(v -> selectTab(4));
        fabHome.setOnClickListener(v -> selectTab(0));
        fabSupport.setOnClickListener(v -> Toast.makeText(this, "Support Clicked", Toast.LENGTH_SHORT).show());
    }

    private void selectTab(int index) {
        Fragment selectedFragment = null;
        updateTabUI(index);

        switch (index) {
            case 0:
                selectedFragment = new HomeFragment();
                break;
            case 1:
                selectedFragment = new TaskFragment();
                break;
            case 2:
                // For now use placeholder for Team
                selectedFragment = new TaskFragment(); 
                break;
            case 3:
                selectedFragment = new WithdrawFragment();
                break;
            case 4:
                selectedFragment = new ProfileFragment();
                break;
        }

        if (selectedFragment != null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, selectedFragment).commit();
        }
    }

    private void updateTabUI(int index) {
        int activeColor = ContextCompat.getColor(this, R.color.yt_red);
        int inactiveColor = android.graphics.Color.parseColor("#88FFFFFF");

        // Reset all
        resetTab(findViewById(R.id.iv_task), findViewById(R.id.tv_task), findViewById(R.id.indicator_task), inactiveColor);
        resetTab(findViewById(R.id.iv_team), findViewById(R.id.tv_team), findViewById(R.id.indicator_team), inactiveColor);
        resetTab(findViewById(R.id.iv_withdraw), findViewById(R.id.tv_withdraw), findViewById(R.id.indicator_withdraw), inactiveColor);
        resetTab(findViewById(R.id.iv_profile), findViewById(R.id.tv_profile), findViewById(R.id.indicator_profile), inactiveColor);

        // Set active
        switch (index) {
            case 1:
                setActiveTab(findViewById(R.id.iv_task), findViewById(R.id.tv_task), findViewById(R.id.indicator_task), activeColor);
                break;
            case 2:
                setActiveTab(findViewById(R.id.iv_team), findViewById(R.id.tv_team), findViewById(R.id.indicator_team), activeColor);
                break;
            case 3:
                setActiveTab(findViewById(R.id.iv_withdraw), findViewById(R.id.tv_withdraw), findViewById(R.id.indicator_withdraw), activeColor);
                break;
            case 4:
                setActiveTab(findViewById(R.id.iv_profile), findViewById(R.id.tv_profile), findViewById(R.id.indicator_profile), activeColor);
                break;
        }
    }

    private void resetTab(ImageView iv, TextView tv, android.view.View indicator, int color) {
        iv.setColorFilter(color);
        tv.setTextColor(color);
        indicator.setVisibility(android.view.View.INVISIBLE);
    }

    private void showNotificationPopup() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_notifications, null);
        builder.setView(view);

        RecyclerView rvNotifications = view.findViewById(R.id.rvNotifications);
        ProgressBar pbNotifications = view.findViewById(R.id.pbNotifications);
        TextView tvNoNotifications = view.findViewById(R.id.tvNoNotifications);

        List<NotificationItem> notificationList = new ArrayList<>();
        NotificationAdapter adapter = new NotificationAdapter(this, notificationList, item -> {
            Intent intent = new Intent(this, NotificationDetailsActivity.class);
            intent.putExtra("notification", item);
            startActivity(intent);
        });

        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        rvNotifications.setAdapter(adapter);

        pbNotifications.setVisibility(View.VISIBLE);
        int userId = prefManager.getUserId();

        RetrofitClient.getInstance().getApi().getNotifications(userId).enqueue(new Callback<NotificationResponse>() {
            @Override
            public void onResponse(Call<NotificationResponse> call, Response<NotificationResponse> response) {
                pbNotifications.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    NotificationResponse res = response.body();
                    if (!res.isError() && res.getNotifications() != null) {
                        notificationList.clear();
                        notificationList.addAll(res.getNotifications());
                        adapter.notifyDataSetChanged();
                        
                        if (notificationList.isEmpty()) {
                            tvNoNotifications.setVisibility(View.VISIBLE);
                        } else {
                            tvNoNotifications.setVisibility(View.GONE);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<NotificationResponse> call, Throwable t) {
                pbNotifications.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Error fetching notifications", Toast.LENGTH_SHORT).show();
            }
        });

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }

    private void setActiveTab(ImageView iv, TextView tv, android.view.View indicator, int color) {
        iv.setColorFilter(color);
        tv.setTextColor(color);
        indicator.setVisibility(android.view.View.VISIBLE);
    }

    private void showWelcomeDialog(String userName) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_welcome, null);
        builder.setView(view);

        TextView tvWelcomeMessage = view.findViewById(R.id.tvWelcomeMessage);
        android.view.View btnGetStarted = view.findViewById(R.id.btnGetStarted);

        String congrats = getString(R.string.congratulations, userName);
        tvWelcomeMessage.setText(congrats);

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnGetStarted.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void loadCachedUserData() {
        tvToolbarName.setText(prefManager.getUserName());
        tvToolbarBalance.setText(getString(R.string.see_balance));

        String userImageUrl = prefManager.getUserImage();
        if (userImageUrl != null && !userImageUrl.isEmpty()) {
            Glide.with(this)
                    .load(userImageUrl)
                    .circleCrop()
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.ic_person)
                    .into(ivToolbarUserImage);
        }
    }

    public void fetchLiveUserData() {
        int userId = prefManager.getUserId();
        if (userId == -1) return;

        String deviceId = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);

        RetrofitClient.getInstance().getApi().getUserData(userId, deviceId).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    if (!authResponse.isError() && authResponse.getUser() != null) {
                        User user = authResponse.getUser();
                        prefManager.saveUser(user);
                        
                        tvToolbarName.setText(user.getName());
                        // Keep "See Balance" or update to amount? 
                        // The user said: "সি ব্যালেন্স লেখা থাকবে ক্লিক করলে আপডেট কারেন্ট ব্যালেন্স দেখাবে"
                        // So by default it shows "See Balance". 
                        // If it's already "Loading...", we update it to amount.
                        if (tvToolbarBalance.getText().toString().equals("Loading...")) {
                            tvToolbarBalance.setText(CurrencyFormatter.formatByLocation(MainActivity.this, user.getBalance()));
                        }

                        if (user.getImage() != null && !user.getImage().isEmpty()) {
                            Glide.with(MainActivity.this)
                                    .load(user.getImage())
                                    .circleCrop()
                                    .placeholder(R.drawable.logo)
                                    .error(R.drawable.ic_person)
                                    .into(ivToolbarUserImage);
                        }

                        updateNavHeader();
                    }
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                if (tvToolbarBalance.getText().toString().equals("Loading...")) {
                    tvToolbarBalance.setText(getString(R.string.see_balance));
                }
            }
        });
    }

    private void updateNavHeader() {
        if (navigationView == null) return;
        android.view.View headerView = navigationView.getHeaderView(0);
        TextView navName = headerView.findViewById(R.id.nav_header_name);
        TextView navEmail = headerView.findViewById(R.id.nav_header_email);
        ImageView navImage = headerView.findViewById(R.id.nav_header_image);

        navName.setText(prefManager.getUserName());
        navEmail.setText(prefManager.getUserEmail());

        String userImageUrl = prefManager.getUserImage();
        if (userImageUrl != null && !userImageUrl.isEmpty()) {
            Glide.with(this)
                    .load(userImageUrl)
                    .circleCrop()
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.ic_person)
                    .into(navImage);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_profile_side) {
            Toast.makeText(this, "Profile Clicked", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_settings) {
            Toast.makeText(this, "Settings Clicked", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_privacy) {
            Toast.makeText(this, "Privacy Policy Clicked", Toast.LENGTH_SHORT).show();
        }
        
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    private void showLogoutDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_logout, null);
        builder.setView(view);

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        view.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            dialog.dismiss();
            prefManager.setLoggedIn(false);
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        dialog.show();
    }
}
package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.viewpager2.widget.ViewPager2;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayoutMediator;
import com.shimuappstudio.tubetask.adapters.ScreenshotSliderAdapter;
import com.shimuappstudio.tubetask.adapters.ThumbnailAdapter;
import com.shimuappstudio.tubetask.models.BuySellItem;

import android.widget.Toast;
import com.shimuappstudio.tubetask.adapters.BuySellAdapter;
import com.shimuappstudio.tubetask.models.BuySellResponse;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.adapters.BidAdapter;
import com.shimuappstudio.tubetask.models.BidItem;
import com.shimuappstudio.tubetask.models.BidResponse;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;
import com.shimuappstudio.tubetask.utils.TimeUtils;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuySellDetailsActivity extends BaseActivity {

    private ViewPager2 viewPagerScreenshots;
    private RecyclerView rvThumbnails, rvSuggested;
    private ThumbnailAdapter thumbnailAdapter;
    private BuySellAdapter suggestedAdapter;
    private List<BuySellItem> suggestedList = new ArrayList<>();
    private List<BidItem> bidList = new ArrayList<>();
    private BidAdapter bidAdapter;
    private RecyclerView rvBids;
    private BuySellItem item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_sell_details);

        item = (BuySellItem) getIntent().getSerializableExtra("item");
        if (item == null) {
            finish();
            return;
        }

        initViews();
        setupData();
    }

    private void initViews() {
        viewPagerScreenshots = findViewById(R.id.viewPagerScreenshots);
        rvThumbnails = findViewById(R.id.rvThumbnails);
        rvSuggested = findViewById(R.id.rvSuggested);
        rvBids = findViewById(R.id.rvBids);
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
    }

    private void setupData() {
        ((TextView) findViewById(R.id.tvTitle)).setText(item.getTitle());
        ((TextView) findViewById(R.id.tvSku)).setText("SKU: #" + item.getSku());
        ((TextView) findViewById(R.id.tvCategory)).setText(item.getCategory());
        ((TextView) findViewById(R.id.tvPrice)).setText("৳" + String.format("%.0f", item.getPrice()));
        
        String unit = "YouTube".equalsIgnoreCase(item.getCategory()) ? "Subscribers" : "Followers";
        ((TextView) findViewById(R.id.tvSubscribersLabel)).setText(unit);
        ((TextView) findViewById(R.id.tvSubscribers)).setText(item.getSubscribers());

        ((TextView) findViewById(R.id.tvMonetized)).setText(item.isMonetized() ? "YES" : "NO");
        ((TextView) findViewById(R.id.tvAccountAge)).setText("Account Age: " + item.getAccountAge());
        ((TextView) findViewById(R.id.tvDescription)).setText(item.getDescription());
        ((TextView) findViewById(R.id.tvViews)).setText(item.getViewsCount() + " Views");
        ((TextView) findViewById(R.id.tvSavedCount)).setText(item.getSavedCount() + " saved");

        // Seller Info in Card
        ((TextView) findViewById(R.id.tvSellerName)).setText(item.getSellerName());
        ((TextView) findViewById(R.id.tvSellerRole)).setText("Top Rated Seller");
        
        TextView tvStatus = findViewById(R.id.tvStatus);
        if (tvStatus != null) {
            String status = TimeUtils.getTimeAgo(item.getSellerLastActive());
            tvStatus.setText(status);
            if ("Online".equalsIgnoreCase(status)) {
                tvStatus.setTextColor(android.graphics.Color.parseColor("#27AE60"));
            } else {
                tvStatus.setTextColor(android.graphics.Color.GRAY);
            }
        }

        if (item.getScreenshots() != null && !item.getScreenshots().isEmpty()) {
            ScreenshotSliderAdapter adapter = new ScreenshotSliderAdapter(this, item.getScreenshots());
            viewPagerScreenshots.setAdapter(adapter);
            setupThumbnails();
        }

        findViewById(R.id.btnViewPage).setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(item.getLink()));
            startActivity(i);
        });

        View.OnClickListener contactSellerListener = v -> {
            Intent intent = new Intent(this, MessageActivity.class);
            intent.putExtra("other_id", item.getSellerId());
            intent.putExtra("other_name", item.getSellerName());
            startActivity(intent);
        };

        findViewById(R.id.btnContactSellerBottom).setOnClickListener(contactSellerListener);

        findViewById(R.id.btnPlaceBidBottom).setOnClickListener(v -> showPlaceBidDialog());

        setupBids();
        setupSuggestedItems();
    }

    private void setupBids() {
        int userId = SharedPrefManager.getInstance(this).getUserId();
        boolean isSeller = (userId == item.getSellerId());

        bidAdapter = new BidAdapter(this, bidList, isSeller, bid -> confirmDeal(bid));
        rvBids.setLayoutManager(new LinearLayoutManager(this));
        rvBids.setAdapter(bidAdapter);

        fetchBids();
    }

    private void fetchBids() {
        RetrofitClient.getInstance().getApi().getBids(item.getId()).enqueue(new Callback<BidResponse>() {
            @Override
            public void onResponse(Call<BidResponse> call, Response<BidResponse> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isError()) {
                    bidList.clear();
                    bidList.addAll(response.body().getBids());
                    bidAdapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<BidResponse> call, Throwable t) {}
        });
    }

    private void showPlaceBidDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_place_bid, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        EditText etAmount = view.findViewById(R.id.etBidAmount);
        view.findViewById(R.id.btnSubmitBid).setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            if (amountStr.isEmpty()) return;
            double amount = Double.parseDouble(amountStr);
            
            int userId = SharedPrefManager.getInstance(this).getUserId();
            RetrofitClient.getInstance().getApi().placeBid(userId, item.getId(), amount).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    if (response.isSuccessful() && response.body() != null && !response.body().isError()) {
                        Toast.makeText(BuySellDetailsActivity.this, "Bid placed!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchBids();
                    }
                }
                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {}
            });
        });

        view.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void confirmDeal(BidItem bid) {
        // Create Group Chat (Seller + Buyer + Admin)
        RetrofitClient.getInstance().getApi().createGroupChat(item.getId(), item.getSellerId(), bid.getUserId()).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isError()) {
                    Toast.makeText(BuySellDetailsActivity.this, "Deal confirmed! Group chat created.", Toast.LENGTH_LONG).show();
                    // Optional: Navigate to group chat activity
                }
            }
            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {}
        });
    }

    private void setupSuggestedItems() {
        ((TextView) findViewById(R.id.tvSuggestedHeader)).setText("More " + item.getCategory() + " for Sale");

        suggestedAdapter = new BuySellAdapter(this, suggestedList, suggestedItem -> {
            Intent intent = new Intent(this, BuySellDetailsActivity.class);
            intent.putExtra("item", suggestedItem);
            startActivity(intent);
            finish(); // Finish current to show new one (standard recommended UX for same-type pages)
        });

        rvSuggested.setLayoutManager(new LinearLayoutManager(this));
        rvSuggested.setAdapter(suggestedAdapter);

        fetchSuggestedData();
    }

    private void fetchSuggestedData() {
        RetrofitClient.getInstance().getApi().getBuySellListings(item.getCategory(), "", "").enqueue(new Callback<BuySellResponse>() {
            @Override
            public void onResponse(Call<BuySellResponse> call, Response<BuySellResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (!response.body().isError()) {
                        suggestedList.clear();
                        for (BuySellItem listItem : response.body().getListings()) {
                            // Don't show the current item in suggestions
                            if (listItem.getId() != item.getId()) {
                                suggestedList.add(listItem);
                            }
                        }
                        suggestedAdapter.notifyDataSetChanged();
                    }
                }
            }

            @Override
            public void onFailure(Call<BuySellResponse> call, Throwable t) {
                // Silently ignore or log suggested errors
            }
        });
    }

    private void setupThumbnails() {
        thumbnailAdapter = new ThumbnailAdapter(this, item.getScreenshots(), position -> {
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
}
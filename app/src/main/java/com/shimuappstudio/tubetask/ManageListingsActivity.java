package com.shimuappstudio.tubetask;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.shimuappstudio.tubetask.adapters.MyListingsAdapter;
import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.models.BuySellItem;
import com.shimuappstudio.tubetask.models.BuySellResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageListingsActivity extends BaseActivity {

    private RecyclerView rvMyListings;
    private MyListingsAdapter adapter;
    private List<BuySellItem> itemList = new ArrayList<>();
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_listings);

        initViews();
        fetchMyListings();
    }

    private void initViews() {
        rvMyListings = findViewById(R.id.rvMyListings);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        rvMyListings.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MyListingsAdapter(this, itemList, new MyListingsAdapter.OnActionClickListener() {
            @Override
            public void onSoldClick(BuySellItem item) {
                updateStatus(item.getId(), "sold");
            }

            @Override
            public void onEditClick(BuySellItem item) {
                // Implement edit logic (open PostListing with data)
                Toast.makeText(ManageListingsActivity.this, "Edit feature coming soon", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeleteClick(BuySellItem item) {
                updateStatus(item.getId(), "deleted");
            }
        });
        rvMyListings.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::fetchMyListings);
    }

    private void fetchMyListings() {
        progressBar.setVisibility(View.VISIBLE);
        int userId = SharedPrefManager.getInstance(this).getUserId();
        RetrofitClient.getInstance().getApi().getMyListings(userId).enqueue(new Callback<BuySellResponse>() {
            @Override
            public void onResponse(Call<BuySellResponse> call, Response<BuySellResponse> response) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    if (!response.body().isError()) {
                        itemList.clear();
                        itemList.addAll(response.body().getListings());
                        adapter.notifyDataSetChanged();
                    }
                }
            }

            @Override
            public void onFailure(Call<BuySellResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
            }
        });
    }

    private void updateStatus(int listingId, String status) {
        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getInstance().getApi().updateListingStatus(listingId, status).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && !response.body().isError()) {
                    Toast.makeText(ManageListingsActivity.this, "Action successful", Toast.LENGTH_SHORT).show();
                    fetchMyListings();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
            }
        });
    }
}

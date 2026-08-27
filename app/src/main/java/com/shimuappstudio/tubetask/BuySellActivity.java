package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.tabs.TabLayout;
import com.shimuappstudio.tubetask.adapters.BuySellAdapter;
import com.shimuappstudio.tubetask.models.BuySellItem;
import com.shimuappstudio.tubetask.models.BuySellResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

public class BuySellActivity extends BaseActivity {

    private RecyclerView rvListings;
    private BuySellAdapter adapter;
    private List<BuySellItem> itemList = new ArrayList<>();
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TabLayout tabLayout;
    private EditText etSearch;
    private Spinner spinnerSortNewest, spinnerSortPrice;
    private String currentCategory = "all";
    private String currentSearch = "";
    private String currentSort = "newest"; // newest, oldest, price_low, price_high

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_sell);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        rvListings = findViewById(R.id.rvListings);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        tabLayout = findViewById(R.id.tabLayout);
        etSearch = findViewById(R.id.etSearch);
        spinnerSortNewest = findViewById(R.id.spinnerSortNewest);
        spinnerSortPrice = findViewById(R.id.spinnerSortPrice);

        setupSpinners();

        rvListings.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BuySellAdapter(this, itemList, item -> {
            Intent intent = new Intent(this, BuySellDetailsActivity.class);
            intent.putExtra("item", item);
            startActivity(intent);
        });
        rvListings.setAdapter(adapter);

        findViewById(R.id.fabSell).setOnClickListener(v -> {
            startActivity(new Intent(this, PostListingActivity.class));
        });

        findViewById(R.id.ivMyListings).setOnClickListener(v -> {
            startActivity(new Intent(this, ManageListingsActivity.class));
        });

        findViewById(R.id.ivMyChats).setOnClickListener(v -> {
            startActivity(new Intent(this, ChatListActivity.class));
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearch = s.toString();
                // Real-time search is already handled by fetchListings() being called here
                fetchListings();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentCategory = tab.getText().toString().toLowerCase();
                fetchListings();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        swipeRefresh.setOnRefreshListener(this::fetchListings);

        fetchListings();
    }

    private void setupSpinners() {
        // Newest/Oldest Spinner
        String[] dateOptions = {"Newest", "Oldest"};
        ArrayAdapter<String> dateAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dateOptions);
        dateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSortNewest.setAdapter(dateAdapter);

        spinnerSortNewest.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentSort = (position == 0) ? "newest" : "oldest";
                fetchListings();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Price Spinner
        String[] priceOptions = {"Price: Low to High", "Price: High to Low"};
        ArrayAdapter<String> priceAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, priceOptions);
        priceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSortPrice.setAdapter(priceAdapter);

        spinnerSortPrice.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentSort = (position == 0) ? "price_low" : "price_high";
                fetchListings();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchListings() {
        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getInstance().getApi().getBuySellListings(currentCategory, currentSearch, currentSort).enqueue(new Callback<BuySellResponse>() {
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
                Toast.makeText(BuySellActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
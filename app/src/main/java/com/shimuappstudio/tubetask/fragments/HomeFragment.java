package com.shimuappstudio.tubetask.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.shimuappstudio.tubetask.BoostChannelActivity;
import com.shimuappstudio.tubetask.BuySellActivity;
import com.shimuappstudio.tubetask.MainActivity;
import com.shimuappstudio.tubetask.R;
import com.shimuappstudio.tubetask.SubscribeTaskActivity;
import com.shimuappstudio.tubetask.YoutubeViewsActivity;
import com.shimuappstudio.tubetask.adapters.SliderAdapter;
import com.shimuappstudio.tubetask.models.HomeDataResponse;
import com.shimuappstudio.tubetask.models.SliderItem;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.CurrencyFormatter;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private ViewPager2 viewPager2;
    private TextView tvMarquee, tvMaxSubscribeReward, tvMaxViewReward;
    private SwipeRefreshLayout swipeRefreshLayout;
    private Handler sliderHandler = new Handler();
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "slider_cache";
    private static final String KEY_SLIDER_DATA = "cached_sliders";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvMarquee = view.findViewById(R.id.tvMarquee);
        tvMaxSubscribeReward = view.findViewById(R.id.tvMaxSubscribeReward);
        tvMaxViewReward = view.findViewById(R.id.tvMaxViewReward);
        viewPager2 = view.findViewById(R.id.viewPagerSlider);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        tvMarquee.setSelected(true);

        setupSliderConfig();
        loadCachedSlider(); // Load cached data first
        fetchHomeData();

        swipeRefreshLayout.setOnRefreshListener(() -> {
            fetchHomeData();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).fetchLiveUserData();
            }
        });

        // Task Categories Click Listeners
        CardView cardSubscribeTask = view.findViewById(R.id.cardSubscribeTask);
        CardView cardYoutubeViews = view.findViewById(R.id.cardYoutubeViews);
        CardView cardBuySell = view.findViewById(R.id.cardBuySell);
        CardView cardBoostChannel = view.findViewById(R.id.cardBoostChannel);

        cardSubscribeTask.setOnClickListener(v -> startActivity(new Intent(getContext(), SubscribeTaskActivity.class)));
        cardYoutubeViews.setOnClickListener(v -> startActivity(new Intent(getContext(), YoutubeViewsActivity.class)));
        cardBuySell.setOnClickListener(v -> startActivity(new Intent(getContext(), BuySellActivity.class)));
        cardBoostChannel.setOnClickListener(v -> startActivity(new Intent(getContext(), BoostChannelActivity.class)));

        return view;
    }

    private void loadCachedSlider() {
        String json = sharedPreferences.getString(KEY_SLIDER_DATA, null);
        if (json != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<List<SliderItem>>() {}.getType();
            List<SliderItem> cachedItems = gson.fromJson(json, type);
            if (cachedItems != null && !cachedItems.isEmpty()) {
                viewPager2.setAdapter(new SliderAdapter(cachedItems));
            }
        }
    }

    private void saveSliderToCache(List<SliderItem> items) {
        Gson gson = new Gson();
        String json = gson.toJson(items);
        sharedPreferences.edit().putString(KEY_SLIDER_DATA, json).apply();
    }

    private void setupSliderConfig() {
        viewPager2.setClipToPadding(false);
        viewPager2.setClipChildren(false);
        viewPager2.setOffscreenPageLimit(3);
        viewPager2.getChildAt(0).setOverScrollMode(View.OVER_SCROLL_NEVER);

        CompositePageTransformer compositePageTransformer = new CompositePageTransformer();
        compositePageTransformer.addTransformer(new MarginPageTransformer(40));
        compositePageTransformer.addTransformer((page, position) -> {
            float r = 1 - Math.abs(position);
            page.setScaleY(0.85f + r * 0.15f);
        });

        viewPager2.setPageTransformer(compositePageTransformer);
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                sliderHandler.removeCallbacks(sliderRunnable);
                sliderHandler.postDelayed(sliderRunnable, 3000);
            }
        });
    }

    private void fetchHomeData() {
        RetrofitClient.getInstance().getApi().getHomeData().enqueue(new Callback<HomeDataResponse>() {
            @Override
            public void onResponse(Call<HomeDataResponse> call, Response<HomeDataResponse> response) {
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    HomeDataResponse data = response.body();
                    if (!data.isError()) {
                        // Update conversion rate from admin panel
                        CurrencyFormatter.setUsdToBdtRate(data.getUsdToBdtRate());

                        // Update Marquee
                        tvMarquee.setText(data.getMarquee());

                        // Update Slider and Cache
                        List<SliderItem> sliders = data.getSliders();
                        viewPager2.setAdapter(new SliderAdapter(sliders));
                        saveSliderToCache(sliders); // Save to cache (overwrites old data)

                        // Update Category Max Rewards
                        tvMaxSubscribeReward.setText("$" + String.format("%.2f", data.getMaxSubscribeReward()));
                        tvMaxViewReward.setText("$" + String.format("%.2f", data.getMaxViewReward()));
                    }
                }
            }

            @Override
            public void onFailure(Call<HomeDataResponse> call, Throwable t) {
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Error loading data", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            if (viewPager2.getAdapter() != null && viewPager2.getAdapter().getItemCount() > 0) {
                int nextItem = (viewPager2.getCurrentItem() + 1) % viewPager2.getAdapter().getItemCount();
                viewPager2.setCurrentItem(nextItem);
            }
        }
    };

    @Override
    public void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        sliderHandler.postDelayed(sliderRunnable, 3000);
    }
}

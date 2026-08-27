package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.shimuappstudio.tubetask.adapters.OnboardingAdapter;
import com.shimuappstudio.tubetask.models.OnboardingItem;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends BaseActivity {

    private ViewPager2 viewPager;
    private ImageView btnNext, btnPrevious;
    private TextView tvSkip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onboarding);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.onboardingMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewPager = findViewById(R.id.viewPager);
        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);
        tvSkip = findViewById(R.id.tvSkip);

        List<OnboardingItem> onboardingItems = new ArrayList<>();
        // Using drawable/onboarding1 for the first page as requested
        onboardingItems.add(new OnboardingItem("Welcome to Tube Task", "Start your journey to earn rewards easily and efficiently.", R.drawable.onboarding2));
        onboardingItems.add(new OnboardingItem("Watch and Earn", "Watch engaging content and earn points that you can redeem.", R.drawable.onboarding3)); // Placeholder image
        onboardingItems.add(new OnboardingItem("Fast Payouts", "Get your rewards quickly with our secure payment system.", R.drawable.onboarding4)); // Placeholder image

        OnboardingAdapter adapter = new OnboardingAdapter(onboardingItems);
        viewPager.setAdapter(adapter);

        btnNext.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() + 1 < adapter.getItemCount()) {
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1);
            } else {
                navigateToMain();
            }
        });

        btnPrevious.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() > 0) {
                viewPager.setCurrentItem(viewPager.getCurrentItem() - 1);
            }
        });

        tvSkip.setOnClickListener(v -> navigateToMain());

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position == 0) {
                    btnPrevious.setVisibility(View.GONE);
                } else {
                    btnPrevious.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void navigateToMain() {
        startActivity(new Intent(OnboardingActivity.this, SelectionActivity.class));
        finish();
    }
}

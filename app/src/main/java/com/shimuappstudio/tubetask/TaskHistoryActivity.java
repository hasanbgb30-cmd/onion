package com.shimuappstudio.tubetask;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.shimuappstudio.tubetask.adapters.HistoryAdapter;
import com.shimuappstudio.tubetask.models.Task;
import com.shimuappstudio.tubetask.models.TaskResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskHistoryActivity extends BaseActivity {

    private RecyclerView rvHistory;
    private HistoryAdapter adapter;
    private List<Task> historyList = new ArrayList<>();
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvNoHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_history);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvHistory = findViewById(R.id.rvHistory);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        tvNoHistory = findViewById(R.id.tvNoHistory);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(this, historyList);
        rvHistory.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::fetchHistory);

        fetchHistory();
    }

    private void fetchHistory() {
        progressBar.setVisibility(View.VISIBLE);
        int userId = SharedPrefManager.getInstance(this).getUserId();

        RetrofitClient.getInstance().getApi().getTaskHistory(userId).enqueue(new Callback<TaskResponse>() {
            @Override
            public void onResponse(Call<TaskResponse> call, Response<TaskResponse> response) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    if (!response.body().isError()) {
                        historyList.clear();
                        historyList.addAll(response.body().getTasks());
                        adapter.notifyDataSetChanged();

                        if (historyList.isEmpty()) {
                            tvNoHistory.setVisibility(View.VISIBLE);
                        } else {
                            tvNoHistory.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(TaskHistoryActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<TaskResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                Toast.makeText(TaskHistoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
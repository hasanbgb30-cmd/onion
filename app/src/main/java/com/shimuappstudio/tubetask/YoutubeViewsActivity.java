package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.shimuappstudio.tubetask.adapters.TaskAdapter;
import com.shimuappstudio.tubetask.models.Task;
import com.shimuappstudio.tubetask.models.TaskResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class YoutubeViewsActivity extends BaseActivity {

    private RecyclerView rvTasks;
    private TaskAdapter adapter;
    private List<Task> taskList = new ArrayList<>();
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvNoTasks, tvTotalTasksCount, tvCompletedTasksCount, tvTotalEarnedCount;
    private SharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_youtube_views);

        prefManager = SharedPrefManager.getInstance(this);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        rvTasks = findViewById(R.id.rvTasks);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        tvNoTasks = findViewById(R.id.tvNoTasks);
        tvTotalTasksCount = findViewById(R.id.tvTotalTasksCount);
        tvCompletedTasksCount = findViewById(R.id.tvCompletedTasksCount);
        tvTotalEarnedCount = findViewById(R.id.tvTotalEarnedCount);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, taskList, task -> {
            Intent intent = new Intent(this, TaskDetailsActivity.class);
            intent.putExtra("task", task);
            startActivity(intent);
        });
        rvTasks.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::fetchTasks);

        fetchTasks();
    }

    private void fetchTasks() {
        progressBar.setVisibility(View.VISIBLE);
        int userId = prefManager.getUserId();

        RetrofitClient.getInstance().getApi().getViewTasks(userId).enqueue(new Callback<TaskResponse>() {
            @Override
            public void onResponse(Call<TaskResponse> call, Response<TaskResponse> response) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    TaskResponse taskResponse = response.body();
                    if (!taskResponse.isError()) {
                        taskList.clear();
                        taskList.addAll(taskResponse.getTasks());
                        adapter.notifyDataSetChanged();

                        tvTotalTasksCount.setText(String.valueOf(taskResponse.getTotalTasks()));
                        tvCompletedTasksCount.setText(String.valueOf(taskResponse.getCompletedTasks()));
                        tvTotalEarnedCount.setText(taskResponse.getTotalEarned());

                        if (taskList.isEmpty()) {
                            tvNoTasks.setVisibility(View.VISIBLE);
                        } else {
                            tvNoTasks.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(YoutubeViewsActivity.this, taskResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<TaskResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                Toast.makeText(YoutubeViewsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
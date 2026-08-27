package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shimuappstudio.tubetask.adapters.ChatAdapter;
import com.shimuappstudio.tubetask.models.ChatItem;
import com.shimuappstudio.tubetask.models.ChatListResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatListActivity extends BaseActivity {

    private RecyclerView rvChats;
    private ChatAdapter adapter;
    private List<ChatItem> chatList = new ArrayList<>();
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        rvChats = findViewById(R.id.rvChats);
        progressBar = findViewById(R.id.progressBar);
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        rvChats.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChatAdapter(this, chatList, chat -> {
            Intent intent = new Intent(this, MessageActivity.class);
            intent.putExtra("other_id", chat.getOtherId());
            intent.putExtra("other_name", chat.getName());
            startActivity(intent);
        });
        rvChats.setAdapter(adapter);

        fetchChats();
    }

    private void fetchChats() {
        progressBar.setVisibility(View.VISIBLE);
        int userId = SharedPrefManager.getInstance(this).getUserId();
        RetrofitClient.getInstance().getApi().getChatList(userId).enqueue(new Callback<ChatListResponse>() {
            @Override
            public void onResponse(Call<ChatListResponse> call, Response<ChatListResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && !response.body().isError()) {
                    chatList.clear();
                    chatList.addAll(response.body().getChats());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ChatListResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
            }
        });
    }
}

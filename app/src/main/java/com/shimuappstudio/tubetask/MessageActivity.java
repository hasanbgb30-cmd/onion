package com.shimuappstudio.tubetask;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shimuappstudio.tubetask.adapters.MessageAdapter;
import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.models.MessageItem;
import com.shimuappstudio.tubetask.models.MessageResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MessageActivity extends BaseActivity {

    private RecyclerView rvMessages;
    private MessageAdapter adapter;
    private List<MessageItem> messageList = new ArrayList<>();
    private EditText etMessage;
    private View fabSend;
    private int otherId;
    private String otherName;
    private Handler handler = new Handler();
    private Runnable pollRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message);

        otherId = getIntent().getIntExtra("other_id", -1);
        otherName = getIntent().getStringExtra("other_name");

        if (otherId == -1) {
            finish();
            return;
        }

        initViews();
        setupRecyclerView();
        fetchMessages();

        pollRunnable = new Runnable() {
            @Override
            public void run() {
                fetchMessages();
                handler.postDelayed(this, 5000); // Poll every 5 seconds
            }
        };
        handler.postDelayed(pollRunnable, 5000);
    }

    private void initViews() {
        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        fabSend = findViewById(R.id.fabSend);
        TextView tvUserName = findViewById(R.id.tvUserName);
        tvUserName.setText(otherName);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        fabSend.setOnClickListener(v -> sendMessage());
    }

    private void setupRecyclerView() {
        adapter = new MessageAdapter(this, messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvMessages.setLayoutManager(layoutManager);
        rvMessages.setAdapter(adapter);
    }

    private void fetchMessages() {
        int userId = SharedPrefManager.getInstance(this).getUserId();
        RetrofitClient.getInstance().getApi().getMessages(userId, otherId).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (!response.body().isError()) {
                        List<MessageItem> newMessages = response.body().getMessages();
                        for (MessageItem msg : newMessages) {
                            msg.setSentByMe(msg.getSenderId() == userId);
                        }
                        
                        if (newMessages.size() > messageList.size()) {
                            messageList.clear();
                            messageList.addAll(newMessages);
                            adapter.notifyDataSetChanged();
                            rvMessages.smoothScrollToPosition(messageList.size() - 1);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {}
        });
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        int userId = SharedPrefManager.getInstance(this).getUserId();
        etMessage.setText("");

        // Optimistic UI update
        String currentTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        messageList.add(new MessageItem(text, true, currentTime));
        adapter.notifyItemInserted(messageList.size() - 1);
        rvMessages.smoothScrollToPosition(messageList.size() - 1);

        RetrofitClient.getInstance().getApi().sendMessage(userId, otherId, text).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isError()) {
                        Toast.makeText(MessageActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(MessageActivity.this, "Failed to send message", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(pollRunnable);
    }
}

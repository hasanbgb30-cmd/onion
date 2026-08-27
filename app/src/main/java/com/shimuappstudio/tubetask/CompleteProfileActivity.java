package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hbb20.CountryCodePicker;
import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CompleteProfileActivity extends BaseActivity {

    private EditText etMobile;
    private CountryCodePicker ccp;
    private Button btnSubmit;
    private SharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_profile);

        prefManager = SharedPrefManager.getInstance(this);

        etMobile = findViewById(R.id.etMobile);
        ccp = findViewById(R.id.ccp);
        btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> updateProfile());
    }

    private void updateProfile() {
        String mobile = etMobile.getText().toString().trim();
        if (mobile.isEmpty()) {
            Toast.makeText(this, "Mobile number is required", Toast.LENGTH_SHORT).show();
            return;
        }

        String fullMobile = ccp.getSelectedCountryCodeWithPlus() + mobile;
        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        int userId = prefManager.getUserId();

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Processing...");

        RetrofitClient.getInstance().getApi().updateMobile(userId, fullMobile, deviceId).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Continue");

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    if (!authResponse.isError() && authResponse.getUser() != null) {
                        prefManager.saveUser(authResponse.getUser());
                        Intent intent = new Intent(CompleteProfileActivity.this, MainActivity.class);
                        intent.putExtra("show_welcome", getIntent().getBooleanExtra("show_welcome", false));
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(CompleteProfileActivity.this, authResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Continue");
                Toast.makeText(CompleteProfileActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.graphics.Typeface;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.network.RetrofitClient;
import com.shimuappstudio.tubetask.utils.SharedPrefManager;

import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends BaseActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private View btnGoogle;
    private TextView tvSignUp;
    private CredentialManager credentialManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginScroll), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, 0, bars.right, Math.max(bars.bottom, ime.bottom));
            return insets;
        });

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogle = findViewById(R.id.btnGoogle);
        tvSignUp = findViewById(R.id.tvSignUp);

        credentialManager = CredentialManager.create(this);

        btnGoogle.setOnClickListener(v -> signInWithGoogle());

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                showErrorDialog("Email and Password are required");
                return;
            }

            String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
            String location = SharedPrefManager.getInstance(LoginActivity.this).getLocation();
            String language = SharedPrefManager.getInstance(LoginActivity.this).getLanguage();

            btnLogin.setEnabled(false);
            btnLogin.setText("Logging in...");

            RetrofitClient.getInstance().getApi().login(email, password, deviceId, location, language).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login Now");

                    if (response.isSuccessful() && response.body() != null) {
                        AuthResponse authResponse = response.body();
                        if (!authResponse.isError()) {
                            SharedPrefManager.getInstance(LoginActivity.this).saveUser(authResponse.getUser());
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        } else {
                            showErrorDialog(authResponse.getMessage());
                        }
                    } else {
                        showErrorDialog("Server Error. Please try again.");
                    }
                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login Now");
                    showErrorDialog("Network Error. Check your internet connection.");
                }
            });
        });

        setupSignUpClickableSpan();
    }

    private void signInWithGoogle() {
        GetGoogleIdOption googleIdOption = new GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId("176432977113-km8aj298k75ba50kmtb2ln0b99velo4t.apps.googleusercontent.com")
                .setAutoSelectEnabled(true)
                .build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build();

        credentialManager.getCredentialAsync(this, request, null, ContextCompat.getMainExecutor(this), new androidx.credentials.CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
            @Override
            public void onResult(GetCredentialResponse result) {
                handleGoogleSignInResult(result);
            }

            @Override
            public void onError(@NonNull GetCredentialException e) {
                showErrorDialog("Google Sign-In failed: " + e.getMessage());
            }
        });
    }

    private void handleGoogleSignInResult(GetCredentialResponse result) {
        Credential credential = result.getCredential();
        String type = credential.getType();
        
        android.util.Log.d("TubeTask_Auth", "Credential Type: " + type);

        if (type.equals(GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)) {
            try {
                GoogleIdTokenCredential googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.getData());
                String idToken = googleIdTokenCredential.getIdToken();
                performGoogleAuth(idToken);
            } catch (Exception e) {
                showErrorDialog("Error parsing Google credential: " + e.getMessage());
            }
        } else {
            showErrorDialog("Unexpected credential type: " + type + ". Please ensure you selected a Google account.");
        }
    }

    private void performGoogleAuth(String idToken) {
        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        String location = SharedPrefManager.getInstance(this).getLocation();
        String language = SharedPrefManager.getInstance(this).getLanguage();

        btnGoogle.setEnabled(false);

        RetrofitClient.getInstance().getApi().googleAuth(idToken, deviceId, location, language).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                btnGoogle.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    if (!authResponse.isError()) {
                        if (authResponse.isMobileRequired()) {
                            // Save user temporarily to shared pref so CompleteProfileActivity can access ID
                            SharedPrefManager.getInstance(LoginActivity.this).saveUser(authResponse.getUser());
                            Intent intent = new Intent(LoginActivity.this, CompleteProfileActivity.class);
                            intent.putExtra("show_welcome", authResponse.isNewUser());
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            SharedPrefManager.getInstance(LoginActivity.this).saveUser(authResponse.getUser());
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            intent.putExtra("show_welcome", authResponse.isNewUser());
                            startActivity(intent);
                            finish();
                        }
                    } else {
                        showErrorDialog(authResponse.getMessage());
                    }
                } else {
                    showErrorDialog("Server Error. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                btnGoogle.setEnabled(true);
                showErrorDialog("Network Error: " + t.getMessage());
            }
        });
    }

    private void setupSignUpClickableSpan() {
        String fullText = "Don't have an account? Sign Up";
        SpannableString ss = new SpannableString(fullText);

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                ds.setFakeBoldText(true);
            }
        };

        int start = fullText.indexOf("Sign Up");
        int end = start + "Sign Up".length();

        if (start != -1) {
            ss.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.card_blue)), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            tvSignUp.setText(ss);
            tvSignUp.setMovementMethod(LinkMovementMethod.getInstance());
            tvSignUp.setHighlightColor(android.graphics.Color.TRANSPARENT);
        }
    }

    private void showErrorDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_error, null);
        builder.setView(view);

        TextView tvErrorMessage = view.findViewById(R.id.tvErrorMessage);
        Button btnOk = view.findViewById(R.id.btnErrorOk);

        tvErrorMessage.setText(message);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        btnOk.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}

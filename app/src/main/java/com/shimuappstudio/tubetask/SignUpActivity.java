package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import androidx.core.content.ContextCompat;
import android.graphics.Typeface;
import android.text.style.StyleSpan;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.hbb20.CountryCodePicker;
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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignUpActivity extends BaseActivity {

    private ImageView ivProfile;
    private EditText etName, etEmail, etMobile, etReferCode, etPassword, etConfirmPassword;
    private Button btnSignUp;
    private View btnGoogle;
    private TextView tvLogin, tvProgressPercent;
    private CredentialManager credentialManager;
    private CountryCodePicker ccp;
    private View layoutAddPhoto;
    private LinearLayout layoutProgress;
    private ProgressBar signUpProgressBar;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.signUpScroll), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, 0, bars.right, Math.max(bars.bottom, ime.bottom));
            return insets;
        });

        ivProfile = findViewById(R.id.ivProfile);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        etReferCode = findViewById(R.id.etReferCode);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnGoogle = findViewById(R.id.btnGoogle);
        tvLogin = findViewById(R.id.tvLogin);
        ccp = findViewById(R.id.ccp);
        layoutAddPhoto = findViewById(R.id.layoutAddPhoto);
        layoutProgress = findViewById(R.id.layoutProgress);
        signUpProgressBar = findViewById(R.id.signUpProgressBar);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);

        credentialManager = CredentialManager.create(this);
        btnGoogle.setOnClickListener(v -> signInWithGoogle());

        ivProfile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 101);
        });

        layoutAddPhoto.setOnClickListener(v -> ivProfile.performClick());
        btnSignUp.setOnClickListener(v -> validateAndSignUp());

        setupLoginClickableSpan();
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
            showErrorDialog("Unexpected credential type: " + type);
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
                            SharedPrefManager.getInstance(SignUpActivity.this).saveUser(authResponse.getUser());
                            Intent intent = new Intent(SignUpActivity.this, CompleteProfileActivity.class);
                            intent.putExtra("show_welcome", authResponse.isNewUser());
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            SharedPrefManager.getInstance(SignUpActivity.this).saveUser(authResponse.getUser());
                            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                            intent.putExtra("show_welcome", true); // Manual signup is always new user
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }
                    } else {
                        showErrorDialog(authResponse.getMessage());
                    }
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                btnGoogle.setEnabled(true);
                showErrorDialog("Network Error: " + t.getMessage());
            }
        });
    }

    private void setupLoginClickableSpan() {
        String fullText = "Already have an account? Login";
        SpannableString ss = new SpannableString(fullText);

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                finish();
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
                ds.setFakeBoldText(true);
            }
        };

        int start = fullText.indexOf("Login");
        int end = start + "Login".length();

        if (start != -1) {
            ss.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.card_blue)), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            tvLogin.setText(ss);
            tvLogin.setMovementMethod(LinkMovementMethod.getInstance());
            tvLogin.setHighlightColor(android.graphics.Color.TRANSPARENT); // Remove gray highlight on click
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            ivProfile.setImageURI(imageUri);
            ivProfile.setPadding(0, 0, 0, 0);
            ivProfile.setImageTintList(null);
            layoutAddPhoto.setVisibility(View.GONE);
        }
    }

    private void validateAndSignUp() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String refer = etReferCode.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (imageUri == null) {
            showErrorDialog("Please select a profile picture");
            return;
        }

        if (name.isEmpty() || email.isEmpty() || mobile.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showErrorDialog("All fields are mandatory except Refer Code");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showErrorDialog("Passwords do not match!");
            return;
        }

        if (password.length() < 6) {
            showErrorDialog("Password must be at least 6 characters long");
            return;
        }

        String fullMobile = ccp.getSelectedCountryCodeWithPlus() + mobile;
        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);

        btnSignUp.setEnabled(false);
        btnSignUp.setText("Processing...");
        layoutProgress.setVisibility(View.VISIBLE);
        updateProgress(10);

        String location = SharedPrefManager.getInstance(this).getLocation();
        String language = SharedPrefManager.getInstance(this).getLanguage();

        // Compress and encode image in background
        new Thread(() -> {
            String base64Image = "";
            try {
                updateProgress(20);
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                Bitmap original = BitmapFactory.decodeStream(inputStream);
                
                // Resize to max 500px width/height
                int width = original.getWidth();
                int height = original.getHeight();
                float ratio = (float) width / height;
                int newWidth = 500;
                int newHeight = (int) (500 / ratio);
                if (ratio < 1) {
                    newHeight = 500;
                    newWidth = (int) (500 * ratio);
                }
                
                updateProgress(40);
                Bitmap resized = Bitmap.createScaledBitmap(original, newWidth, newHeight, true);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                resized.compress(Bitmap.CompressFormat.JPEG, 70, baos); // Reduce quality to 70%
                byte[] bytes = baos.toByteArray();
                base64Image = Base64.encodeToString(bytes, Base64.DEFAULT);
                updateProgress(60);
            } catch (Exception e) {
                e.printStackTrace();
            }

            final String finalImage = base64Image;
            new Handler(Looper.getMainLooper()).post(() -> {
                updateProgress(80);
                RetrofitClient.getInstance().getApi().register(
                        name, email, fullMobile, refer, password, deviceId, "", finalImage, location, language
                ).enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                        updateProgress(100);
                        btnSignUp.setEnabled(true);
                        btnSignUp.setText("Get Started");

                        if (response.isSuccessful() && response.body() != null) {
                            AuthResponse authResponse = response.body();
                            if (!authResponse.isError() && authResponse.getUser() != null) {
                                SharedPrefManager.getInstance(SignUpActivity.this).saveUser(authResponse.getUser());
                                
                                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                                intent.putExtra("show_welcome", true);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            } else {
                                layoutProgress.setVisibility(View.GONE);
                                showErrorDialog(authResponse.getMessage());
                            }
                        } else {
                            layoutProgress.setVisibility(View.GONE);
                            showErrorDialog("Server error. Please try again later.");
                        }
                    }

                    @Override
                    public void onFailure(Call<AuthResponse> call, Throwable t) {
                        layoutProgress.setVisibility(View.GONE);
                        btnSignUp.setEnabled(true);
                        btnSignUp.setText("Get Started");
                        showErrorDialog("Network Error: " + t.getMessage());
                    }
                });
            });
        }).start();
    }

    private void updateProgress(int progress) {
        new Handler(Looper.getMainLooper()).post(() -> {
            signUpProgressBar.setProgress(progress);
            tvProgressPercent.setText("Uploading: " + progress + "%");
        });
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

    public byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];

        int len = 0;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }
}

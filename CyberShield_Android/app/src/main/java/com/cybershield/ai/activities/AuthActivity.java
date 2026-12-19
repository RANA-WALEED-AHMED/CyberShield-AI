package com.cybershield.ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.cybershield.ai.R;
import com.cybershield.ai.models.User;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.repositories.AuthRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Login and Registration screen supporting Firebase Auth + honest Local Demo fallback.
 */
public class AuthActivity extends AppCompatActivity {

    private AuthRepository authRepository;
    private boolean isRegisterMode = false;

    private TextInputLayout tilFullName;
    private TextInputEditText etFullName;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextView tvError;
    private ProgressBar progressAuth;
    private MaterialButton btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        authRepository = new AuthRepository(this);
        TextView tvModeBanner = findViewById(R.id.tvAuthModeBanner);
        TabLayout tabLayout = findViewById(R.id.tabAuthMode);
        tilFullName = findViewById(R.id.tilFullName);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvAuthError);
        progressAuth = findViewById(R.id.progressAuth);
        btnSubmit = findViewById(R.id.btnAuthSubmit);
        MaterialButton btnDemoGuest = findViewById(R.id.btnDemoGuest);

        tvModeBanner.setText(authRepository.isFirebaseConfigured()
                ? "Firebase Authentication Connected"
                : "Local Demo Mode (Add google-services.json for Firebase)");

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isRegisterMode = tab.getPosition() == 1;
                tilFullName.setVisibility(isRegisterMode ? View.VISIBLE : View.GONE);
                btnSubmit.setText(isRegisterMode ? "Create Account" : "Sign In");
                tvError.setVisibility(View.GONE);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        btnSubmit.setOnClickListener(v -> submitAuth());
        btnDemoGuest.setOnClickListener(v -> authRepository.signInAsDemoGuest(new ApiCallback<User>() {
            @Override
            public void onSuccess(User result) {
                openDashboard();
            }

            @Override
            public void onError(String errorMessage) {
                showError(errorMessage);
            }
        }));
    }

    private void submitAuth() {
        tvError.setVisibility(View.GONE);
        String name = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String pass = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (isRegisterMode && name.length() < 2) {
            etFullName.setError("Please enter your full name");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            return;
        }
        if (pass.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        progressAuth.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        ApiCallback<User> cb = new ApiCallback<User>() {
            @Override
            public void onSuccess(User result) {
                progressAuth.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                openDashboard();
            }

            @Override
            public void onError(String errorMessage) {
                progressAuth.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                showError(errorMessage);
            }
        };

        if (isRegisterMode) {
            authRepository.register(name, email, pass, cb);
        } else {
            authRepository.login(email, pass, cb);
        }
    }

    private void showError(String msg) {
        tvError.setText(msg);
        tvError.setVisibility(View.VISIBLE);
    }

    private void openDashboard() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}

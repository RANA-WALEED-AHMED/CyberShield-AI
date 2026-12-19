package com.cybershield.ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cybershield.ai.R;
import com.cybershield.ai.models.User;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.network.ApiClient;
import com.cybershield.ai.repositories.AuthRepository;
import com.cybershield.ai.utils.PrefsManager;
import com.cybershield.ai.utils.ThemeHelper;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;

/**
 * User profile, Dark/Light theme toggle, English/Urdu selector, Backend URL config, and Sign Out.
 */
public class ProfileSettingsActivity extends AppCompatActivity {

    private PrefsManager prefsManager;
    private AuthRepository authRepository;
    private ApiClient apiClient;

    private TextInputEditText etBackendUrl;
    private TextView tvHealthStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_settings);

        prefsManager = new PrefsManager(this);
        authRepository = new AuthRepository(this);
        apiClient = new ApiClient(this);

        TextView tvName = findViewById(R.id.tvProfileName);
        TextView tvEmail = findViewById(R.id.tvProfileEmail);
        TextView tvMode = findViewById(R.id.tvProfileModeStatus);
        SwitchMaterial switchDark = findViewById(R.id.switchDarkMode);
        RadioGroup rgLang = findViewById(R.id.rgLanguage);
        etBackendUrl = findViewById(R.id.etBackendUrl);
        tvHealthStatus = findViewById(R.id.tvBackendHealthStatus);

        findViewById(R.id.btnBackSettings).setOnClickListener(v -> finish());

        User u = prefsManager.getCurrentUser();
        if (u != null) {
            tvName.setText(u.getFullName());
            tvEmail.setText(u.getEmail());
            tvMode.setText(u.isDemoAccount()
                    ? "Local Demo Storage (Add google-services.json for Cloud Sync)"
                    : "Firebase Cloud Sync Active");
        }

        switchDark.setChecked(prefsManager.isDarkMode());
        switchDark.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setDarkMode(isChecked);
            ThemeHelper.applyTheme(isChecked);
        });

        rgLang.check("ur".equals(prefsManager.getAiLanguage()) ? R.id.rbLangUr : R.id.rbLangEn);
        rgLang.setOnCheckedChangeListener((group, checkedId) -> {
            prefsManager.setAiLanguage(checkedId == R.id.rbLangUr ? "ur" : "en");
            Toast.makeText(this, "AI language preference updated", Toast.LENGTH_SHORT).show();
        });

        etBackendUrl.setText(prefsManager.getBackendUrl());
        findViewById(R.id.btnSaveBackend).setOnClickListener(v -> {
            String url = etBackendUrl.getText() != null ? etBackendUrl.getText().toString().trim() : "";
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                etBackendUrl.setError("URL must start with http:// or https://");
                return;
            }
            prefsManager.setBackendUrl(url);
            Toast.makeText(this, "Backend URL saved", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnTestBackend).setOnClickListener(v -> testBackendConnection());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            authRepository.logout();
            Intent i = new Intent(this, AuthActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }

    private void testBackendConnection() {
        tvHealthStatus.setText("Checking " + prefsManager.getBackendUrl() + "/health ...");
        apiClient.checkHealth(new ApiCallback<JsonObject>() {
            @Override
            public void onSuccess(JsonObject obj) {
                boolean gemini = obj.has("gemini_configured") && obj.get("gemini_configured").getAsBoolean();
                boolean vt = obj.has("virustotal_configured") && obj.get("virustotal_configured").getAsBoolean();
                tvHealthStatus.setText("Connected! Gemini Configured: " + gemini + " | VirusTotal Configured: " + vt);
            }

            @Override
            public void onError(String errorMessage) {
                tvHealthStatus.setText("Not connected (" + errorMessage + "). App remains functional in Local/Demo mode.");
            }
        });
    }
}

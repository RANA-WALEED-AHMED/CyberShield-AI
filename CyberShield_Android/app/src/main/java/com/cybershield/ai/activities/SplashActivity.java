package com.cybershield.ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.cybershield.ai.R;
import com.cybershield.ai.utils.PrefsManager;
import com.cybershield.ai.utils.ThemeHelper;

/**
 * Animated splash screen that applies saved theme and routes to Onboarding, Auth, or MainActivity.
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        PrefsManager prefs = new PrefsManager(this);
        ThemeHelper.applyTheme(prefs.isDarkMode());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.imgSplashLogo);
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.shield_pulse_in);
        logo.startAnimation(pulse);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent next;
            if (!prefs.isOnboardingDone()) {
                next = new Intent(this, OnboardingActivity.class);
            } else if (!prefs.isLoggedIn()) {
                next = new Intent(this, AuthActivity.class);
            } else {
                next = new Intent(this, MainActivity.class);
            }
            startActivity(next);
            finish();
        }, 1600L);
    }
}

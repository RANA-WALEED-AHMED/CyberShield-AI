package com.cybershield.ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.cybershield.ai.R;
import com.cybershield.ai.adapters.OnboardingAdapter;
import com.cybershield.ai.utils.PrefsManager;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;

/**
 * 4-slide interactive onboarding introducing CyberShield AI capabilities and HCI transparency.
 */
public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private TextView tvDots;
    private MaterialButton btnNext;
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        prefsManager = new PrefsManager(this);
        viewPager = findViewById(R.id.viewPagerOnboarding);
        tvDots = findViewById(R.id.tvOnboardingDots);
        btnNext = findViewById(R.id.btnNextOnboarding);
        Button btnSkip = findViewById(R.id.btnSkipOnboarding);

        List<OnboardingAdapter.SlideItem> slides = Arrays.asList(
                new OnboardingAdapter.SlideItem(
                        R.drawable.ic_shield_check,
                        "Your Personal Cybersecurity Guardian",
                        "Detect phishing messages, inspect suspicious URLs, and protect your digital life with transparent defensive security."
                ),
                new OnboardingAdapter.SlideItem(
                        R.drawable.ic_ai_chat,
                        "Cyber AI & Voice Assistant",
                        "Converse naturally in English or Urdu, analyze screenshots with vision AI, or speak hands-free using Android Speech & TTS."
                ),
                new OnboardingAdapter.SlideItem(
                        R.drawable.ic_scanner,
                        "Smart Camera QR & OCR Scanner",
                        "Scan QR codes and capture text safely with CameraX + Google ML Kit. Unknown links are always analyzed before opening."
                ),
                new OnboardingAdapter.SlideItem(
                        R.drawable.ic_academy,
                        "Privacy, Network & Cyber Academy",
                        "Audit app permissions, review Wi-Fi security guidance, export PDF threat reports, and earn badges in 5 interactive modules."
                )
        );

        viewPager.setAdapter(new OnboardingAdapter(slides));
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(position, slides.size());
                btnNext.setText(position == slides.size() - 1 ? "Get Started" : "Next");
            }
        });

        btnNext.setOnClickListener(v -> {
            int cur = viewPager.getCurrentItem();
            if (cur < slides.size() - 1) {
                viewPager.setCurrentItem(cur + 1);
            } else {
                completeOnboarding();
            }
        });

        btnSkip.setOnClickListener(v -> completeOnboarding());
    }

    private void updateDots(int pos, int total) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < total; i++) {
            sb.append(i == pos ? "● " : "○ ");
        }
        tvDots.setText(sb.toString().trim());
    }

    private void completeOnboarding() {
        prefsManager.setOnboardingDone(true);
        startActivity(new Intent(this, AuthActivity.class));
        finish();
    }
}

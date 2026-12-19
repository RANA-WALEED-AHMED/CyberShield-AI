package com.cybershield.ai.fragments;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.cybershield.ai.R;
import com.cybershield.ai.activities.CameraScannerActivity;
import com.cybershield.ai.activities.MainActivity;
import com.cybershield.ai.activities.NetworkSecurityActivity;
import com.cybershield.ai.activities.PrivacyCenterActivity;
import com.cybershield.ai.activities.ProfileSettingsActivity;
import com.cybershield.ai.activities.VoiceAssistantActivity;
import com.cybershield.ai.models.ScanResult;
import com.cybershield.ai.models.SecurityAlert;
import com.cybershield.ai.models.User;
import com.cybershield.ai.repositories.ThreatRepository;
import com.cybershield.ai.utils.DateTimeUtils;
import com.cybershield.ai.utils.PrefsManager;
import com.cybershield.ai.utils.SecurityChartView;
import com.cybershield.ai.utils.ThreatGaugeView;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Main Security Dashboard presenting overview gauge, scan history chart, shortcuts, and alerts.
 */
public class DashboardFragment extends Fragment {

    private ThreatGaugeView threatGaugeView;
    private SecurityChartView securityChartView;
    private TextView tvWelcomeUser;
    private TextView tvSecurityStatusBadge;
    private TextView tvSecuritySummary;
    private TextView tvRecentActivities;

    private PrefsManager prefsManager;
    private ThreatRepository threatRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefsManager = new PrefsManager(requireContext());
        threatRepository = new ThreatRepository(requireContext());

        tvWelcomeUser = view.findViewById(R.id.tvWelcomeUser);
        threatGaugeView = view.findViewById(R.id.threatGaugeView);
        securityChartView = view.findViewById(R.id.securityChartView);
        tvSecurityStatusBadge = view.findViewById(R.id.tvSecurityStatusBadge);
        tvSecuritySummary = view.findViewById(R.id.tvSecuritySummary);
        tvRecentActivities = view.findViewById(R.id.tvRecentActivities);

        ImageButton btnProfileTop = view.findViewById(R.id.btnProfileTop);
        MaterialButton btnQuickScan = view.findViewById(R.id.btnQuickSecurityScan);
        MaterialButton btnAi = view.findViewById(R.id.btnShortcutAi);
        MaterialButton btnCam = view.findViewById(R.id.btnShortcutCamera);
        MaterialButton btnUrl = view.findViewById(R.id.btnShortcutUrl);
        MaterialButton btnVoice = view.findViewById(R.id.btnShortcutVoice);
        MaterialButton btnPrivacy = view.findViewById(R.id.btnShortcutPrivacy);
        MaterialButton btnNetwork = view.findViewById(R.id.btnShortcutNetwork);

        btnProfileTop.setOnClickListener(v -> startActivity(new Intent(requireContext(), ProfileSettingsActivity.class)));
        btnCam.setOnClickListener(v -> startActivity(new Intent(requireContext(), CameraScannerActivity.class)));
        btnVoice.setOnClickListener(v -> startActivity(new Intent(requireContext(), VoiceAssistantActivity.class)));
        btnPrivacy.setOnClickListener(v -> startActivity(new Intent(requireContext(), PrivacyCenterActivity.class)));
        btnNetwork.setOnClickListener(v -> startActivity(new Intent(requireContext(), NetworkSecurityActivity.class)));

        btnAi.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_ai);
            }
        });
        btnUrl.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_scanner);
            }
        });

        btnQuickScan.setOnClickListener(v -> runQuickHygieneCheck());
        refreshDashboard();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        User user = prefsManager.getCurrentUser();
        String name = user != null && user.getFullName() != null ? user.getFullName() : "Guardian";
        tvWelcomeUser.setText("Welcome, " + name);

        List<ScanResult> history = threatRepository.getScanHistory();
        int urlCount = 0, phishCount = 0, qrCount = 0, fileCount = 0, riskyCount = 0;
        for (ScanResult r : history) {
            if ("URL_SCAN".equals(r.getScanType())) urlCount++;
            else if ("PHISHING_TEXT".equals(r.getScanType()) || "OCR_SCAN".equals(r.getScanType())) phishCount++;
            else if ("QR_SCAN".equals(r.getScanType())) qrCount++;
            else if ("FILE_HASH".equals(r.getScanType())) fileCount++;

            if (ScanResult.STATUS_HIGH_RISK.equals(r.getStatus())
                    || ScanResult.STATUS_SUSPICIOUS.equals(r.getStatus())) {
                riskyCount++;
            }
        }
        securityChartView.setData(urlCount, phishCount, qrCount, fileCount);

        if (history.isEmpty()) {
            threatGaugeView.setStatus(80, "Demo Ready", Color.parseColor("#00E5FF"));
            tvSecurityStatusBadge.setText("DEMO / HYGIENE READY");
            tvSecuritySummary.setText("No scans run yet. Tap Quick Hygiene Check or scan a URL/QR code.");
        } else if (riskyCount > 0) {
            int ratio = Math.max(35, 100 - riskyCount * 15);
            threatGaugeView.setStatus(ratio, "Alerts Found", Color.parseColor("#F59E0B"));
            tvSecurityStatusBadge.setText(riskyCount + " SUSPICIOUS ITEMS FLAGGED");
            tvSecuritySummary.setText(history.size() + " scans logged. Review flagged URLs or phishing alerts in Security Reports.");
        } else {
            threatGaugeView.setStatus(94, "Clean Scans", Color.parseColor("#10B981"));
            tvSecurityStatusBadge.setText("NO RECENT THREATS FLAGGED");
            tvSecuritySummary.setText(history.size() + " scans logged with no risky indicators. Keep practicing safe browsing.");
        }

        StringBuilder sb = new StringBuilder();
        List<SecurityAlert> alerts = threatRepository.getRecentAlerts();
        for (int i = 0; i < Math.min(4, alerts.size()); i++) {
            SecurityAlert a = alerts.get(i);
            sb.append("• ").append(a.getTitle())
                    .append(a.isDemo() ? " [DEMO]" : "")
                    .append("\n  ").append(a.getDescription())
                    .append(" (").append(DateTimeUtils.formatTime(a.getTimestamp())).append(")\n");
        }
        if (!history.isEmpty()) {
            ScanResult latest = history.get(0);
            sb.append("\nLatest Scan: ").append(latest.getScanType()).append(" → ")
                    .append(latest.getDisplayStatus()).append(" [").append(latest.getApiSource()).append("]");
        }
        tvRecentActivities.setText(sb.toString().trim());
    }

    private void runQuickHygieneCheck() {
        String urlMode = prefsManager.getBackendUrl();
        Toast.makeText(requireContext(),
                "Quick Check: Local DB active • Backend target " + urlMode + " • Audit Privacy & Network modules for full review.",
                Toast.LENGTH_LONG).show();
        refreshDashboard();
    }
}

package com.cybershield.ai.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.adapters.ScanReportAdapter;
import com.cybershield.ai.models.ScanResult;
import com.cybershield.ai.repositories.ThreatRepository;
import com.cybershield.ai.utils.DateTimeUtils;
import com.cybershield.ai.utils.PdfReportExporter;

import java.io.File;
import java.util.List;

/**
 * Security Reports screen listing scan history with PDF export and Android Intent sharing.
 */
public class SecurityReportsActivity extends AppCompatActivity implements ScanReportAdapter.ReportActionListener {

    private ThreatRepository threatRepository;
    private ScanReportAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_reports);

        threatRepository = new ThreatRepository(this);
        tvEmpty = findViewById(R.id.tvReportsEmpty);
        RecyclerView rv = findViewById(R.id.rvSecurityReports);

        findViewById(R.id.btnBackReports).setOnClickListener(v -> finish());

        adapter = new ScanReportAdapter(this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        loadReports();
    }

    private void loadReports() {
        List<ScanResult> list = threatRepository.getScanHistory();
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.setReports(list);
    }

    @Override
    public void onExportPdf(ScanResult result) {
        try {
            File pdf = PdfReportExporter.exportScanReportPdf(this, result);
            Uri uri = PdfReportExporter.getShareableUri(this, pdf);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("application/pdf");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.putExtra(Intent.EXTRA_SUBJECT, "CyberShield AI Security Report - " + result.getScanType());
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Export / Share PDF Report"));
        } catch (Exception e) {
            Toast.makeText(this, "PDF export error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onShareReport(ScanResult result) {
        String text = "CyberShield AI Security Report\n"
                + "Type: " + result.getScanType() + "\n"
                + "Target: " + result.getTarget() + "\n"
                + "Status: " + result.getDisplayStatus() + " (Score: " + result.getRiskScore() + "/100)\n"
                + "Source: " + result.getApiSource() + (result.isDemo() ? " [DEMO]" : "") + "\n"
                + "Date: " + DateTimeUtils.formatDateTime(result.getTimestamp()) + "\n"
                + "Summary: " + result.getExplanation() + "\n"
                + "Disclaimer: Zero detections never guarantee absolute safety.";

        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_SUBJECT, "CyberShield AI Report");
        share.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(share, "Share Security Report"));
    }
}

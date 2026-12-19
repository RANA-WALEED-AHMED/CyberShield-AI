package com.cybershield.ai.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.activities.LessonDetailActivity;
import com.cybershield.ai.adapters.AcademyAdapter;
import com.cybershield.ai.models.LearningProgress;
import com.cybershield.ai.models.LessonModule;
import com.cybershield.ai.models.User;
import com.cybershield.ai.repositories.AcademyRepository;
import com.cybershield.ai.utils.PdfReportExporter;
import com.cybershield.ai.utils.PrefsManager;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Cyber Academy fragment featuring 5 interactive categories, badges, and PDF certificate export.
 */
public class AcademyFragment extends Fragment {

    private AcademyRepository academyRepository;
    private PrefsManager prefsManager;
    private AcademyAdapter adapter;
    private TextView tvProgressSummary;
    private ProgressBar progressBar;
    private List<LessonModule> modules;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_academy, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        academyRepository = new AcademyRepository(requireContext());
        prefsManager = new PrefsManager(requireContext());

        tvProgressSummary = view.findViewById(R.id.tvAcademyProgressSummary);
        progressBar = view.findViewById(R.id.progressAcademy);
        RecyclerView rv = view.findViewById(R.id.rvAcademyModules);
        MaterialButton btnCert = view.findViewById(R.id.btnExportCertificate);

        modules = academyRepository.getAllModules();
        adapter = new AcademyAdapter(modules, academyRepository.getProgressMap(), module -> {
            Intent intent = new Intent(requireContext(), LessonDetailActivity.class);
            intent.putExtra(LessonDetailActivity.EXTRA_MODULE_ID, module.getId());
            startActivity(intent);
        });

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        btnCert.setOnClickListener(v -> exportCertificate());
        refreshProgress();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshProgress();
    }

    private void refreshProgress() {
        Map<String, LearningProgress> map = academyRepository.getProgressMap();
        adapter.updateProgress(map);

        int completed = 0;
        for (LessonModule m : modules) {
            LearningProgress p = map.get(m.getId());
            if (p != null && p.isCompleted()) completed++;
        }
        progressBar.setMax(modules.size());
        progressBar.setProgress(completed);
        tvProgressSummary.setText(completed + " / " + modules.size()
                + " Modules Completed • " + completed + " Badges Earned");
    }

    private void exportCertificate() {
        Map<String, LearningProgress> map = academyRepository.getProgressMap();
        int completed = 0;
        for (LessonModule m : modules) {
            LearningProgress p = map.get(m.getId());
            if (p != null && p.isCompleted()) completed++;
        }
        User user = prefsManager.getCurrentUser();
        String learner = user != null && user.getFullName() != null ? user.getFullName() : "CyberShield Learner";

        try {
            File pdf = PdfReportExporter.exportAcademyCertificatePdf(
                    requireContext(), learner, completed, modules.size());
            Uri uri = PdfReportExporter.getShareableUri(requireContext(), pdf);

            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("application/pdf");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.putExtra(Intent.EXTRA_SUBJECT, "CyberShield Academy Progress Certificate");
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Share or Save Certificate PDF"));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "PDF export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}

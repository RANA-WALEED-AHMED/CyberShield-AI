package com.cybershield.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.models.ScanResult;
import com.cybershield.ai.utils.DateTimeUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays Security Reports with PDF Export and Android Share controls.
 */
public class ScanReportAdapter extends RecyclerView.Adapter<ScanReportAdapter.ReportHolder> {

    public interface ReportActionListener {
        void onExportPdf(ScanResult result);
        void onShareReport(ScanResult result);
    }

    private final List<ScanResult> reports = new ArrayList<>();
    private final ReportActionListener listener;

    public ScanReportAdapter(ReportActionListener listener) {
        this.listener = listener;
    }

    public void setReports(List<ScanResult> items) {
        reports.clear();
        if (items != null) reports.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_scan_report, parent, false);
        return new ReportHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportHolder holder, int position) {
        ScanResult r = reports.get(position);
        holder.type.setText(r.getScanType() + " • " + r.getApiSource() + (r.isDemo() ? " (DEMO)" : ""));
        holder.target.setText(r.getTarget());
        holder.meta.setText(DateTimeUtils.formatDateTime(r.getTimestamp()) + " • Risk Score: " + r.getRiskScore() + "/100");
        holder.explanation.setText(r.getExplanation());

        holder.status.setText(r.getDisplayStatus());
        int colorRes = R.color.cs_unknown_slate;
        if (ScanResult.STATUS_HIGH_RISK.equals(r.getStatus())) colorRes = R.color.cs_danger_red;
        else if (ScanResult.STATUS_SUSPICIOUS.equals(r.getStatus())) colorRes = R.color.cs_warning_amber;
        else if (ScanResult.STATUS_SAFE_LOOKING.equals(r.getStatus())) colorRes = R.color.cs_safe_green;
        holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), colorRes));

        holder.btnPdf.setOnClickListener(v -> listener.onExportPdf(r));
        holder.btnShare.setOnClickListener(v -> listener.onShareReport(r));
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }

    static class ReportHolder extends RecyclerView.ViewHolder {
        final TextView type;
        final TextView status;
        final TextView target;
        final TextView meta;
        final TextView explanation;
        final MaterialButton btnPdf;
        final MaterialButton btnShare;

        ReportHolder(@NonNull View itemView) {
            super(itemView);
            type = itemView.findViewById(R.id.tvReportType);
            status = itemView.findViewById(R.id.tvReportStatus);
            target = itemView.findViewById(R.id.tvReportTarget);
            meta = itemView.findViewById(R.id.tvReportMeta);
            explanation = itemView.findViewById(R.id.tvReportExplanation);
            btnPdf = itemView.findViewById(R.id.btnExportPdf);
            btnShare = itemView.findViewById(R.id.btnShareReport);
        }
    }
}

package com.cybershield.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.models.AppPermissionInfo;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays installed apps and their Camera/Mic/Location permissions inside Privacy Center.
 */
public class AppPermissionAdapter extends RecyclerView.Adapter<AppPermissionAdapter.PermHolder> {

    public interface OnAppSettingsListener {
        void onOpenAppSettings(String packageName);
        void onInspectAppDetails(AppPermissionInfo info);
    }

    private final List<AppPermissionInfo> items = new ArrayList<>();
    private final OnAppSettingsListener listener;

    public AppPermissionAdapter(OnAppSettingsListener listener) {
        this.listener = listener;
    }

    public void setItems(List<AppPermissionInfo> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PermHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app_permission, parent, false);
        return new PermHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PermHolder holder, int position) {
        AppPermissionInfo info = items.get(position);
        holder.name.setText(info.getAppName());
        holder.pkg.setText(info.getPackageName());
        holder.perms.setText("Requested: " + String.join(" • ", info.getSensitivePermissions()));
        holder.note.setText(info.getAdvisoryNote());

        if (info.isPotentiallyUnnecessary()) {
            holder.flag.setText("Review Suggested");
            holder.flag.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cs_warning_amber));
        } else {
            holder.flag.setText("Standard");
            holder.flag.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cs_safe_green));
        }

        holder.btnSettings.setOnClickListener(v -> listener.onOpenAppSettings(info.getPackageName()));
        holder.itemView.setOnClickListener(v -> listener.onInspectAppDetails(info));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class PermHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView pkg;
        final TextView perms;
        final TextView note;
        final TextView flag;
        final MaterialButton btnSettings;

        PermHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvAppName);
            pkg = itemView.findViewById(R.id.tvAppPackage);
            perms = itemView.findViewById(R.id.tvAppPermsList);
            note = itemView.findViewById(R.id.tvAppAdvisoryNote);
            flag = itemView.findViewById(R.id.tvAppAdvisoryFlag);
            btnSettings = itemView.findViewById(R.id.btnOpenAppSettings);
        }
    }
}

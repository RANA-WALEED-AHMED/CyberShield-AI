package com.cybershield.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.models.NetworkDeviceNote;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays user-documented trusted network devices inside Network Security Center.
 */
public class NetworkDeviceAdapter extends RecyclerView.Adapter<NetworkDeviceAdapter.DeviceHolder> {

    public interface OnDeleteListener {
        void onDeleteDevice(NetworkDeviceNote note);
    }

    private final List<NetworkDeviceNote> devices = new ArrayList<>();
    private final OnDeleteListener listener;

    public NetworkDeviceAdapter(OnDeleteListener listener) {
        this.listener = listener;
    }

    public void setDevices(List<NetworkDeviceNote> list) {
        devices.clear();
        if (list != null) devices.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DeviceHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_network_device, parent, false);
        return new DeviceHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceHolder holder, int position) {
        NetworkDeviceNote note = devices.get(position);
        holder.name.setText(note.getDeviceName());
        holder.detail.setText(note.getDeviceType() + " • " + note.getTrustNote());
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteDevice(note));
    }

    @Override
    public int getItemCount() {
        return devices.size();
    }

    static class DeviceHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView detail;
        final Button btnDelete;

        DeviceHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvDeviceName);
            detail = itemView.findViewById(R.id.tvDeviceNote);
            btnDelete = itemView.findViewById(R.id.btnDeleteDevice);
        }
    }
}

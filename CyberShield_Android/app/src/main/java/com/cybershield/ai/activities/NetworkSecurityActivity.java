package com.cybershield.ai.activities;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.adapters.NetworkDeviceAdapter;
import com.cybershield.ai.database.CyberShieldDbHelper;
import com.cybershield.ai.models.NetworkDeviceNote;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Defensive Network Security Center displaying authorized Wi-Fi/Connectivity details
 * and a user-maintained Known Devices inventory (no unauthorized LAN/port scanning).
 */
public class NetworkSecurityActivity extends AppCompatActivity {

    private TextView tvNetworkDetails;
    private TextInputEditText etDeviceName;
    private TextInputEditText etDeviceNote;
    private CyberShieldDbHelper dbHelper;
    private NetworkDeviceAdapter adapter;

    private final ActivityResultLauncher<String> locPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> refreshNetworkInfo());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network_security);

        dbHelper = CyberShieldDbHelper.getInstance(this);
        tvNetworkDetails = findViewById(R.id.tvNetworkDetails);
        etDeviceName = findViewById(R.id.etDeviceName);
        etDeviceNote = findViewById(R.id.etDeviceNote);
        RecyclerView rvDevices = findViewById(R.id.rvNetworkDevices);

        findViewById(R.id.btnBackNetwork).setOnClickListener(v -> finish());
        findViewById(R.id.btnRefreshNetwork).setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                locPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            } else {
                refreshNetworkInfo();
            }
        });

        adapter = new NetworkDeviceAdapter(note -> {
            dbHelper.deleteNetworkDevice(note.getId());
            refreshDevices();
        });
        rvDevices.setLayoutManager(new LinearLayoutManager(this));
        rvDevices.setAdapter(adapter);

        findViewById(R.id.btnAddTrustedDevice).setOnClickListener(v -> addDevice());

        refreshNetworkInfo();
        refreshDevices();
    }

    private void refreshNetworkInfo() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        StringBuilder sb = new StringBuilder();

        if (cm == null) {
            tvNetworkDetails.setText("ConnectivityManager unavailable.");
            return;
        }

        Network active = cm.getActiveNetwork();
        NetworkCapabilities caps = active != null ? cm.getNetworkCapabilities(active) : null;

        if (caps == null) {
            sb.append("Connection Status: Offline / No Active Network\n");
        } else {
            String type = "Other";
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) type = "Wi-Fi";
            else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) type = "Mobile Cellular";
            else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) type = "Ethernet";

            boolean hasVpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
            boolean validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);

            sb.append("Connection Type: ").append(type).append("\n");
            sb.append("VPN Tunnel Active: ").append(hasVpn ? "Yes" : "No").append("\n");
            sb.append("Internet Validated: ").append(validated ? "Yes" : "Limited/Captive").append("\n");

            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                if (wm != null) {
                    WifiInfo info = wm.getConnectionInfo();
                    boolean locGranted = ContextCompat.checkSelfPermission(
                            this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
                    String ssid = locGranted && info.getSSID() != null ? info.getSSID() : "<Hidden (Grant Location for SSID)>";
                    sb.append("Wi-Fi SSID: ").append(ssid).append("\n");
                    sb.append("Link Speed: ").append(info.getLinkSpeed()).append(" Mbps\n");
                    sb.append("Frequency: ").append(info.getFrequency()).append(" MHz\n");
                    sb.append("Signal RSSI: ").append(info.getRssi()).append(" dBm");
                }
            }
        }
        tvNetworkDetails.setText(sb.toString().trim());
    }

    private void addDevice() {
        String name = etDeviceName.getText() != null ? etDeviceName.getText().toString().trim() : "";
        String note = etDeviceNote.getText() != null ? etDeviceNote.getText().toString().trim() : "";
        if (name.isEmpty()) {
            etDeviceName.setError("Enter a device name");
            return;
        }
        if (note.isEmpty()) note = "Trusted home device";

        dbHelper.insertNetworkDevice(new NetworkDeviceNote(
                0, name, "Documented Device", note, System.currentTimeMillis()
        ));
        etDeviceName.setText("");
        etDeviceNote.setText("");
        refreshDevices();
        Toast.makeText(this, "Device added to personal inventory", Toast.LENGTH_SHORT).show();
    }

    private void refreshDevices() {
        adapter.setDevices(dbHelper.getAllNetworkDevices());
    }
}

package com.cybershield.ai.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.cybershield.ai.R;
import com.cybershield.ai.activities.NetworkSecurityActivity;
import com.cybershield.ai.activities.PrivacyCenterActivity;
import com.cybershield.ai.activities.ProfileSettingsActivity;
import com.cybershield.ai.activities.SecurityReportsActivity;
import com.cybershield.ai.activities.VoiceAssistantActivity;

/**
 * Defense & Tools Hub linking Privacy Center, Network Security Center, Reports, Voice AI, and Settings.
 */
public class DefenseHubFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_defense_hub, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.btnOpenPrivacyCenter).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), PrivacyCenterActivity.class)));
        view.findViewById(R.id.btnOpenNetworkSecurity).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), NetworkSecurityActivity.class)));
        view.findViewById(R.id.btnOpenReports).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), SecurityReportsActivity.class)));
        view.findViewById(R.id.btnOpenVoiceAssistant).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), VoiceAssistantActivity.class)));
        view.findViewById(R.id.btnOpenSettings).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), ProfileSettingsActivity.class)));
    }
}

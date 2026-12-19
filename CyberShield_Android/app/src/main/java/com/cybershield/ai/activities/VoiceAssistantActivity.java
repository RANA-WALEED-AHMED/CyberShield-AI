package com.cybershield.ai.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.cybershield.ai.R;
import com.cybershield.ai.models.ChatMessage;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.repositories.ChatRepository;
import com.cybershield.ai.utils.PrefsManager;
import com.cybershield.ai.utils.VoiceWaveformView;
import com.cybershield.ai.voice.VoiceAssistantManager;
import com.google.android.material.button.MaterialButton;

/**
 * Dedicated Hands-Free Cyber Voice Assistant using Android SpeechRecognizer, TextToSpeech,
 * animated VoiceWaveformView, and Cyber AI Assistant integration.
 */
public class VoiceAssistantActivity extends AppCompatActivity implements VoiceAssistantManager.VoiceListener {

    private VoiceWaveformView waveformView;
    private TextView tvVoiceState;
    private TextView tvRecognized;
    private TextView tvAiReply;
    private MaterialButton btnListen;
    private Button btnLangToggle;

    private VoiceAssistantManager voiceManager;
    private ChatRepository chatRepository;
    private PrefsManager prefsManager;
    private boolean isListening = false;

    private final ActivityResultLauncher<String> micPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    startListeningFlow();
                } else {
                    tvVoiceState.setText("Microphone permission denied. Enable Microphone access in Android Settings.");
                    Toast.makeText(this, "Microphone permission is required for voice interaction.", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voice_assistant);

        waveformView = findViewById(R.id.voiceWaveformView);
        tvVoiceState = findViewById(R.id.tvVoiceState);
        tvRecognized = findViewById(R.id.tvRecognizedSpeech);
        tvAiReply = findViewById(R.id.tvVoiceAiReply);
        btnListen = findViewById(R.id.btnVoiceListen);
        btnLangToggle = findViewById(R.id.btnVoiceLangToggle);
        MaterialButton btnStopSpeaking = findViewById(R.id.btnStopSpeaking);

        prefsManager = new PrefsManager(this);
        chatRepository = new ChatRepository(this);
        voiceManager = new VoiceAssistantManager(this, this);
        voiceManager.setLanguage(prefsManager.getAiLanguage());
        updateLangUi();

        findViewById(R.id.btnBackVoice).setOnClickListener(v -> finish());

        btnListen.setOnClickListener(v -> {
            if (isListening) {
                voiceManager.stopListening();
                isListening = false;
                waveformView.setActive(false);
                btnListen.setText("Start Listening");
                tvVoiceState.setText("Stopped listening.");
            } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                startListeningFlow();
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
            }
        });

        btnStopSpeaking.setOnClickListener(v -> voiceManager.stopSpeaking());

        btnLangToggle.setOnClickListener(v -> {
            String next = "ur".equals(prefsManager.getAiLanguage()) ? "en" : "ur";
            prefsManager.setAiLanguage(next);
            voiceManager.setLanguage(next);
            updateLangUi();
        });
    }

    private void updateLangUi() {
        btnLangToggle.setText("ur".equals(prefsManager.getAiLanguage()) ? "URDU" : "EN");
    }

    private void startListeningFlow() {
        voiceManager.stopSpeaking();
        voiceManager.startListening();
    }

    @Override
    public void onListeningStarted() {
        isListening = true;
        waveformView.setActive(true);
        btnListen.setText("Stop Listening");
        tvVoiceState.setText("Listening... Speak your cybersecurity question");
    }

    @Override
    public void onRmsChanged(float rmsdB) {
        waveformView.updateRms(rmsdB);
    }

    @Override
    public void onSpeechResult(String recognizedText) {
        isListening = false;
        waveformView.setActive(false);
        btnListen.setText("Start Listening");
        tvRecognized.setText(recognizedText);
        tvVoiceState.setText("Sending speech to CyberShield AI...");

        chatRepository.sendMessageToAi(recognizedText, new ApiCallback<ChatMessage>() {
            @Override
            public void onSuccess(ChatMessage result) {
                tvVoiceState.setText("Speaking response (" + result.getSourceLabel() + ")");
                tvAiReply.setText(result.getContent());
                voiceManager.speak(result.getContent());
            }

            @Override
            public void onError(String errorMessage) {
                tvVoiceState.setText("AI error: " + errorMessage);
            }
        });
    }

    @Override
    public void onSpeechError(String errorMessage) {
        isListening = false;
        waveformView.setActive(false);
        btnListen.setText("Start Listening");
        tvVoiceState.setText(errorMessage);
    }

    @Override
    public void onSpeakingStateChanged(boolean speaking) {
        runOnUiThread(() -> {
            if (!speaking && !isListening) {
                tvVoiceState.setText("Tap Start Listening to speak again");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (voiceManager != null) voiceManager.destroy();
    }
}

package com.cybershield.ai.voice;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Manages Android SpeechRecognizer (STT) and TextToSpeech (TTS) with clean error handling.
 */
public class VoiceAssistantManager {

    public interface VoiceListener {
        void onListeningStarted();
        void onRmsChanged(float rmsdB);
        void onSpeechResult(String recognizedText);
        void onSpeechError(String errorMessage);
        void onSpeakingStateChanged(boolean speaking);
    }

    private final Context context;
    private final VoiceListener listener;
    private SpeechRecognizer speechRecognizer;
    private TextToSpeech textToSpeech;
    private boolean ttsReady = false;
    private String currentLanguage = "en";

    public VoiceAssistantManager(Context context, VoiceListener listener) {
        this.context = context.getApplicationContext();
        this.listener = listener;
        initTts();
    }

    private void initTts() {
        textToSpeech = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true;
                applyTtsLocale();
                textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override
                    public void onStart(String utteranceId) {
                        listener.onSpeakingStateChanged(true);
                    }

                    @Override
                    public void onDone(String utteranceId) {
                        listener.onSpeakingStateChanged(false);
                    }

                    @Override
                    public void onError(String utteranceId) {
                        listener.onSpeakingStateChanged(false);
                    }
                });
            }
        });
    }

    public void setLanguage(String languageCode) {
        this.currentLanguage = languageCode != null ? languageCode : "en";
        if (ttsReady) applyTtsLocale();
    }

    private void applyTtsLocale() {
        Locale target = "ur".equals(currentLanguage) ? new Locale("ur", "PK") : Locale.US;
        int res = textToSpeech.setLanguage(target);
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            textToSpeech.setLanguage(Locale.US);
        }
    }

    public boolean isRecognitionAvailable() {
        return SpeechRecognizer.isRecognitionAvailable(context);
    }

    public void startListening() {
        if (!isRecognitionAvailable()) {
            listener.onSpeechError("Speech recognition service is unavailable on this device/emulator. Install Google app or test on a physical Android phone.");
            return;
        }
        stopListening();

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                listener.onListeningStarted();
            }

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {
                listener.onRmsChanged(rmsdB);
            }

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {}

            @Override
            public void onError(int error) {
                listener.onSpeechError(mapError(error));
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    listener.onSpeechResult(matches.get(0));
                } else {
                    listener.onSpeechError("No speech detected. Please try speaking clearly.");
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur".equals(currentLanguage) ? "ur-PK" : "en-US");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        speechRecognizer.startListening(intent);
    }

    public void stopListening() {
        if (speechRecognizer != null) {
            try {
                speechRecognizer.stopListening();
                speechRecognizer.destroy();
            } catch (Exception ignored) {
            }
            speechRecognizer = null;
        }
    }

    public void speak(String text) {
        if (!ttsReady || textToSpeech == null || text == null || text.trim().isEmpty()) {
            return;
        }
        String clean = text.replace("[", "").replace("]", "").replace("*", "");
        if (clean.length() > 1500) {
            clean = clean.substring(0, 1500);
        }
        textToSpeech.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "cs_tts_" + System.currentTimeMillis());
    }

    public void stopSpeaking() {
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
        listener.onSpeakingStateChanged(false);
    }

    public void destroy() {
        stopListening();
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
    }

    private String mapError(int errorCode) {
        switch (errorCode) {
            case SpeechRecognizer.ERROR_AUDIO:
                return "Audio recording error. Check microphone availability.";
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                return "Microphone permission is required for voice input.";
            case SpeechRecognizer.ERROR_NETWORK:
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                return "Network error during speech recognition. Check internet connectivity.";
            case SpeechRecognizer.ERROR_NO_MATCH:
                return "Could not match speech. Please speak again.";
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                return "No speech input heard before timeout.";
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                return "Speech recognizer busy; please retry in a moment.";
            default:
                return "Speech recognition error (code " + errorCode + ").";
        }
    }
}

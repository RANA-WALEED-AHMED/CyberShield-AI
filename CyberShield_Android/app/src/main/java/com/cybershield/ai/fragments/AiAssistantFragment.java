package com.cybershield.ai.fragments;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.activities.CameraScannerActivity;
import com.cybershield.ai.activities.VoiceAssistantActivity;
import com.cybershield.ai.adapters.ChatAdapter;
import com.cybershield.ai.models.ChatMessage;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.repositories.ChatRepository;
import com.cybershield.ai.utils.PrefsManager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

/**
 * Cyber AI Assistant fragment with conversation persistence, English/Urdu toggle,
 * screenshot vision upload, camera shortcut, and voice assistant shortcut.
 */
public class AiAssistantFragment extends Fragment {

    private RecyclerView rvChat;
    private ChatAdapter adapter;
    private EditText etInput;
    private LinearLayout typingIndicator;
    private TextView tvSubtitle;

    private ChatRepository chatRepository;
    private PrefsManager prefsManager;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::handleAttachedImage);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ai_assistant, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        chatRepository = new ChatRepository(requireContext());
        prefsManager = new PrefsManager(requireContext());

        rvChat = view.findViewById(R.id.rvChatMessages);
        etInput = view.findViewById(R.id.etChatInput);
        typingIndicator = view.findViewById(R.id.layoutTypingIndicator);
        tvSubtitle = view.findViewById(R.id.tvAiSubtitle);

        ImageButton btnSend = view.findViewById(R.id.btnChatSend);
        ImageButton btnMic = view.findViewById(R.id.btnChatMic);
        ImageButton btnAttach = view.findViewById(R.id.btnChatAttach);
        ImageButton btnCamera = view.findViewById(R.id.btnChatCamera);
        Button btnNew = view.findViewById(R.id.btnNewChat);
        Button btnClear = view.findViewById(R.id.btnClearChat);
        Button btnToggleLang = view.findViewById(R.id.btnToggleLang);

        adapter = new ChatAdapter();
        rvChat.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvChat.setAdapter(adapter);

        loadConversation();
        updateLanguageLabel();

        btnSend.setOnClickListener(v -> sendCurrentText());
        btnMic.setOnClickListener(v -> startActivity(new Intent(requireContext(), VoiceAssistantActivity.class)));
        btnCamera.setOnClickListener(v -> startActivity(new Intent(requireContext(), CameraScannerActivity.class)));
        btnAttach.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        btnNew.setOnClickListener(v -> {
            chatRepository.startNewConversation();
            loadConversation();
            Toast.makeText(requireContext(), "Started new conversation", Toast.LENGTH_SHORT).show();
        });

        btnClear.setOnClickListener(v -> {
            chatRepository.clearActiveConversation();
            loadConversation();
            Toast.makeText(requireContext(), "Conversation cleared", Toast.LENGTH_SHORT).show();
        });

        btnToggleLang.setOnClickListener(v -> {
            String next = "ur".equals(prefsManager.getAiLanguage()) ? "en" : "ur";
            prefsManager.setAiLanguage(next);
            updateLanguageLabel();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadConversation();
    }

    private void updateLanguageLabel() {
        String lang = prefsManager.getAiLanguage();
        tvSubtitle.setText("ur".equals(lang)
                ? "Defensive Guardian • Language: Urdu (اردو)"
                : "Defensive Guardian • Language: English");
    }

    private void loadConversation() {
        List<ChatMessage> msgs = chatRepository.getActiveMessages();
        if (msgs.isEmpty()) {
            ChatMessage welcome = new ChatMessage(
                    chatRepository.getActiveConversationId(),
                    ChatMessage.ROLE_AI,
                    "Hello! I am CyberShield AI, your defensive cybersecurity guardian. "
                            + "Ask me about phishing messages, suspicious URLs, malware, encryption, "
                            + "or attach a screenshot for analysis.",
                    "CYBERSHIELD_GUARDIAN",
                    System.currentTimeMillis()
            );
            chatRepository.addLocalMessage(welcome);
            msgs = chatRepository.getActiveMessages();
        }
        adapter.setMessages(msgs);
        scrollToBottom();
    }

    private void sendCurrentText() {
        String text = etInput.getText().toString().trim();
        if (text.isEmpty()) {
            etInput.setError("Enter a cybersecurity question or URL");
            return;
        }
        etInput.setText("");
        typingIndicator.setVisibility(View.VISIBLE);

        chatRepository.sendMessageToAi(text, new ApiCallback<ChatMessage>() {
            @Override
            public void onSuccess(ChatMessage result) {
                typingIndicator.setVisibility(View.GONE);
                adapter.setMessages(chatRepository.getActiveMessages());
                scrollToBottom();
            }

            @Override
            public void onError(String errorMessage) {
                typingIndicator.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Error: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
        adapter.setMessages(chatRepository.getActiveMessages());
        scrollToBottom();
    }

    private void handleAttachedImage(Uri uri) {
        if (uri == null) return;
        typingIndicator.setVisibility(View.VISIBLE);
        try (InputStream is = requireContext().getContentResolver().openInputStream(uri)) {
            Bitmap bmp = BitmapFactory.decodeStream(is);
            if (bmp == null) {
                typingIndicator.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Unable to decode selected image", Toast.LENGTH_SHORT).show();
                return;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 75, baos);
            String base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);

            chatRepository.analyzeImageWithAi(
                    base64,
                    "image/jpeg",
                    "Analyze this screenshot/image for phishing, scam signs, fake login prompts, or suspicious links.",
                    new ApiCallback<ChatMessage>() {
                        @Override
                        public void onSuccess(ChatMessage result) {
                            typingIndicator.setVisibility(View.GONE);
                            adapter.setMessages(chatRepository.getActiveMessages());
                            scrollToBottom();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            typingIndicator.setVisibility(View.GONE);
                            Toast.makeText(requireContext(), "Image analysis error: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    }
            );
            adapter.setMessages(chatRepository.getActiveMessages());
            scrollToBottom();
        } catch (Exception e) {
            typingIndicator.setVisibility(View.GONE);
            Toast.makeText(requireContext(), "Failed to read image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void scrollToBottom() {
        if (adapter.getItemCount() > 0) {
            rvChat.scrollToPosition(adapter.getItemCount() - 1);
        }
    }
}

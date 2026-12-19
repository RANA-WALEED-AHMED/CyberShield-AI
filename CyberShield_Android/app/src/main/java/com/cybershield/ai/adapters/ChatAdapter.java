package com.cybershield.ai.adapters;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.models.ChatMessage;
import com.cybershield.ai.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Multi-view-type RecyclerView adapter for Cyber AI Assistant user & AI bubbles.
 */
public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_USER = 1;
    private static final int TYPE_AI = 2;

    private final List<ChatMessage> messages = new ArrayList<>();

    public void setMessages(List<ChatMessage> items) {
        messages.clear();
        if (items != null) messages.addAll(items);
        notifyDataSetChanged();
    }

    public void addMessage(ChatMessage msg) {
        messages.add(msg);
        notifyItemInserted(messages.size() - 1);
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    @Override
    public int getItemViewType(int position) {
        return ChatMessage.ROLE_USER.equals(messages.get(position).getRole()) ? TYPE_USER : TYPE_AI;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_USER) {
            return new UserHolder(inf.inflate(R.layout.item_chat_user, parent, false));
        }
        return new AiHolder(inf.inflate(R.layout.item_chat_ai, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage m = messages.get(position);
        if (holder instanceof UserHolder) {
            UserHolder uh = (UserHolder) holder;
            uh.tvMessage.setText(m.getContent());
            uh.tvTime.setText(DateTimeUtils.formatTime(m.getTimestamp()));
        } else if (holder instanceof AiHolder) {
            AiHolder ah = (AiHolder) holder;
            ah.tvSource.setText(m.getSourceLabel() != null ? m.getSourceLabel() : "CYBERSHIELD AI");
            ah.tvMessage.setText(m.getContent());
            ah.tvTime.setText(DateTimeUtils.formatTime(m.getTimestamp()));
            ah.btnCopy.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("CyberShield AI Reply", m.getContent()));
                    Toast.makeText(v.getContext(), "Copied AI response", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class UserHolder extends RecyclerView.ViewHolder {
        final TextView tvMessage;
        final TextView tvTime;

        UserHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvUserMessage);
            tvTime = itemView.findViewById(R.id.tvUserTime);
        }
    }

    static class AiHolder extends RecyclerView.ViewHolder {
        final TextView tvSource;
        final TextView tvMessage;
        final TextView tvTime;
        final TextView btnCopy;

        AiHolder(@NonNull View itemView) {
            super(itemView);
            tvSource = itemView.findViewById(R.id.tvAiSourceBadge);
            tvMessage = itemView.findViewById(R.id.tvAiMessage);
            tvTime = itemView.findViewById(R.id.tvAiTime);
            btnCopy = itemView.findViewById(R.id.btnCopyAiMsg);
        }
    }
}

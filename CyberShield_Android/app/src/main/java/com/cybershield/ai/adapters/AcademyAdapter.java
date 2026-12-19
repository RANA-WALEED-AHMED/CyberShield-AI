package com.cybershield.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.models.LearningProgress;
import com.cybershield.ai.models.LessonModule;

import java.util.List;
import java.util.Map;

/**
 * Displays Cyber Academy modules with completion badges and quiz scores.
 */
public class AcademyAdapter extends RecyclerView.Adapter<AcademyAdapter.ModuleHolder> {

    public interface OnModuleClickListener {
        void onModuleClicked(LessonModule module);
    }

    private final List<LessonModule> modules;
    private Map<String, LearningProgress> progressMap;
    private final OnModuleClickListener listener;

    public AcademyAdapter(List<LessonModule> modules, Map<String, LearningProgress> progressMap,
                          OnModuleClickListener listener) {
        this.modules = modules;
        this.progressMap = progressMap;
        this.listener = listener;
    }

    public void updateProgress(Map<String, LearningProgress> map) {
        this.progressMap = map;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ModuleHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_academy_module, parent, false);
        return new ModuleHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ModuleHolder holder, int position) {
        LessonModule m = modules.get(position);
        holder.title.setText(m.getTitle());
        holder.subtitle.setText(m.getSubtitle());

        LearningProgress p = progressMap != null ? progressMap.get(m.getId()) : null;
        if (p != null && p.isCompleted()) {
            holder.badge.setText(m.getBadgeName());
            holder.badge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cs_safe_green));
            holder.score.setText("Completed • Best Score: " + p.getBestScore() + "/" + p.getTotalQuestions());
        } else {
            holder.badge.setText("Start Quiz");
            holder.badge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cs_cyan_accent));
            holder.score.setText(m.getQuestions().size() + " MCQ Questions • Tap to open lesson");
        }

        holder.itemView.setOnClickListener(v -> listener.onModuleClicked(m));
    }

    @Override
    public int getItemCount() {
        return modules.size();
    }

    static class ModuleHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView subtitle;
        final TextView badge;
        final TextView score;

        ModuleHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvModuleTitle);
            subtitle = itemView.findViewById(R.id.tvModuleSubtitle);
            badge = itemView.findViewById(R.id.tvModuleBadge);
            score = itemView.findViewById(R.id.tvModuleScore);
        }
    }
}

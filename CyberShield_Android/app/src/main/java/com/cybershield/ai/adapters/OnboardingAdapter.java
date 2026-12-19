package com.cybershield.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;

import java.util.List;

/**
 * ViewPager2 adapter for the CyberShield AI onboarding walkthrough.
 */
public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.SlideHolder> {

    public static class SlideItem {
        public final int iconRes;
        public final String title;
        public final String description;

        public SlideItem(int iconRes, String title, String description) {
            this.iconRes = iconRes;
            this.title = title;
            this.description = description;
        }
    }

    private final List<SlideItem> items;

    public OnboardingAdapter(List<SlideItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public SlideHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_onboarding, parent, false);
        return new SlideHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideHolder holder, int position) {
        SlideItem item = items.get(position);
        holder.img.setImageResource(item.iconRes);
        holder.title.setText(item.title);
        holder.desc.setText(item.description);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SlideHolder extends RecyclerView.ViewHolder {
        final ImageView img;
        final TextView title;
        final TextView desc;

        SlideHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgSlideIcon);
            title = itemView.findViewById(R.id.tvSlideTitle);
            desc = itemView.findViewById(R.id.tvSlideDesc);
        }
    }
}

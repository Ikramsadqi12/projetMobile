package com.campus.defissportifs.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.defissportifs.R;
import com.campus.defissportifs.databinding.ItemRankingRowBinding;
import com.campus.defissportifs.model.RankingEntry;
import com.campus.defissportifs.util.DateUtils;

import java.util.ArrayList;
import java.util.List;


public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.ViewHolder> {

    private final List<RankingEntry> items = new ArrayList<>();
    private final boolean isGeneralRanking;

    public RankingAdapter(boolean isGeneralRanking) {
        this.isGeneralRanking = isGeneralRanking;
    }

    public void submitList(List<RankingEntry> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRankingRowBinding binding = ItemRankingRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemRankingRowBinding binding;

        ViewHolder(ItemRankingRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(RankingEntry entry) {
            Context ctx = binding.getRoot().getContext();
            binding.tvRankBadge.setText("#" + entry.getRank());
            binding.tvStudentName.setText(entry.getFullName());

            String meta = entry.getInstitution() + " • " + entry.getMajor();
            if (isGeneralRanking) {
                meta += " (" + entry.getValidatedChallengesCount() + " défi(s) validé(s))";
            }
            binding.tvStudentMeta.setText(meta);
            binding.tvScoreValue.setText(DateUtils.formatScore(entry.getScoreOrPoints(), entry.getUnit()));

            int textColor;
            int bgColor;
            if (entry.getRank() == 1) {
                textColor = ContextCompat.getColor(ctx, R.color.gold);
                bgColor = ContextCompat.getColor(ctx, R.color.gold_bg);
            } else if (entry.getRank() == 2) {
                textColor = ContextCompat.getColor(ctx, R.color.silver);
                bgColor = ContextCompat.getColor(ctx, R.color.silver_bg);
            } else if (entry.getRank() == 3) {
                textColor = ContextCompat.getColor(ctx, R.color.bronze);
                bgColor = ContextCompat.getColor(ctx, R.color.bronze_bg);
            } else {
                textColor = ContextCompat.getColor(ctx, R.color.primary);
                bgColor = ContextCompat.getColor(ctx, R.color.surface_variant);
            }
            binding.tvRankBadge.setTextColor(textColor);
            binding.tvRankBadge.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        }
    }
}

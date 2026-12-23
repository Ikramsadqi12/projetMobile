package com.campus.defissportifs.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.defissportifs.R;
import com.campus.defissportifs.databinding.ItemChallengeCardBinding;
import com.campus.defissportifs.model.Challenge;

import java.util.ArrayList;
import java.util.List;


public class ChallengeAdapter extends RecyclerView.Adapter<ChallengeAdapter.ViewHolder> {

    public interface OnChallengeClickListener {
        void onChallengeClick(Challenge challenge);
    }

    private final List<Challenge> items = new ArrayList<>();
    private final OnChallengeClickListener listener;

    public ChallengeAdapter(OnChallengeClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Challenge> challenges) {
        items.clear();
        if (challenges != null) {
            items.addAll(challenges);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChallengeCardBinding binding = ItemChallengeCardBinding.inflate(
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
        private final ItemChallengeCardBinding binding;

        ViewHolder(ItemChallengeCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Challenge challenge) {
            Context ctx = binding.getRoot().getContext();
            binding.tvSportBadge.setText(challenge.getSport());
            binding.tvChallengeTitle.setText(challenge.getTitle());
            binding.tvChallengeObjective.setText("Objectif : " + challenge.getObjectiveLabel()
                    + " (" + challenge.getObjectiveUnit() + ")");
            binding.tvChallengeDates.setText(challenge.getStartDate() + " → " + challenge.getEndDate());
            binding.tvChallengePlaces.setText(challenge.getCurrentParticipants()
                    + " / " + challenge.getMaxParticipants() + " inscrits");

            String statusLabel = challenge.getStatusLabel();
            if (challenge.isModeratedHidden()) {
                statusLabel = "Masqué";
            }
            binding.tvStatusBadge.setText(statusLabel);

            int textColor;
            int bgColor;
            if (challenge.isModeratedHidden() || Challenge.STATUS_CANCELLED.equals(challenge.getStatus())) {
                textColor = ContextCompat.getColor(ctx, R.color.status_danger);
                bgColor = ContextCompat.getColor(ctx, R.color.status_danger_bg);
            } else if (Challenge.STATUS_PUBLISHED.equals(challenge.getStatus())) {
                textColor = ContextCompat.getColor(ctx, R.color.status_success);
                bgColor = ContextCompat.getColor(ctx, R.color.status_success_bg);
            } else if (Challenge.STATUS_FINISHED.equals(challenge.getStatus())) {
                textColor = ContextCompat.getColor(ctx, R.color.status_info);
                bgColor = ContextCompat.getColor(ctx, R.color.status_info_bg);
            } else {
                textColor = ContextCompat.getColor(ctx, R.color.status_warning);
                bgColor = ContextCompat.getColor(ctx, R.color.status_warning_bg);
            }
            binding.tvStatusBadge.setTextColor(textColor);
            binding.tvStatusBadge.setBackgroundTintList(ColorStateList.valueOf(bgColor));

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onChallengeClick(challenge);
                }
            });
        }
    }
}

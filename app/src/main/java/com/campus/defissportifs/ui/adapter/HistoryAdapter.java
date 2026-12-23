package com.campus.defissportifs.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.defissportifs.databinding.ItemHistoryRowBinding;
import com.campus.defissportifs.model.Participation;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.util.DateUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    public interface OnHistoryClickListener {
        void onHistoryClick(long challengeId);
    }

    private final List<Participation> participations = new ArrayList<>();
    private final Map<Long, ResultSubmission> latestResultByChallenge = new HashMap<>();
    private final OnHistoryClickListener listener;

    public HistoryAdapter(OnHistoryClickListener listener) {
        this.listener = listener;
    }

    public void submitData(List<Participation> participationList, List<ResultSubmission> results) {
        participations.clear();
        latestResultByChallenge.clear();
        if (participationList != null) {
            participations.addAll(participationList);
        }
        if (results != null) {
            for (ResultSubmission r : results) {
                if (!latestResultByChallenge.containsKey(r.getChallengeId())) {
                    latestResultByChallenge.put(r.getChallengeId(), r);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHistoryRowBinding binding = ItemHistoryRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(participations.get(position));
    }

    @Override
    public int getItemCount() {
        return participations.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemHistoryRowBinding binding;

        ViewHolder(ItemHistoryRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Participation p) {
            binding.tvChallengeTitle.setText(p.getChallengeTitle());
            binding.tvParticipationStatus.setText(p.getStatusLabel());
            binding.tvSportAndDate.setText(p.getChallengeSport()
                    + " • Inscrit le " + DateUtils.formatDate(p.getJoinedAt()));

            ResultSubmission res = latestResultByChallenge.get(p.getChallengeId());
            if (res != null) {
                binding.tvResultSummary.setVisibility(View.VISIBLE);
                double score = res.getValidatedScore() != null
                        ? res.getValidatedScore() : res.getSubmittedScore();
                binding.tvResultSummary.setText("Résultat : "
                        + DateUtils.formatScore(score, res.getChallengeUnit())
                        + " (" + res.getReviewStatusLabel() + ")");
            } else {
                binding.tvResultSummary.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onHistoryClick(p.getChallengeId());
            });
        }
    }
}

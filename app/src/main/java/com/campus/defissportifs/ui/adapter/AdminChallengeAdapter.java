package com.campus.defissportifs.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.defissportifs.databinding.ItemAdminChallengeBinding;
import com.campus.defissportifs.model.Challenge;

import java.util.ArrayList;
import java.util.List;


public class AdminChallengeAdapter extends RecyclerView.Adapter<AdminChallengeAdapter.ViewHolder> {

    public interface OnChallengeModerationListener {
        void onToggleHide(Challenge challenge);
        void onCancelChallenge(Challenge challenge);
        void onDeleteChallenge(Challenge challenge);
        void onOpenChallenge(Challenge challenge);
    }

    private final List<Challenge> items = new ArrayList<>();
    private final OnChallengeModerationListener listener;

    public AdminChallengeAdapter(OnChallengeModerationListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Challenge> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminChallengeBinding binding = ItemAdminChallengeBinding.inflate(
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
        private final ItemAdminChallengeBinding binding;

        ViewHolder(ItemAdminChallengeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Challenge c) {
            binding.tvChallengeTitle.setText(c.getTitle());
            String state = c.isModeratedHidden() ? "Masqué par modération" : c.getStatusLabel();
            binding.tvChallengeMeta.setText(c.getSport() + " • Organisateur : "
                    + (c.getOrganizerName() != null ? c.getOrganizerName() : "-")
                    + " • Statut : " + state);

            binding.btnToggleHide.setText(c.isModeratedHidden() ? "Restaurer" : "Masquer");
            binding.btnCancelChallenge.setEnabled(!Challenge.STATUS_CANCELLED.equals(c.getStatus()));

            binding.btnToggleHide.setOnClickListener(v -> {
                if (listener != null) listener.onToggleHide(c);
            });
            binding.btnCancelChallenge.setOnClickListener(v -> {
                if (listener != null) listener.onCancelChallenge(c);
            });
            binding.btnDeleteChallenge.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteChallenge(c);
            });
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onOpenChallenge(c);
            });
        }
    }
}

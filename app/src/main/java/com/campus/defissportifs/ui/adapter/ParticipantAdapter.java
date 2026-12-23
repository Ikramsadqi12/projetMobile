package com.campus.defissportifs.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.defissportifs.R;
import com.campus.defissportifs.databinding.ItemParticipantBinding;
import com.campus.defissportifs.model.Participation;

import java.util.ArrayList;
import java.util.List;


public class ParticipantAdapter extends RecyclerView.Adapter<ParticipantAdapter.ViewHolder> {

    public interface OnParticipantActionListener {
        void onConfirm(Participation participation);
        void onReject(Participation participation);
        void onReportUser(Participation participation);
    }

    private final List<Participation> items = new ArrayList<>();
    private final boolean canManage;
    private final long currentUserId;
    private final OnParticipantActionListener listener;

    public ParticipantAdapter(boolean canManage, long currentUserId, OnParticipantActionListener listener) {
        this.canManage = canManage;
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void submitList(List<Participation> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemParticipantBinding binding = ItemParticipantBinding.inflate(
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
        private final ItemParticipantBinding binding;

        ViewHolder(ItemParticipantBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Participation p) {
            Context ctx = binding.getRoot().getContext();
            binding.tvStudentName.setText(p.getStudentName());
            binding.tvStudentInfo.setText(p.getStudentInstitution() + " • " + p.getStudentMajor());
            binding.tvParticipationStatus.setText(p.getStatusLabel());

            int textColor;
            int bgColor;
            if (Participation.STATUS_CONFIRMED.equals(p.getStatus())) {
                textColor = ContextCompat.getColor(ctx, R.color.status_success);
                bgColor = ContextCompat.getColor(ctx, R.color.status_success_bg);
            } else if (Participation.STATUS_PENDING.equals(p.getStatus())) {
                textColor = ContextCompat.getColor(ctx, R.color.status_warning);
                bgColor = ContextCompat.getColor(ctx, R.color.status_warning_bg);
            } else if (Participation.STATUS_FINISHED.equals(p.getStatus())) {
                textColor = ContextCompat.getColor(ctx, R.color.status_info);
                bgColor = ContextCompat.getColor(ctx, R.color.status_info_bg);
            } else {
                textColor = ContextCompat.getColor(ctx, R.color.status_danger);
                bgColor = ContextCompat.getColor(ctx, R.color.status_danger_bg);
            }
            binding.tvParticipationStatus.setTextColor(textColor);
            binding.tvParticipationStatus.setBackgroundTintList(ColorStateList.valueOf(bgColor));

            boolean showManageButtons = canManage && Participation.STATUS_PENDING.equals(p.getStatus());
            binding.layoutOrganizerActions.setVisibility(showManageButtons ? View.VISIBLE : View.GONE);

            binding.btnConfirmParticipant.setOnClickListener(v -> {
                if (listener != null) listener.onConfirm(p);
            });
            binding.btnRejectParticipant.setOnClickListener(v -> {
                if (listener != null) listener.onReject(p);
            });

            binding.btnReportUser.setVisibility(p.getUserId() == currentUserId ? View.GONE : View.VISIBLE);
            binding.btnReportUser.setOnClickListener(v -> {
                if (listener != null) listener.onReportUser(p);
            });
        }
    }
}

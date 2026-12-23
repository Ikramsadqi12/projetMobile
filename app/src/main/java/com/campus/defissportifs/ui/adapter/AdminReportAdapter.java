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
import com.campus.defissportifs.databinding.ItemAdminReportBinding;
import com.campus.defissportifs.model.Report;
import com.campus.defissportifs.util.DateUtils;

import java.util.ArrayList;
import java.util.List;


public class AdminReportAdapter extends RecyclerView.Adapter<AdminReportAdapter.ViewHolder> {

    public interface OnReportActionListener {
        void onResolve(Report report);
    }

    private final List<Report> items = new ArrayList<>();
    private final OnReportActionListener listener;

    public AdminReportAdapter(OnReportActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Report> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminReportBinding binding = ItemAdminReportBinding.inflate(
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
        private final ItemAdminReportBinding binding;

        ViewHolder(ItemAdminReportBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Report r) {
            Context ctx = binding.getRoot().getContext();
            String typeLabel = Report.TARGET_CHALLENGE.equals(r.getTargetType()) ? "Défi" : "Utilisateur";
            binding.tvReportTarget.setText(typeLabel + " : " + r.getTargetLabel());
            binding.tvReportReason.setText("Motif : " + r.getReason());
            binding.tvReportMeta.setText("Signalé par " + r.getReporterName()
                    + " • " + DateUtils.formatDateTime(r.getCreatedAt()));

            boolean isOpen = Report.STATUS_OPEN.equals(r.getStatus());
            binding.tvReportStatus.setText(isOpen ? "Ouvert" : "Résolu");
            binding.tvReportStatus.setTextColor(ContextCompat.getColor(ctx,
                    isOpen ? R.color.status_warning : R.color.status_success));
            binding.tvReportStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(ctx,
                    isOpen ? R.color.status_warning_bg : R.color.status_success_bg)));

            binding.btnResolveReport.setVisibility(isOpen ? View.VISIBLE : View.GONE);
            binding.btnResolveReport.setOnClickListener(v -> {
                if (listener != null) listener.onResolve(r);
            });
        }
    }
}

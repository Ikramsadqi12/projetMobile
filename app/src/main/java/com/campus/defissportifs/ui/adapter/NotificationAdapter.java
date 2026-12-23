package com.campus.defissportifs.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.defissportifs.R;
import com.campus.defissportifs.databinding.ItemNotificationBinding;
import com.campus.defissportifs.model.NotificationItem;
import com.campus.defissportifs.util.DateUtils;

import java.util.ArrayList;
import java.util.List;


public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    public interface OnNotificationClickListener {
        void onNotificationClick(NotificationItem item);
    }

    private final List<NotificationItem> items = new ArrayList<>();
    private final OnNotificationClickListener listener;

    public NotificationAdapter(OnNotificationClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<NotificationItem> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = ItemNotificationBinding.inflate(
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
        private final ItemNotificationBinding binding;

        ViewHolder(ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(NotificationItem n) {
            Context ctx = binding.getRoot().getContext();
            binding.tvNotifTitle.setText(n.getTitle());
            binding.tvNotifMessage.setText(n.getMessage());
            binding.tvNotifDate.setText(DateUtils.formatDateTime(n.getCreatedAt()));

            if (n.isRead()) {
                binding.viewUnreadDot.setVisibility(View.GONE);
                binding.cardNotification.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface));
            } else {
                binding.viewUnreadDot.setVisibility(View.VISIBLE);
                binding.cardNotification.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.secondary_light));
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onNotificationClick(n);
            });
        }
    }
}

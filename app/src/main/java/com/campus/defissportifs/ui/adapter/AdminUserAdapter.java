package com.campus.defissportifs.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.defissportifs.R;
import com.campus.defissportifs.databinding.ItemAdminUserBinding;
import com.campus.defissportifs.model.User;

import java.util.ArrayList;
import java.util.List;


public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.ViewHolder> {

    public interface OnUserAdminActionListener {
        void onChangeRole(User user);
        void onToggleSuspend(User user);
        void onDeleteUser(User user);
    }

    private final List<User> items = new ArrayList<>();
    private final long currentAdminId;
    private final OnUserAdminActionListener listener;

    public AdminUserAdapter(long currentAdminId, OnUserAdminActionListener listener) {
        this.currentAdminId = currentAdminId;
        this.listener = listener;
    }

    public void submitList(List<User> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminUserBinding binding = ItemAdminUserBinding.inflate(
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
        private final ItemAdminUserBinding binding;

        ViewHolder(ItemAdminUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(User user) {
            Context ctx = binding.getRoot().getContext();
            binding.tvUserName.setText(user.getFullName() + " • " + user.getRole().getLabel());
            binding.tvUserEmail.setText(user.getEmail());
            binding.tvUserMeta.setText(user.getInstitution() + " — " + user.getMajor());

            boolean suspended = user.isSuspended();
            binding.tvUserStatus.setText(suspended ? "Suspendu" : "Actif");
            binding.tvUserStatus.setTextColor(ContextCompat.getColor(ctx,
                    suspended ? R.color.status_danger : R.color.status_success));
            binding.tvUserStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(ctx,
                    suspended ? R.color.status_danger_bg : R.color.status_success_bg)));

            boolean isSelf = user.getId() == currentAdminId;
            binding.btnChangeRole.setEnabled(!isSelf);
            binding.btnToggleSuspend.setEnabled(!isSelf);
            binding.btnDeleteUser.setEnabled(!isSelf);
            binding.btnToggleSuspend.setText(suspended ? "Réactiver" : "Suspendre");

            binding.btnChangeRole.setOnClickListener(v -> {
                if (listener != null) listener.onChangeRole(user);
            });
            binding.btnToggleSuspend.setOnClickListener(v -> {
                if (listener != null) listener.onToggleSuspend(user);
            });
            binding.btnDeleteUser.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteUser(user);
            });
        }
    }
}

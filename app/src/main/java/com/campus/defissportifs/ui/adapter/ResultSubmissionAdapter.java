package com.campus.defissportifs.ui.adapter;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.defissportifs.R;
import com.campus.defissportifs.databinding.ItemResultSubmissionBinding;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.util.DateUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Adaptateur pour la liste des soumissions de résultats (En attente, Validés, Rejetés).
 */
public class ResultSubmissionAdapter extends RecyclerView.Adapter<ResultSubmissionAdapter.ViewHolder> {

    public interface OnReviewActionListener {
        void onAccept(ResultSubmission submission);
        void onReject(ResultSubmission submission);
    }

    private final List<ResultSubmission> items = new ArrayList<>();
    private final OnReviewActionListener listener;

    public ResultSubmissionAdapter(OnReviewActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<ResultSubmission> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemResultSubmissionBinding binding = ItemResultSubmissionBinding.inflate(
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
        private final ItemResultSubmissionBinding binding;

        ViewHolder(ItemResultSubmissionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ResultSubmission sub) {
            Context ctx = binding.getRoot().getContext();
            binding.tvChallengeTitle.setText(sub.getChallengeTitle());
            binding.tvStudentName.setText(sub.getStudentName() + " (" + sub.getStudentInstitution() + ")");
            binding.tvSubmittedScore.setText("Score soumis : "
                    + DateUtils.formatScore(sub.getSubmittedScore(), sub.getChallengeUnit()));
            binding.tvSubmittedDate.setText("Soumis le " + DateUtils.formatDateTime(sub.getSubmittedAt()));

            binding.tvReviewStatusBadge.setText(sub.getReviewStatusLabel());
            if (ResultSubmission.REVIEW_VALIDATED.equals(sub.getReviewStatus())) {
                binding.tvReviewStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.status_success));
                binding.tvReviewStatusBadge.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.status_success_bg)));

                double vScore = sub.getValidatedScore() != null ? sub.getValidatedScore() : sub.getSubmittedScore();
                String detail = "Score validé : " + DateUtils.formatScore(vScore, sub.getChallengeUnit());
                if (sub.getValidatedAt() != null) {
                    detail += " • Le " + DateUtils.formatDateTime(sub.getValidatedAt());
                }
                binding.tvReviewDetails.setText(detail);
                binding.tvReviewDetails.setTextColor(ContextCompat.getColor(ctx, R.color.status_success));
                binding.tvReviewDetails.setVisibility(View.VISIBLE);

                binding.btnAccept.setVisibility(View.VISIBLE);
                binding.btnAccept.setText("Modifier score");
                binding.btnReject.setVisibility(View.VISIBLE);
            } else if (ResultSubmission.REVIEW_REJECTED.equals(sub.getReviewStatus())) {
                binding.tvReviewStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.status_danger));
                binding.tvReviewStatusBadge.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.status_danger_bg)));

                String detail = "Motif : " + (sub.getRejectionReason() != null ? sub.getRejectionReason() : "-");
                binding.tvReviewDetails.setText(detail);
                binding.tvReviewDetails.setTextColor(ContextCompat.getColor(ctx, R.color.status_danger));
                binding.tvReviewDetails.setVisibility(View.VISIBLE);

                binding.btnAccept.setVisibility(View.VISIBLE);
                binding.btnAccept.setText(R.string.btn_validate_result);
                binding.btnReject.setVisibility(View.GONE);
            } else {
                binding.tvReviewStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.status_warning));
                binding.tvReviewStatusBadge.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.status_warning_bg)));
                binding.tvReviewDetails.setVisibility(View.GONE);

                binding.btnAccept.setVisibility(View.VISIBLE);
                binding.btnAccept.setText(R.string.btn_validate_result);
                binding.btnReject.setVisibility(View.VISIBLE);
            }

            if (sub.getComment() != null && !sub.getComment().isEmpty()) {
                binding.tvComment.setVisibility(View.VISIBLE);
                binding.tvComment.setText("Note : " + sub.getComment());
            } else {
                binding.tvComment.setVisibility(View.GONE);
            }

            if (sub.getProofLink() != null && !sub.getProofLink().isEmpty()) {
                binding.tvProofLink.setVisibility(View.VISIBLE);
                binding.tvProofLink.setText("Preuve lien : " + sub.getProofLink());
                binding.tvProofLink.setOnClickListener(v -> {
                    try {
                        Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(sub.getProofLink()));
                        v.getContext().startActivity(viewIntent);
                    } catch (ActivityNotFoundException e) {
                        Toast.makeText(ctx, "Aucune application pour ouvrir ce lien.", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                binding.tvProofLink.setVisibility(View.GONE);
            }

            if (sub.getProofImageUri() != null && !sub.getProofImageUri().isEmpty()) {
                File imgFile = new File(sub.getProofImageUri());
                if (imgFile.exists()) {
                    binding.ivProofImage.setVisibility(View.VISIBLE);
                    binding.ivProofImage.setImageURI(Uri.fromFile(imgFile));
                } else {
                    binding.ivProofImage.setVisibility(View.GONE);
                }
            } else {
                binding.ivProofImage.setVisibility(View.GONE);
            }

            binding.btnAccept.setOnClickListener(v -> {
                if (listener != null) listener.onAccept(sub);
            });
            binding.btnReject.setOnClickListener(v -> {
                if (listener != null) listener.onReject(sub);
            });
        }
    }
}

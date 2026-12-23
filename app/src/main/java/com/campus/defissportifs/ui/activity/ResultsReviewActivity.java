package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.data.NotificationDao;
import com.campus.defissportifs.data.ResultDao;
import com.campus.defissportifs.databinding.ActivityResultsReviewBinding;
import com.campus.defissportifs.databinding.DialogRejectReasonBinding;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.NotificationItem;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.ui.adapter.ResultSubmissionAdapter;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.DateUtils;
import com.campus.defissportifs.util.RoleGuard;
import com.campus.defissportifs.util.RoleThemeUtils;
import com.campus.defissportifs.util.SessionManager;
import com.campus.defissportifs.util.ValidationUtils;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

/**
 * F8 - Vérification des résultats : onglets En attente / Validés / Rejetés.
 */
public class ResultsReviewActivity extends AppCompatActivity {

    private ActivityResultsReviewBinding binding;
    private SessionManager sessionManager;
    private ChallengeDao challengeDao;
    private ResultDao resultDao;
    private NotificationDao notificationDao;
    private ResultSubmissionAdapter adapter;

    private long challengeId = -1L;
    private int currentTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!RoleGuard.enforceRole(this, sessionManager, Role.MANAGER)) {
            return;
        }

        binding = ActivityResultsReviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        challengeDao = new ChallengeDao(this);
        resultDao = new ResultDao(this);
        notificationDao = new NotificationDao(this);

        challengeId = getIntent().getLongExtra(Constants.EXTRA_CHALLENGE_ID, -1L);
        currentTab = getIntent().getIntExtra(Constants.EXTRA_REVIEW_TAB, 0);
        if (currentTab < 0 || currentTab > 2) currentTab = 0;

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        int mgrPrimary = RoleThemeUtils.getPrimaryColor(this, Role.MANAGER);
        binding.btnViewRanking.setTextColor(mgrPrimary);
        binding.btnViewRanking.setStrokeColor(ColorStateList.valueOf(mgrPrimary));

        if (challengeId > 0) {
            Challenge ch = challengeDao.getById(challengeId);
            binding.tvScopeTitle.setText(ch != null ? ch.getTitle() : "Défi #" + challengeId);
        } else {
            binding.tvScopeTitle.setText("Toutes les soumissions");
        }

        binding.btnViewRanking.setOnClickListener(v -> {
            Intent intent = new Intent(this, RankingActivity.class);
            if (challengeId > 0) {
                intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challengeId);
            }
            startActivity(intent);
        });

        adapter = new ResultSubmissionAdapter(new ResultSubmissionAdapter.OnReviewActionListener() {
            @Override
            public void onAccept(ResultSubmission submission) {
                openAcceptDialog(submission);
            }

            @Override
            public void onReject(ResultSubmission submission) {
                openRejectDialog(submission);
            }
        });

        binding.rvPendingResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPendingResults.setAdapter(adapter);

        setupTabs();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadResultsForTab();
    }

    private void setupTabs() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("En attente"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Validés"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Rejetés"));

        TabLayout.Tab initial = binding.tabLayout.getTabAt(currentTab);
        if (initial != null) {
            initial.select();
        }

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadResultsForTab();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadResultsForTab() {
        String status;
        String emptyMsg;
        String countSuffix;
        if (currentTab == 1) {
            status = ResultSubmission.REVIEW_VALIDATED;
            emptyMsg = "Aucun résultat validé pour le moment.";
            countSuffix = " résultat(s) validé(s)";
        } else if (currentTab == 2) {
            status = ResultSubmission.REVIEW_REJECTED;
            emptyMsg = "Aucun résultat rejeté pour le moment.";
            countSuffix = " résultat(s) rejeté(s)";
        } else {
            status = ResultSubmission.REVIEW_PENDING;
            emptyMsg = "Aucune soumission en attente de vérification.";
            countSuffix = " résultat(s) en attente";
        }

        List<ResultSubmission> list = resultDao.listByStatus(challengeId, status);
        binding.tvPendingCount.setText(list.size() + countSuffix);
        adapter.submitList(list);
        binding.tvEmptyPending.setText(emptyMsg);
        binding.tvEmptyPending.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openAcceptDialog(ResultSubmission sub) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        double defaultScore = sub.getValidatedScore() != null ? sub.getValidatedScore() : sub.getSubmittedScore();
        input.setText(String.valueOf(defaultScore));
        input.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("Valider le résultat")
                .setMessage("Score validé pour " + sub.getStudentName() + " (" + sub.getChallengeUnit() + ") :")
                .setView(input)
                .setPositiveButton("Valider", (d, w) -> {
                    Double valScore = ValidationUtils.parseNonNegativeDouble(input.getText().toString());
                    if (valScore == null) {
                        Toast.makeText(this, "Score invalide.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    resultDao.validateResult(sub.getId(), valScore, sessionManager.getUserId());
                    notificationDao.createNotification(sub.getStudentId(), sub.getChallengeId(),
                            "Résultat validé",
                            "Votre résultat (" + DateUtils.formatScore(valScore, sub.getChallengeUnit())
                                    + ") pour « " + sub.getChallengeTitle() + " » a été validé.",
                            NotificationItem.TYPE_RESULT_VALIDATED);
                    notificationDao.createNotification(sub.getStudentId(), sub.getChallengeId(),
                            "Classement mis à jour",
                            "Le classement de « " + sub.getChallengeTitle() + " » a été actualisé.",
                            NotificationItem.TYPE_RANKING_PUBLISHED);
                    Toast.makeText(this, "Résultat validé.", Toast.LENGTH_SHORT).show();
                    loadResultsForTab();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void openRejectDialog(ResultSubmission sub) {
        DialogRejectReasonBinding db = DialogRejectReasonBinding.inflate(LayoutInflater.from(this));
        new AlertDialog.Builder(this)
                .setTitle("Rejeter le résultat")
                .setView(db.getRoot())
                .setPositiveButton("Rejeter", (d, w) -> {
                    String reason = db.etRejectReason.getText() != null
                            ? db.etRejectReason.getText().toString().trim() : "";
                    if (!ValidationUtils.isNotBlank(reason)) {
                        Toast.makeText(this, "Le motif de rejet est obligatoire.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    resultDao.rejectResult(sub.getId(), reason, sessionManager.getUserId());
                    notificationDao.createNotification(sub.getStudentId(), sub.getChallengeId(),
                            "Résultat rejeté",
                            "Votre soumission pour « " + sub.getChallengeTitle() + " » a été rejetée. Motif : " + reason,
                            NotificationItem.TYPE_RESULT_REJECTED);
                    Toast.makeText(this, "Résultat rejeté.", Toast.LENGTH_SHORT).show();
                    loadResultsForTab();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}

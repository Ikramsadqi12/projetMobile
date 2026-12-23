package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.campus.defissportifs.R;
import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.data.NotificationDao;
import com.campus.defissportifs.data.ParticipationDao;
import com.campus.defissportifs.data.ReportDao;
import com.campus.defissportifs.data.ResultDao;
import com.campus.defissportifs.databinding.ActivityChallengeDetailBinding;
import com.campus.defissportifs.databinding.DialogReportBinding;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.NotificationItem;
import com.campus.defissportifs.model.Participation;
import com.campus.defissportifs.model.Report;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.DateUtils;
import com.campus.defissportifs.util.RoleGuard;
import com.campus.defissportifs.util.SessionManager;
import com.campus.defissportifs.util.ValidationUtils;


public class ChallengeDetailActivity extends AppCompatActivity {

    private ActivityChallengeDetailBinding binding;
    private SessionManager sessionManager;
    private ChallengeDao challengeDao;
    private ParticipationDao participationDao;
    private ResultDao resultDao;
    private NotificationDao notificationDao;
    private ReportDao reportDao;

    private long challengeId;
    private Challenge challenge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        binding = ActivityChallengeDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        challengeDao = new ChallengeDao(this);
        participationDao = new ParticipationDao(this);
        resultDao = new ResultDao(this);
        notificationDao = new NotificationDao(this);
        reportDao = new ReportDao(this);

        challengeId = getIntent().getLongExtra(Constants.EXTRA_CHALLENGE_ID, -1L);
        if (challengeId <= 0) {
            Toast.makeText(this, "Défi introuvable.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String submittedStatus = getIntent().getStringExtra(Constants.EXTRA_RESULT_STATUS);
        if (submittedStatus != null) {
            Toast.makeText(this, "Résultat envoyé (statut : " + submittedStatus + ").", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadChallenge();
    }

    private void loadChallenge() {
        challenge = challengeDao.getById(challengeId);
        if (challenge == null) {
            Toast.makeText(this, "Défi introuvable.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.tvSportBadge.setText(challenge.getSport());
        binding.tvStatusBadge.setText(challenge.isModeratedHidden() ? "Masqué" : challenge.getStatusLabel());
        styleStatusBadge();

        binding.tvTitle.setText(challenge.getTitle());
        binding.tvOrganizer.setText("Organisé par " + (challenge.getOrganizerName() != null ? challenge.getOrganizerName() : "Campus"));
        binding.tvDescription.setText(challenge.getDescription());
        binding.tvObjective.setText("Objectif : " + challenge.getObjectiveLabel() + " (" + challenge.getObjectiveUnit() + ")");
        binding.tvRankingRule.setText("Règle de classement : " + challenge.getRankingRuleLabel());
        binding.tvDates.setText("Du " + challenge.getStartDate() + " au " + challenge.getEndDate());
        binding.tvLocation.setText(challenge.getLocation());
        binding.tvPlaces.setText(challenge.getCurrentParticipants() + " / " + challenge.getMaxParticipants()
                + " inscrits (" + challenge.getRemainingPlaces() + " places restantes)");
        binding.tvRules.setText(challenge.getRules());

        configureRoleActions();
    }

    private void styleStatusBadge() {
        int textColor;
        int bgColor;
        if (challenge.isModeratedHidden() || Challenge.STATUS_CANCELLED.equals(challenge.getStatus())) {
            textColor = ContextCompat.getColor(this, R.color.status_danger);
            bgColor = ContextCompat.getColor(this, R.color.status_danger_bg);
        } else if (Challenge.STATUS_PUBLISHED.equals(challenge.getStatus())) {
            textColor = ContextCompat.getColor(this, R.color.status_success);
            bgColor = ContextCompat.getColor(this, R.color.status_success_bg);
        } else if (Challenge.STATUS_FINISHED.equals(challenge.getStatus())) {
            textColor = ContextCompat.getColor(this, R.color.status_info);
            bgColor = ContextCompat.getColor(this, R.color.status_info_bg);
        } else {
            textColor = ContextCompat.getColor(this, R.color.status_warning);
            bgColor = ContextCompat.getColor(this, R.color.status_warning_bg);
        }
        binding.tvStatusBadge.setTextColor(textColor);
        binding.tvStatusBadge.setBackgroundTintList(ColorStateList.valueOf(bgColor));
    }

    private void configureRoleActions() {
        long userId = sessionManager.getUserId();
        Role role = sessionManager.getUserRole();

        binding.btnViewParticipants.setOnClickListener(v -> {
            Intent intent = new Intent(this, ParticipantsActivity.class);
            intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challengeId);
            startActivity(intent);
        });

        binding.btnChallengeRanking.setOnClickListener(v -> {
            Intent intent = new Intent(this, RankingActivity.class);
            intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challengeId);
            startActivity(intent);
        });

        binding.btnReportChallenge.setOnClickListener(v -> openReportDialog());

        // Organisateur propriétaire : Modifier
        if (RoleGuard.canEditChallenge(role, userId, challenge.getOrganizerId())) {
            binding.btnEditChallenge.setVisibility(View.VISIBLE);
            binding.btnEditChallenge.setOnClickListener(v -> {
                Intent intent = new Intent(this, ChallengeFormActivity.class);
                intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challengeId);
                startActivity(intent);
            });
        } else {
            binding.btnEditChallenge.setVisibility(View.GONE);
        }

        // Organisateur propriétaire ou Responsable : Supprimer le défi
        if (RoleGuard.canDeleteChallenge(role, userId, challenge.getOrganizerId())) {
            binding.btnDeleteChallenge.setVisibility(View.VISIBLE);
            binding.btnDeleteChallenge.setOnClickListener(v -> confirmDeleteChallenge());
        } else {
            binding.btnDeleteChallenge.setVisibility(View.GONE);
        }

        // Gestionnaire : Vérifier les résultats
        if (RoleGuard.canReviewResults(role)) {
            binding.btnReviewResults.setVisibility(View.VISIBLE);
            binding.btnReviewResults.setOnClickListener(v -> {
                Intent intent = new Intent(this, ResultsReviewActivity.class);
                intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challengeId);
                startActivity(intent);
            });
        } else {
            binding.btnReviewResults.setVisibility(View.GONE);
        }

        // Étudiant : Participation + Soumission
        if (RoleGuard.canParticipateAndSubmit(role)) {
            binding.cardParticipationStatus.setVisibility(View.VISIBLE);
            Participation p = participationDao.getByChallengeAndUser(challengeId, userId);
            String status = p != null ? p.getStatus() : null;
            binding.tvParticipationStatus.setText(Participation.getLabelForStatus(status));

            ResultSubmission latest = resultDao.getLatestForChallengeAndStudent(challengeId, userId);
            if (latest != null) {
                binding.tvLatestResultInfo.setVisibility(View.VISIBLE);
                String msg = "Dernier résultat soumis : "
                        + DateUtils.formatScore(latest.getSubmittedScore(), challenge.getObjectiveUnit())
                        + " — Statut : " + latest.getReviewStatusLabel();
                if (ResultSubmission.REVIEW_REJECTED.equals(latest.getReviewStatus())
                        && latest.getRejectionReason() != null) {
                    msg += " (Motif : " + latest.getRejectionReason() + ")";
                }
                binding.tvLatestResultInfo.setText(msg);
            } else {
                binding.tvLatestResultInfo.setVisibility(View.GONE);
            }

            boolean isPublished = Challenge.STATUS_PUBLISHED.equals(challenge.getStatus()) && !challenge.isModeratedHidden();
            boolean isActiveParticipant = Participation.STATUS_PENDING.equals(status)
                    || Participation.STATUS_CONFIRMED.equals(status);

            if (isPublished && !isActiveParticipant && !Participation.STATUS_FINISHED.equals(status)) {
                binding.btnJoinOrLeave.setVisibility(View.VISIBLE);
                binding.btnJoinOrLeave.setText(R.string.btn_join_challenge);
                binding.btnJoinOrLeave.setEnabled(challenge.getRemainingPlaces() > 0);
                binding.btnJoinOrLeave.setOnClickListener(v -> joinChallenge(userId));
            } else if (isPublished && isActiveParticipant) {
                binding.btnJoinOrLeave.setVisibility(View.VISIBLE);
                binding.btnJoinOrLeave.setText(R.string.btn_leave_challenge);
                binding.btnJoinOrLeave.setEnabled(true);
                binding.btnJoinOrLeave.setOnClickListener(v -> leaveChallenge(userId));
            } else {
                binding.btnJoinOrLeave.setVisibility(View.GONE);
            }

            if (isPublished && Participation.STATUS_CONFIRMED.equals(status)) {
                binding.btnSubmitResult.setVisibility(View.VISIBLE);
                binding.btnSubmitResult.setOnClickListener(v -> {
                    Intent intent = new Intent(this, SubmitResultActivity.class);
                    intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challengeId);
                    intent.putExtra(Constants.EXTRA_STUDENT_ID, userId);
                    startActivity(intent);
                });
            } else {
                binding.btnSubmitResult.setVisibility(View.GONE);
            }
        } else {
            binding.cardParticipationStatus.setVisibility(View.GONE);
            binding.btnJoinOrLeave.setVisibility(View.GONE);
            binding.btnSubmitResult.setVisibility(View.GONE);
        }
    }

    private void joinChallenge(long userId) {
        if (challenge.getRemainingPlaces() <= 0) {
            Toast.makeText(this, "Plus aucune place disponible.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (participationDao.joinOrRejoin(challengeId, userId)) {
            notificationDao.createNotification(userId, challengeId,
                    "Inscription enregistrée",
                    "Votre demande de participation à « " + challenge.getTitle() + " » est en attente de confirmation.",
                    NotificationItem.TYPE_JOIN);
            Toast.makeText(this, "Inscription enregistrée (en attente de confirmation).", Toast.LENGTH_SHORT).show();
            loadChallenge();
        }
    }

    private void leaveChallenge(long userId) {
        if (participationDao.updateStatus(challengeId, userId, Participation.STATUS_CANCELLED)) {
            Toast.makeText(this, "Vous avez quitté le défi.", Toast.LENGTH_SHORT).show();
            loadChallenge();
        }
    }

    private void confirmDeleteChallenge() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le défi")
                .setMessage("Voulez-vous vraiment supprimer définitivement « " + challenge.getTitle() + " » ?")
                .setPositiveButton("Supprimer", (d, w) -> {
                    if (challengeDao.deleteChallenge(challengeId)) {
                        Toast.makeText(this, "Défi supprimé.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Impossible de supprimer le défi.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void openReportDialog() {
        DialogReportBinding dialogBinding = DialogReportBinding.inflate(LayoutInflater.from(this));
        new AlertDialog.Builder(this)
                .setTitle("Signaler ce défi")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Envoyer", (d, which) -> {
                    String reason = dialogBinding.etReportReason.getText() != null
                            ? dialogBinding.etReportReason.getText().toString().trim() : "";
                    if (!ValidationUtils.isNotBlank(reason)) {
                        Toast.makeText(this, "Veuillez saisir un motif.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    reportDao.createReport(sessionManager.getUserId(), Report.TARGET_CHALLENGE, challengeId, reason);
                    Toast.makeText(this, "Signalement transmis au responsable.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}

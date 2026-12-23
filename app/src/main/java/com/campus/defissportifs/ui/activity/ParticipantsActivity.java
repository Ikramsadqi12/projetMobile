package com.campus.defissportifs.ui.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.data.NotificationDao;
import com.campus.defissportifs.data.ParticipationDao;
import com.campus.defissportifs.data.ReportDao;
import com.campus.defissportifs.databinding.ActivityParticipantsBinding;
import com.campus.defissportifs.databinding.DialogReportBinding;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.NotificationItem;
import com.campus.defissportifs.model.Participation;
import com.campus.defissportifs.model.Report;
import com.campus.defissportifs.ui.adapter.ParticipantAdapter;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.RoleGuard;
import com.campus.defissportifs.util.SessionManager;
import com.campus.defissportifs.util.ValidationUtils;

import java.util.List;

public class ParticipantsActivity extends AppCompatActivity {

    private ActivityParticipantsBinding binding;
    private SessionManager sessionManager;
    private ChallengeDao challengeDao;
    private ParticipationDao participationDao;
    private NotificationDao notificationDao;
    private ReportDao reportDao;

    private long challengeId;
    private Challenge challenge;
    private ParticipantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        binding = ActivityParticipantsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        challengeDao = new ChallengeDao(this);
        participationDao = new ParticipationDao(this);
        notificationDao = new NotificationDao(this);
        reportDao = new ReportDao(this);

        challengeId = getIntent().getLongExtra(Constants.EXTRA_CHALLENGE_ID, -1L);
        challenge = challengeDao.getById(challengeId);
        if (challenge == null) {
            Toast.makeText(this, "Défi introuvable.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.tvChallengeTitle.setText(challenge.getTitle());

        boolean canManage = RoleGuard.canManageParticipants(
                sessionManager.getUserRole(), sessionManager.getUserId(), challenge.getOrganizerId());

        adapter = new ParticipantAdapter(canManage, sessionManager.getUserId(),
                new ParticipantAdapter.OnParticipantActionListener() {
                    @Override
                    public void onConfirm(Participation p) {
                        participationDao.updateStatus(challengeId, p.getUserId(), Participation.STATUS_CONFIRMED);
                        notificationDao.createNotification(p.getUserId(), challengeId,
                                "Inscription confirmée",
                                "Votre participation à « " + challenge.getTitle() + " » a été confirmée !",
                                NotificationItem.TYPE_JOIN);
                        Toast.makeText(ParticipantsActivity.this, "Participant confirmé.", Toast.LENGTH_SHORT).show();
                        loadParticipants();
                    }

                    @Override
                    public void onReject(Participation p) {
                        participationDao.updateStatus(challengeId, p.getUserId(), Participation.STATUS_CANCELLED);
                        notificationDao.createNotification(p.getUserId(), challengeId,
                                "Inscription refusée",
                                "Votre inscription à « " + challenge.getTitle() + " » n'a pas été retenue.",
                                NotificationItem.TYPE_CHALLENGE_UPDATE);
                        Toast.makeText(ParticipantsActivity.this, "Inscription annulée.", Toast.LENGTH_SHORT).show();
                        loadParticipants();
                    }

                    @Override
                    public void onReportUser(Participation p) {
                        openReportUserDialog(p);
                    }
                });

        binding.rvParticipants.setLayoutManager(new LinearLayoutManager(this));
        binding.rvParticipants.setAdapter(adapter);
        loadParticipants();
    }

    private void loadParticipants() {
        List<Participation> list = participationDao.listByChallenge(challengeId);
        int pending = 0;
        int confirmed = 0;
        for (Participation p : list) {
            if (Participation.STATUS_PENDING.equals(p.getStatus())) pending++;
            else if (Participation.STATUS_CONFIRMED.equals(p.getStatus())
                    || Participation.STATUS_FINISHED.equals(p.getStatus())) confirmed++;
        }
        binding.tvSummary.setText(list.size() + " inscrits • " + confirmed + " confirmés • " + pending + " en attente");
        adapter.submitList(list);
        binding.tvEmptyParticipants.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openReportUserDialog(Participation p) {
        DialogReportBinding db = DialogReportBinding.inflate(LayoutInflater.from(this));
        new AlertDialog.Builder(this)
                .setTitle("Signaler " + p.getStudentName())
                .setView(db.getRoot())
                .setPositiveButton("Envoyer", (d, w) -> {
                    String reason = db.etReportReason.getText() != null
                            ? db.etReportReason.getText().toString().trim() : "";
                    if (!ValidationUtils.isNotBlank(reason)) {
                        Toast.makeText(this, "Veuillez saisir un motif.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    reportDao.createReport(sessionManager.getUserId(), Report.TARGET_USER, p.getUserId(), reason);
                    Toast.makeText(this, "Signalement envoyé au responsable.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}

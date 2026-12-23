package com.campus.defissportifs.ui.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.campus.defissportifs.R;
import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.data.NotificationDao;
import com.campus.defissportifs.data.ParticipationDao;
import com.campus.defissportifs.databinding.ActivityChallengeFormBinding;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.NotificationItem;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.RoleGuard;
import com.campus.defissportifs.util.RoleThemeUtils;
import com.campus.defissportifs.util.SessionManager;
import com.campus.defissportifs.util.ValidationUtils;

import java.util.Calendar;
import java.util.Locale;


public class ChallengeFormActivity extends AppCompatActivity {

    private ActivityChallengeFormBinding binding;
    private SessionManager sessionManager;
    private ChallengeDao challengeDao;
    private ParticipationDao participationDao;
    private NotificationDao notificationDao;

    private long editingChallengeId = -1L;
    private Challenge existingChallenge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!RoleGuard.enforceRole(this, sessionManager, Role.ORGANIZER)) {
            return;
        }

        binding = ActivityChallengeFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        challengeDao = new ChallengeDao(this);
        participationDao = new ParticipationDao(this);
        notificationDao = new NotificationDao(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        int orgPrimary = RoleThemeUtils.getPrimaryColor(this, sessionManager.getUserRole());
        binding.btnPublish.setBackgroundTintList(ColorStateList.valueOf(orgPrimary));
        binding.btnSaveDraft.setTextColor(orgPrimary);
        binding.btnSaveDraft.setStrokeColor(ColorStateList.valueOf(orgPrimary));
        setupSpinners();
        setupDatePickers();

        editingChallengeId = getIntent().getLongExtra(Constants.EXTRA_CHALLENGE_ID, -1L);
        if (editingChallengeId > 0) {
            existingChallenge = challengeDao.getById(editingChallengeId);
            if (existingChallenge == null || existingChallenge.getOrganizerId() != sessionManager.getUserId()) {
                Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            binding.toolbar.setTitle(R.string.challenge_form_edit_title);
            populateForm(existingChallenge);
            binding.btnFinishChallenge.setVisibility(View.VISIBLE);
            binding.btnCancelChallenge.setVisibility(View.VISIBLE);
            binding.btnDeleteChallenge.setVisibility(View.VISIBLE);
        }

        binding.btnPublish.setOnClickListener(v -> saveChallenge(Challenge.STATUS_PUBLISHED));
        binding.btnSaveDraft.setOnClickListener(v -> saveChallenge(Challenge.STATUS_DRAFT));
        binding.btnFinishChallenge.setOnClickListener(v -> confirmStatusChange(Challenge.STATUS_FINISHED,
                "Clôturer ce défi ?", "Les participations confirmées passeront à « Terminée » et les participants seront notifiés."));
        binding.btnCancelChallenge.setOnClickListener(v -> confirmStatusChange(Challenge.STATUS_CANCELLED,
                "Annuler ce défi ?", "Tous les participants inscrits seront notifiés de l'annulation."));
        binding.btnDeleteChallenge.setOnClickListener(v -> confirmDeleteChallenge());
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> sportAdapter = ArrayAdapter.createFromResource(
                this, R.array.sports_form_options, android.R.layout.simple_spinner_item);
        sportAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerSport.setAdapter(sportAdapter);

        ArrayAdapter<CharSequence> ruleAdapter = ArrayAdapter.createFromResource(
                this, R.array.ranking_rules, android.R.layout.simple_spinner_item);
        ruleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerRankingRule.setAdapter(ruleAdapter);
    }

    private void setupDatePickers() {
        binding.etStartDate.setOnClickListener(v -> showDatePicker(binding.etStartDate));
        binding.etEndDate.setOnClickListener(v -> showDatePicker(binding.etEndDate));
    }

    private void showDatePicker(EditText target) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            target.setText(formatted);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void populateForm(Challenge c) {
        binding.etTitle.setText(c.getTitle());
        binding.etDescription.setText(c.getDescription());
        binding.etObjective.setText(c.getObjectiveLabel());
        binding.etUnit.setText(c.getObjectiveUnit());
        binding.etStartDate.setText(c.getStartDate());
        binding.etEndDate.setText(c.getEndDate());
        binding.etLocation.setText(c.getLocation());
        binding.etMaxParticipants.setText(String.valueOf(c.getMaxParticipants()));
        binding.etRules.setText(c.getRules());

        ArrayAdapter<?> sportAdapter = (ArrayAdapter<?>) binding.spinnerSport.getAdapter();
        for (int i = 0; i < sportAdapter.getCount(); i++) {
            if (String.valueOf(sportAdapter.getItem(i)).equalsIgnoreCase(c.getSport())) {
                binding.spinnerSport.setSelection(i);
                break;
            }
        }
        binding.spinnerRankingRule.setSelection(
                Challenge.RULE_LOWEST_WINS.equals(c.getRankingRule()) ? 1 : 0);
    }

    private void saveChallenge(String targetStatus) {
        String title = textOf(binding.etTitle);
        String desc = textOf(binding.etDescription);
        String objective = textOf(binding.etObjective);
        String unit = textOf(binding.etUnit);
        String startDate = textOf(binding.etStartDate);
        String endDate = textOf(binding.etEndDate);
        String location = textOf(binding.etLocation);
        String maxPartText = textOf(binding.etMaxParticipants);
        String rules = textOf(binding.etRules);

        clearErrors();
        boolean valid = true;
        if (!ValidationUtils.isNotBlank(title)) {
            binding.tilTitle.setError("Titre requis");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(desc)) {
            binding.tilDescription.setError("Description requise");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(objective)) {
            binding.tilObjective.setError("Objectif requis");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(unit)) {
            binding.tilUnit.setError("Unité requise");
            valid = false;
        }
        if (!ValidationUtils.isValidDateRange(startDate, endDate)) {
            binding.tilStartDate.setError("Dates invalides");
            binding.tilEndDate.setError("Fin >= Début (AAAA-MM-JJ)");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(location)) {
            binding.tilLocation.setError("Lieu requis");
            valid = false;
        }
        if (!ValidationUtils.isValidPositiveInt(maxPartText)) {
            binding.tilMaxParticipants.setError("Nombre positif requis");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(rules)) {
            binding.tilRules.setError("Règles requises");
            valid = false;
        }
        if (!valid) return;

        Challenge challenge = existingChallenge != null ? existingChallenge : new Challenge();
        long organizerId = getIntent().getLongExtra(Constants.EXTRA_ORGANIZER_ID, sessionManager.getUserId());
        challenge.setOrganizerId(existingChallenge != null ? existingChallenge.getOrganizerId() : organizerId);
        challenge.setTitle(title);
        challenge.setDescription(desc);
        challenge.setSport(binding.spinnerSport.getSelectedItem().toString());
        challenge.setObjectiveLabel(objective);
        challenge.setObjectiveUnit(unit);
        challenge.setRankingRule(binding.spinnerRankingRule.getSelectedItemPosition() == 1
                ? Challenge.RULE_LOWEST_WINS : Challenge.RULE_HIGHEST_WINS);
        challenge.setStartDate(startDate);
        challenge.setEndDate(endDate);
        challenge.setLocation(location);
        challenge.setMaxParticipants(Integer.parseInt(maxPartText));
        challenge.setRules(rules);
        challenge.setStatus(targetStatus);

        long resultChallengeId;
        if (existingChallenge == null) {
            resultChallengeId = challengeDao.insert(challenge);
        } else {
            challengeDao.update(challenge);
            resultChallengeId = existingChallenge.getId();
            if (Challenge.STATUS_PUBLISHED.equals(targetStatus)) {
                notificationDao.notifyChallengeParticipants(resultChallengeId,
                        "Défi modifié",
                        "Les détails du défi « " + title + " » ont été mis à jour.",
                        NotificationItem.TYPE_CHALLENGE_UPDATE);
            }
        }

        if (resultChallengeId > 0) {
            Toast.makeText(this,
                    Challenge.STATUS_PUBLISHED.equals(targetStatus) ? "Défi publié !" : "Brouillon enregistré.",
                    Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, ChallengeDetailActivity.class);
            intent.putExtra(Constants.EXTRA_CHALLENGE_ID, resultChallengeId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'enregistrement.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmStatusChange(String newStatus, String title, String message) {
        if (existingChallenge == null) return;
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Confirmer", (d, w) -> {
                    challengeDao.updateStatus(existingChallenge.getId(), newStatus);
                    if (Challenge.STATUS_FINISHED.equals(newStatus)) {
                        participationDao.markAllConfirmedAsFinished(existingChallenge.getId());
                        notificationDao.notifyChallengeParticipants(existingChallenge.getId(),
                                "Défi terminé",
                                "Le défi « " + existingChallenge.getTitle() + " » est terminé. Consultez le classement !",
                                NotificationItem.TYPE_CHALLENGE_ENDED);
                        notificationDao.notifyChallengeParticipants(existingChallenge.getId(),
                                "Classement publié",
                                "Le classement de « " + existingChallenge.getTitle() + " » a été publié.",
                                NotificationItem.TYPE_RANKING_PUBLISHED);
                    } else if (Challenge.STATUS_CANCELLED.equals(newStatus)) {
                        notificationDao.notifyChallengeParticipants(existingChallenge.getId(),
                                "Défi annulé",
                                "Le défi « " + existingChallenge.getTitle() + " » a été annulé par l'organisateur.",
                                NotificationItem.TYPE_CHALLENGE_UPDATE);
                    }
                    Intent intent = new Intent(this, ChallengeDetailActivity.class);
                    intent.putExtra(Constants.EXTRA_CHALLENGE_ID, existingChallenge.getId());
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Retour", null)
                .show();
    }

    private void confirmDeleteChallenge() {
        if (existingChallenge == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le défi")
                .setMessage("Voulez-vous vraiment supprimer définitivement « " + existingChallenge.getTitle() + " » ?")
                .setPositiveButton("Supprimer", (d, w) -> {
                    if (challengeDao.deleteChallenge(existingChallenge.getId())) {
                        Toast.makeText(this, "Défi supprimé.", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, ChallengeListActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Impossible de supprimer le défi.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Retour", null)
                .show();
    }

    private void clearErrors() {
        binding.tilTitle.setError(null);
        binding.tilDescription.setError(null);
        binding.tilObjective.setError(null);
        binding.tilUnit.setError(null);
        binding.tilStartDate.setError(null);
        binding.tilEndDate.setError(null);
        binding.tilLocation.setError(null);
        binding.tilMaxParticipants.setError(null);
        binding.tilRules.setError(null);
    }

    private String textOf(EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}

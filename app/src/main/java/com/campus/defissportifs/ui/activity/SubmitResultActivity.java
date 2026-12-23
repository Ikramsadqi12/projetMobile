package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.data.ParticipationDao;
import com.campus.defissportifs.data.ResultDao;
import com.campus.defissportifs.databinding.ActivitySubmitResultBinding;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.Participation;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.RoleGuard;
import com.campus.defissportifs.util.SessionManager;
import com.campus.defissportifs.util.ValidationUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;


public class SubmitResultActivity extends AppCompatActivity {

    private ActivitySubmitResultBinding binding;
    private SessionManager sessionManager;
    private ChallengeDao challengeDao;
    private ParticipationDao participationDao;
    private ResultDao resultDao;

    private long challengeId;
    private long studentId;
    private Challenge challenge;
    private String localProofImagePath;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    String saved = copyImageToInternalStorage(uri);
                    if (saved != null) {
                        localProofImagePath = saved;
                        binding.ivProofPreview.setVisibility(View.VISIBLE);
                        binding.ivProofPreview.setImageURI(Uri.fromFile(new File(saved)));
                    } else {
                        Toast.makeText(this, "Impossible de charger l'image.", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!RoleGuard.enforceRole(this, sessionManager, Role.STUDENT)) {
            return;
        }

        binding = ActivitySubmitResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        challengeDao = new ChallengeDao(this);
        participationDao = new ParticipationDao(this);
        resultDao = new ResultDao(this);

        challengeId = getIntent().getLongExtra(Constants.EXTRA_CHALLENGE_ID, -1L);
        studentId = getIntent().getLongExtra(Constants.EXTRA_STUDENT_ID, sessionManager.getUserId());

        challenge = challengeDao.getById(challengeId);
        if (challenge == null) {
            Toast.makeText(this, "Défi introuvable.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Participation participation = participationDao.getByChallengeAndUser(challengeId, studentId);
        if (participation == null || !Participation.STATUS_CONFIRMED.equals(participation.getStatus())) {
            Toast.makeText(this, "Votre participation doit être confirmée avant de soumettre.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.tvChallengeTitle.setText(challenge.getTitle());
        binding.tvObjectiveInfo.setText("Objectif : " + challenge.getObjectiveLabel()
                + " (unité : " + challenge.getObjectiveUnit() + ")");
        binding.tilScore.setHint("Score réalisé (" + challenge.getObjectiveUnit() + ")");

        binding.btnPickPhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        binding.btnSendResult.setOnClickListener(v -> submit());
    }

    private void submit() {
        String scoreStr = binding.etScore.getText() != null ? binding.etScore.getText().toString().trim() : "";
        String proofLink = binding.etProofLink.getText() != null ? binding.etProofLink.getText().toString().trim() : "";
        String comment = binding.etComment.getText() != null ? binding.etComment.getText().toString().trim() : "";

        binding.tilScore.setError(null);
        binding.tilProofLink.setError(null);

        Double score = ValidationUtils.parseNonNegativeDouble(scoreStr);
        boolean valid = true;
        if (score == null) {
            binding.tilScore.setError("Score numérique valide requis");
            valid = false;
        }
        if (!ValidationUtils.isValidOptionalUrl(proofLink)) {
            binding.tilProofLink.setError("Lien invalide (doit commencer par http:// ou https://)");
            valid = false;
        }
        if (!valid) return;

        long id = resultDao.submitResult(challengeId, studentId, score, proofLink, localProofImagePath, comment);
        if (id > 0) {
            Intent intent = new Intent(this, ChallengeDetailActivity.class);
            intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challengeId);
            intent.putExtra(Constants.EXTRA_RESULT_STATUS, "en attente");
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'envoi du résultat.", Toast.LENGTH_SHORT).show();
        }
    }

    private String copyImageToInternalStorage(Uri sourceUri) {
        try {
            File proofsDir = new File(getFilesDir(), "proofs");
            if (!proofsDir.exists() && !proofsDir.mkdirs()) {
                return null;
            }
            File outFile = new File(proofsDir, "proof_" + System.currentTimeMillis() + ".jpg");
            try (InputStream in = getContentResolver().openInputStream(sourceUri);
                 OutputStream out = new FileOutputStream(outFile)) {
                if (in == null) return null;
                byte[] buffer = new byte[4096];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }
}

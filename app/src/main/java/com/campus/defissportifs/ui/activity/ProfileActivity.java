package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.campus.defissportifs.data.ParticipationDao;
import com.campus.defissportifs.data.ResultDao;
import com.campus.defissportifs.data.UserDao;
import com.campus.defissportifs.databinding.ActivityProfileBinding;
import com.campus.defissportifs.model.Participation;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.model.User;
import com.campus.defissportifs.ui.adapter.HistoryAdapter;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.SessionManager;
import com.campus.defissportifs.util.ValidationUtils;

import java.util.List;


public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private SessionManager sessionManager;
    private UserDao userDao;
    private ParticipationDao participationDao;
    private ResultDao resultDao;
    private HistoryAdapter historyAdapter;

    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userDao = new UserDao(this);
        participationDao = new ParticipationDao(this);
        resultDao = new ResultDao(this);

        userId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, sessionManager.getUserId());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        historyAdapter = new HistoryAdapter(challengeId -> {
            Intent intent = new Intent(this, ChallengeDetailActivity.class);
            intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challengeId);
            startActivity(intent);
        });
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHistory.setAdapter(historyAdapter);

        binding.btnSaveProfile.setOnClickListener(v -> saveProfile());
        binding.btnLogout.setOnClickListener(v -> logout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileAndHistory();
    }

    private void loadProfileAndHistory() {
        User user = userDao.getById(userId);
        if (user == null) {
            logout();
            return;
        }
        binding.tvEmail.setText(user.getEmail());
        binding.tvRoleBadge.setText(user.getRole().getLabel());
        binding.etFirstName.setText(user.getFirstName());
        binding.etLastName.setText(user.getLastName());
        binding.etInstitution.setText(user.getInstitution());
        binding.etMajor.setText(user.getMajor());

        List<Participation> participations = participationDao.listHistoryByUser(userId);
        List<ResultSubmission> results = resultDao.listByStudent(userId);
        historyAdapter.submitData(participations, results);
        binding.tvEmptyHistory.setVisibility(participations.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void saveProfile() {
        String firstName = textOf(binding.etFirstName);
        String lastName = textOf(binding.etLastName);
        String institution = textOf(binding.etInstitution);
        String major = textOf(binding.etMajor);

        binding.tilFirstName.setError(null);
        binding.tilLastName.setError(null);
        binding.tilInstitution.setError(null);
        binding.tilMajor.setError(null);

        boolean valid = true;
        if (!ValidationUtils.isNotBlank(firstName)) {
            binding.tilFirstName.setError("Prénom requis");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(lastName)) {
            binding.tilLastName.setError("Nom requis");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(institution)) {
            binding.tilInstitution.setError("Établissement requis");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(major)) {
            binding.tilMajor.setError("Filière requise");
            valid = false;
        }
        if (!valid) return;

        if (userDao.updateProfile(userId, firstName, lastName, institution, major)) {
            User updated = userDao.getById(userId);
            if (updated != null) {
                sessionManager.saveSession(updated);
            }
            Toast.makeText(this, "Profil mis à jour.", Toast.LENGTH_SHORT).show();
        }
    }

    private void logout() {
        sessionManager.clearSession();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}

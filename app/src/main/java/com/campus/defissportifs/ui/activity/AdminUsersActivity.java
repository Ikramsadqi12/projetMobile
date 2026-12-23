package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.campus.defissportifs.R;
import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.data.ReportDao;
import com.campus.defissportifs.data.UserDao;
import com.campus.defissportifs.databinding.ActivityAdminUsersBinding;
import com.campus.defissportifs.model.AdminStats;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.Report;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.model.User;
import com.campus.defissportifs.ui.adapter.AdminChallengeAdapter;
import com.campus.defissportifs.ui.adapter.AdminReportAdapter;
import com.campus.defissportifs.ui.adapter.AdminUserAdapter;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.RoleGuard;
import com.campus.defissportifs.util.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;


public class AdminUsersActivity extends AppCompatActivity {

    private ActivityAdminUsersBinding binding;
    private SessionManager sessionManager;
    private UserDao userDao;
    private ChallengeDao challengeDao;
    private ReportDao reportDao;

    private AdminUserAdapter userAdapter;
    private AdminChallengeAdapter challengeAdapter;
    private AdminReportAdapter reportAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!RoleGuard.enforceRole(this, sessionManager, Role.ADMIN)) {
            return;
        }

        binding = ActivityAdminUsersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userDao = new UserDao(this);
        challengeDao = new ChallengeDao(this);
        reportDao = new ReportDao(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        setupTabs();
        setupUsersTab();
        setupModerationTab();
        setupReportsTab();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAll();
    }

    private void setupTabs() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.tab_users));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.tab_moderation));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.tab_reports_stats));

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                binding.panelUsers.setVisibility(pos == 0 ? View.VISIBLE : View.GONE);
                binding.panelModeration.setVisibility(pos == 1 ? View.VISIBLE : View.GONE);
                binding.panelReportsStats.setVisibility(pos == 2 ? View.VISIBLE : View.GONE);
                refreshAll();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupUsersTab() {
        List<String> roleOptions = new ArrayList<>();
        roleOptions.add("Tous les rôles");
        for (Role r : Role.values()) {
            roleOptions.add(r.getLabel());
        }
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, roleOptions);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerRoleFilter.setAdapter(roleAdapter);

        binding.spinnerRoleFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadUsers();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.etSearchUsers.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadUsers();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        userAdapter = new AdminUserAdapter(sessionManager.getUserId(), new AdminUserAdapter.OnUserAdminActionListener() {
            @Override
            public void onChangeRole(User user) {
                showRolePickerDialog(user);
            }

            @Override
            public void onToggleSuspend(User user) {
                String newStatus = user.isSuspended() ? User.STATUS_ACTIVE : User.STATUS_SUSPENDED;
                userDao.updateStatus(user.getId(), newStatus);
                Toast.makeText(AdminUsersActivity.this,
                        user.isSuspended() ? "Compte réactivé." : "Compte suspendu.", Toast.LENGTH_SHORT).show();
                refreshAll();
            }

            @Override
            public void onDeleteUser(User user) {
                new AlertDialog.Builder(AdminUsersActivity.this)
                        .setTitle("Retirer le compte")
                        .setMessage("Supprimer définitivement le compte de " + user.getFullName() + " ?")
                        .setPositiveButton("Supprimer", (d, w) -> {
                            userDao.deleteUser(user.getId());
                            Toast.makeText(AdminUsersActivity.this, "Compte retiré.", Toast.LENGTH_SHORT).show();
                            refreshAll();
                        })
                        .setNegativeButton("Annuler", null)
                        .show();
            }
        });
        binding.rvAdminUsers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAdminUsers.setAdapter(userAdapter);
    }

    private void showRolePickerDialog(User user) {
        Role[] roles = Role.values();
        String[] labels = new String[roles.length];
        int checked = 0;
        for (int i = 0; i < roles.length; i++) {
            labels[i] = roles[i].getLabel();
            if (roles[i] == user.getRole()) checked = i;
        }

        new AlertDialog.Builder(this)
                .setTitle("Attribuer un rôle à " + user.getFullName())
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    userDao.updateRole(user.getId(), roles[which]);
                    Toast.makeText(this, "Rôle mis à jour : " + roles[which].getLabel(), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    refreshAll();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void setupModerationTab() {
        challengeAdapter = new AdminChallengeAdapter(new AdminChallengeAdapter.OnChallengeModerationListener() {
            @Override
            public void onToggleHide(Challenge challenge) {
                challengeDao.setModeratedHidden(challenge.getId(), !challenge.isModeratedHidden());
                Toast.makeText(AdminUsersActivity.this,
                        challenge.isModeratedHidden() ? "Défi restauré." : "Défi masqué.", Toast.LENGTH_SHORT).show();
                refreshAll();
            }

            @Override
            public void onCancelChallenge(Challenge challenge) {
                challengeDao.updateStatus(challenge.getId(), Challenge.STATUS_CANCELLED);
                Toast.makeText(AdminUsersActivity.this, "Défi annulé.", Toast.LENGTH_SHORT).show();
                refreshAll();
            }

            @Override
            public void onDeleteChallenge(Challenge challenge) {
                new AlertDialog.Builder(AdminUsersActivity.this)
                        .setTitle("Supprimer le défi")
                        .setMessage("Supprimer définitivement « " + challenge.getTitle() + " » ?")
                        .setPositiveButton("Supprimer", (d, w) -> {
                            challengeDao.deleteChallenge(challenge.getId());
                            Toast.makeText(AdminUsersActivity.this, "Défi supprimé.", Toast.LENGTH_SHORT).show();
                            refreshAll();
                        })
                        .setNegativeButton("Annuler", null)
                        .show();
            }

            @Override
            public void onOpenChallenge(Challenge challenge) {
                Intent intent = new Intent(AdminUsersActivity.this, ChallengeDetailActivity.class);
                intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challenge.getId());
                startActivity(intent);
            }
        });
        binding.rvAdminChallenges.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAdminChallenges.setAdapter(challengeAdapter);
    }

    private void setupReportsTab() {
        reportAdapter = new AdminReportAdapter(report -> {
            reportDao.resolveReport(report.getId());
            Toast.makeText(this, "Signalement marqué comme résolu.", Toast.LENGTH_SHORT).show();
            refreshAll();
        });
        binding.rvAdminReports.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAdminReports.setAdapter(reportAdapter);
    }

    private void refreshAll() {
        loadUsers();
        loadChallenges();
        loadReportsAndStats();
    }

    private void loadUsers() {
        String query = binding.etSearchUsers.getText() != null
                ? binding.etSearchUsers.getText().toString() : "";
        int pos = binding.spinnerRoleFilter.getSelectedItemPosition();
        Role roleFilter = pos > 0 ? Role.values()[pos - 1] : null;
        userAdapter.submitList(userDao.searchUsers(query, roleFilter));
    }

    private void loadChallenges() {
        challengeAdapter.submitList(challengeDao.searchChallenges(
                Role.ADMIN, sessionManager.getUserId(), "", null, null));
    }

    private void loadReportsAndStats() {
        AdminStats s = reportDao.getAdminStats();
        String summary = "• Utilisateurs : " + s.totalUsers
                + " (" + s.activeUsers + " actifs, " + s.suspendedUsers + " suspendus)\n"
                + "• Défis : " + s.totalChallenges + " au total (" + s.publishedChallenges + " publiés visibles)\n"
                + "• Participations enregistrées : " + s.totalParticipations + "\n"
                + "• Résultats : " + s.validatedResults + " validés, " + s.pendingResults + " en attente\n"
                + "• Signalements ouverts : " + s.openReports;
        binding.tvStatsSummary.setText(summary);
        reportAdapter.submitList(reportDao.listAll());
    }
}

package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.data.DashboardDao;
import com.campus.defissportifs.data.NotificationDao;
import com.campus.defissportifs.data.UserDao;
import com.campus.defissportifs.databinding.ActivityHomeBinding;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.model.User;
import com.campus.defissportifs.ui.adapter.ChallengeAdapter;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.RoleGuard;
import com.campus.defissportifs.util.RoleThemeUtils;
import com.campus.defissportifs.util.SessionManager;

import java.util.List;

/**
 * F3 - Accueil & Tableau de bord personnalisé par rôle.
 */
public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private SessionManager sessionManager;
    private UserDao userDao;
    private ChallengeDao challengeDao;
    private NotificationDao notificationDao;
    private DashboardDao dashboardDao;
    private ChallengeAdapter recentAdapter;
    private long currentUserId;
    private Role currentRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userDao = new UserDao(this);
        challengeDao = new ChallengeDao(this);
        notificationDao = new NotificationDao(this);
        dashboardDao = new DashboardDao(this);

        currentUserId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, sessionManager.getUserId());
        String roleCode = getIntent().getStringExtra(Constants.EXTRA_USER_ROLE);
        currentRole = roleCode != null ? Role.fromCode(roleCode) : sessionManager.getUserRole();

        setupQuickActions();
        setupRecycler();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUserAndData();
    }

    private void setupQuickActions() {
        binding.cardViewChallenges.setOnClickListener(v -> openChallengeList());
        binding.tvSeeAllChallenges.setOnClickListener(v -> openChallengeList());

        binding.cardRanking.setOnClickListener(v ->
                startActivity(new Intent(this, RankingActivity.class)));

        binding.cardProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, currentUserId);
            startActivity(intent);
        });

        binding.btnNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(this, NotificationsActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, currentUserId);
            startActivity(intent);
        });

        binding.cardCreateChallenge.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChallengeFormActivity.class);
            intent.putExtra(Constants.EXTRA_ORGANIZER_ID, currentUserId);
            startActivity(intent);
        });

        binding.cardReviewResults.setOnClickListener(v ->
                startActivity(new Intent(this, ResultsReviewActivity.class)));

        binding.cardAdminUsers.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminUsersActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ROLE, currentRole.getCode());
            startActivity(intent);
        });
    }

    private void openChallengeList() {
        Intent intent = new Intent(this, ChallengeListActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ROLE, currentRole.getCode());
        startActivity(intent);
    }

    private void openResultsReviewTab(int tabIndex) {
        Intent intent = new Intent(this, ResultsReviewActivity.class);
        intent.putExtra(Constants.EXTRA_REVIEW_TAB, tabIndex);
        startActivity(intent);
    }

    private void setupRecycler() {
        recentAdapter = new ChallengeAdapter(challenge -> {
            Intent intent = new Intent(this, ChallengeDetailActivity.class);
            intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challenge.getId());
            startActivity(intent);
        });
        binding.rvRecentChallenges.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecentChallenges.setAdapter(recentAdapter);
    }

    private void refreshUserAndData() {
        User user = userDao.getById(currentUserId);
        if (user == null || user.isSuspended()) {
            sessionManager.clearSession();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        currentRole = user.getRole();
        sessionManager.saveSession(user);

        binding.tvWelcomeUser.setText("Bonjour, " + user.getFirstName());
        binding.tvUserRoleBadge.setText(currentRole.getLabel());

        applyRoleThemeAndDashboard();

        int unread = notificationDao.countUnread(currentUserId);
        if (unread > 0) {
            binding.tvUnreadBadge.setVisibility(View.VISIBLE);
            binding.tvUnreadBadge.setText(unread > 99 ? "99+" : String.valueOf(unread));
        } else {
            binding.tvUnreadBadge.setVisibility(View.GONE);
        }

        List<Challenge> recent = challengeDao.listRecent(currentRole, currentUserId, 5);
        recentAdapter.submitList(recent);
        binding.tvEmptyRecent.setVisibility(recent.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void applyRoleThemeAndDashboard() {
        int primary = RoleThemeUtils.getPrimaryColor(this, currentRole);
        int light = RoleThemeUtils.getLightColor(this, currentRole);
        int softBg = RoleThemeUtils.getSoftBgColor(this, currentRole);

        binding.layoutHeader.setBackground(RoleThemeUtils.createHeaderGradient(this, currentRole));
        binding.tvUserRoleBadge.setBackgroundTintList(ColorStateList.valueOf(light));
        binding.tvSeeAllChallenges.setTextColor(primary);

        binding.cardStat1.setCardBackgroundColor(softBg);
        binding.cardStat2.setCardBackgroundColor(softBg);
        binding.cardStat3.setCardBackgroundColor(softBg);
        binding.tvStat1Value.setTextColor(primary);
        binding.tvStat2Value.setTextColor(primary);
        binding.tvStat3Value.setTextColor(primary);

        binding.cardCreateChallenge.setVisibility(
                RoleGuard.canCreateChallenge(currentRole) ? View.VISIBLE : View.GONE);
        binding.cardReviewResults.setVisibility(
                RoleGuard.canReviewResults(currentRole) ? View.VISIBLE : View.GONE);
        binding.cardAdminUsers.setVisibility(
                RoleGuard.canAccessAdmin(currentRole) ? View.VISIBLE : View.GONE);

        DashboardDao.DashboardMetrics metrics = dashboardDao.getMetricsForRole(currentRole, currentUserId);
        binding.tvStat1Value.setText(metrics.stat1Value);
        binding.tvStat1Label.setText(metrics.stat1Label);
        binding.tvStat2Value.setText(metrics.stat2Value);
        binding.tvStat2Label.setText(metrics.stat2Label);
        binding.tvStat3Value.setText(metrics.stat3Value);
        binding.tvStat3Label.setText(metrics.stat3Label);

        switch (currentRole) {
            case ORGANIZER:
                binding.tvDashboardSubtitle.setText("Tableau de bord Organisateur");
                binding.tvDashboardTitle.setText("Statistiques d'organisation");
                binding.tvRecentSectionTitle.setText("Mes défis & défis récents");
                binding.cardStat1.setOnClickListener(v -> openChallengeList());
                binding.cardStat2.setOnClickListener(v -> openChallengeList());
                binding.cardStat3.setOnClickListener(v -> openChallengeList());
                break;
            case MANAGER:
                binding.tvDashboardSubtitle.setText("Tableau de bord Gestionnaire");
                binding.tvDashboardTitle.setText("Suivi des validations");
                binding.tvRecentSectionTitle.setText("Défis actifs");
                binding.cardStat1.setOnClickListener(v -> openResultsReviewTab(0));
                binding.cardStat2.setOnClickListener(v -> openResultsReviewTab(1));
                binding.cardStat3.setOnClickListener(v -> openResultsReviewTab(2));
                break;
            case ADMIN:
                binding.tvDashboardSubtitle.setText("Tableau de bord Responsable");
                binding.tvDashboardTitle.setText("Vue globale plateforme");
                binding.tvRecentSectionTitle.setText("Tous les défis récents");
                View.OnClickListener goAdmin = v -> {
                    Intent intent = new Intent(this, AdminUsersActivity.class);
                    intent.putExtra(Constants.EXTRA_USER_ROLE, currentRole.getCode());
                    startActivity(intent);
                };
                binding.cardStat1.setOnClickListener(goAdmin);
                binding.cardStat2.setOnClickListener(v -> openChallengeList());
                binding.cardStat3.setOnClickListener(goAdmin);
                break;
            case STUDENT:
            default:
                binding.tvDashboardSubtitle.setText("Tableau de bord Étudiant");
                binding.tvDashboardTitle.setText("Mes performances");
                binding.tvRecentSectionTitle.setText("Défis récents");
                binding.cardStat1.setOnClickListener(v -> openChallengeList());
                binding.cardStat2.setOnClickListener(v -> {
                    Intent intent = new Intent(this, ProfileActivity.class);
                    intent.putExtra(Constants.EXTRA_USER_ID, currentUserId);
                    startActivity(intent);
                });
                binding.cardStat3.setOnClickListener(v ->
                        startActivity(new Intent(this, RankingActivity.class)));
                break;
        }
    }
}

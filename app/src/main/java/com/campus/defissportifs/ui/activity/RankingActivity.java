package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.campus.defissportifs.R;
import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.data.RankingDao;
import com.campus.defissportifs.databinding.ActivityRankingBinding;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.RankingEntry;
import com.campus.defissportifs.ui.adapter.RankingAdapter;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.SessionManager;

import java.util.List;

public class RankingActivity extends AppCompatActivity {

    private ActivityRankingBinding binding;
    private SessionManager sessionManager;
    private ChallengeDao challengeDao;
    private RankingDao rankingDao;

    private long challengeId = -1L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        binding = ActivityRankingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        challengeDao = new ChallengeDao(this);
        rankingDao = new RankingDao(this);

        challengeId = getIntent().getLongExtra(Constants.EXTRA_CHALLENGE_ID, -1L);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.rvRanking.setLayoutManager(new LinearLayoutManager(this));
        loadRanking();
    }

    private void loadRanking() {
        boolean isChallengeMode = challengeId > 0;
        List<RankingEntry> entries;

        if (isChallengeMode) {
            Challenge ch = challengeDao.getById(challengeId);
            if (ch != null) {
                binding.tvRankingTitle.setText("Classement — " + ch.getTitle());
                binding.tvRankingSubtitle.setText(ch.getSport() + " • " + ch.getRankingRuleLabel());
            } else {
                binding.tvRankingTitle.setText("Classement du défi");
                binding.tvRankingSubtitle.setText("Résultats validés");
            }
            binding.btnSwitchGeneral.setVisibility(View.VISIBLE);
            binding.btnSwitchGeneral.setOnClickListener(v -> {
                Intent intent = new Intent(this, RankingActivity.class);
                startActivity(intent);
                finish();
            });
            entries = rankingDao.getChallengeRanking(challengeId);
        } else {
            binding.tvRankingTitle.setText("Classement général");
            binding.tvRankingSubtitle.setText(getString(R.string.ranking_general_subtitle)
                    + " (1er=10 pts, 2e=7 pts, 3e=5 pts, validé=2 pts)");
            binding.btnSwitchGeneral.setVisibility(View.GONE);
            entries = rankingDao.getGeneralRanking();
        }

        RankingAdapter adapter = new RankingAdapter(!isChallengeMode);
        binding.rvRanking.setAdapter(adapter);
        adapter.submitList(entries);
        binding.tvEmptyRanking.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
    }
}

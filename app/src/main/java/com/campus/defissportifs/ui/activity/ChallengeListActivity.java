package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.campus.defissportifs.R;
import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.databinding.ActivityChallengeListBinding;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.RoleGuard;
import com.campus.defissportifs.util.SessionManager;

/**
 * F4 - Consultation des défis : ListView + SimpleCursorAdapter avec recherche, filtre par sport et statut.
 */
public class ChallengeListActivity extends AppCompatActivity {

    private ActivityChallengeListBinding binding;
    private ChallengeDao challengeDao;
    private SessionManager sessionManager;
    private SimpleCursorAdapter adapter;
    private Role currentRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        binding = ActivityChallengeListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        challengeDao = new ChallengeDao(this);
        String roleExtra = getIntent().getStringExtra(Constants.EXTRA_USER_ROLE);
        currentRole = roleExtra != null ? Role.fromCode(roleExtra) : sessionManager.getUserRole();

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        if (RoleGuard.canCreateChallenge(currentRole)) {
            binding.fabCreateChallenge.setVisibility(View.VISIBLE);
            binding.fabCreateChallenge.setOnClickListener(v -> {
                Intent intent = new Intent(this, ChallengeFormActivity.class);
                intent.putExtra(Constants.EXTRA_ORGANIZER_ID, sessionManager.getUserId());
                startActivity(intent);
            });
        }

        setupListAdapter();
        setupFilters();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyFilters();
    }

    private void setupListAdapter() {
        String[] from = {"sport", "title", "objective_label", "start_date", "max_participants", "status"};
        int[] to = {
                R.id.tvSportBadge,
                R.id.tvChallengeTitle,
                R.id.tvChallengeObjective,
                R.id.tvChallengeDates,
                R.id.tvChallengePlaces,
                R.id.tvStatusBadge
        };

        adapter = new SimpleCursorAdapter(this, R.layout.item_challenge_card, null, from, to, 0);
        adapter.setViewBinder((view, cursor, columnIndex) -> {
            int id = view.getId();
            if (id == R.id.tvChallengeObjective) {
                String label = cursor.getString(columnIndex);
                String unit = cursor.getString(cursor.getColumnIndexOrThrow("objective_unit"));
                ((TextView) view).setText("Objectif : " + label + " (" + unit + ")");
                return true;
            }
            if (id == R.id.tvChallengeDates) {
                String start = cursor.getString(columnIndex);
                String end = cursor.getString(cursor.getColumnIndexOrThrow("end_date"));
                ((TextView) view).setText(start + " → " + end);
                return true;
            }
            if (id == R.id.tvChallengePlaces) {
                int max = cursor.getInt(columnIndex);
                int count = cursor.getInt(cursor.getColumnIndexOrThrow("participant_count"));
                ((TextView) view).setText(count + " / " + max + " inscrits");
                return true;
            }
            if (id == R.id.tvStatusBadge) {
                String status = cursor.getString(columnIndex);
                boolean hidden = cursor.getInt(cursor.getColumnIndexOrThrow("is_moderated_hidden")) == 1;
                TextView badge = (TextView) view;
                badge.setText(getStatusLabel(status, hidden));

                int textColor;
                int bgColor;
                if (hidden || Challenge.STATUS_CANCELLED.equals(status)) {
                    textColor = ContextCompat.getColor(this, R.color.status_danger);
                    bgColor = ContextCompat.getColor(this, R.color.status_danger_bg);
                } else if (Challenge.STATUS_PUBLISHED.equals(status)) {
                    textColor = ContextCompat.getColor(this, R.color.status_success);
                    bgColor = ContextCompat.getColor(this, R.color.status_success_bg);
                } else if (Challenge.STATUS_FINISHED.equals(status)) {
                    textColor = ContextCompat.getColor(this, R.color.status_info);
                    bgColor = ContextCompat.getColor(this, R.color.status_info_bg);
                } else {
                    textColor = ContextCompat.getColor(this, R.color.status_warning);
                    bgColor = ContextCompat.getColor(this, R.color.status_warning_bg);
                }
                badge.setTextColor(textColor);
                badge.setBackgroundTintList(ColorStateList.valueOf(bgColor));
                return true;
            }
            return false;
        });

        binding.lvChallenges.setAdapter(adapter);
        binding.lvChallenges.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, ChallengeDetailActivity.class);
            intent.putExtra(Constants.EXTRA_CHALLENGE_ID, id);
            startActivity(intent);
        });
    }

    private String getStatusLabel(String status, boolean hidden) {
        if (hidden) return "Masqué";
        if (Challenge.STATUS_PUBLISHED.equals(status)) return "Publié";
        if (Challenge.STATUS_DRAFT.equals(status)) return "Brouillon";
        if (Challenge.STATUS_CANCELLED.equals(status)) return "Annulé";
        if (Challenge.STATUS_FINISHED.equals(status)) return "Terminé";
        return status;
    }

    private void setupFilters() {
        ArrayAdapter<CharSequence> sportAdapter = ArrayAdapter.createFromResource(
                this, R.array.sports_options, android.R.layout.simple_spinner_item);
        sportAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerSportFilter.setAdapter(sportAdapter);

        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(
                this, R.array.challenge_status_filters, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerStatusFilter.setAdapter(statusAdapter);

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        binding.spinnerSportFilter.setOnItemSelectedListener(filterListener);
        binding.spinnerStatusFilter.setOnItemSelectedListener(filterListener);

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void applyFilters() {
        String query = binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "";
        String sport = binding.spinnerSportFilter.getSelectedItem() != null
                ? binding.spinnerSportFilter.getSelectedItem().toString() : "Tous les sports";
        String status = binding.spinnerStatusFilter.getSelectedItem() != null
                ? binding.spinnerStatusFilter.getSelectedItem().toString() : "Tous les statuts";

        Cursor cursor = challengeDao.searchChallengesCursor(
                currentRole, sessionManager.getUserId(), query, sport, status);
        adapter.changeCursor(cursor);
        boolean isEmpty = cursor.getCount() == 0;
        binding.tvEmptyChallenges.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.lvChallenges.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) {
            adapter.changeCursor(null);
        }
        super.onDestroy();
    }
}

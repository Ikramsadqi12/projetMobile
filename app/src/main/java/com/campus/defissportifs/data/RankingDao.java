package com.campus.defissportifs.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.RankingEntry;
import com.campus.defissportifs.model.ResultSubmission;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class RankingDao {
    private final AppDatabaseHelper dbHelper;
    private final ChallengeDao challengeDao;

    public RankingDao(Context context) {
        this.dbHelper = AppDatabaseHelper.getInstance(context);
        this.challengeDao = new ChallengeDao(context);
    }

    public List<RankingEntry> getChallengeRanking(long challengeId) {
        List<RankingEntry> entries = new ArrayList<>();
        Challenge challenge = challengeDao.getById(challengeId);
        if (challenge == null) return entries;

        boolean lowestWins = Challenge.RULE_LOWEST_WINS.equals(challenge.getRankingRule());
        String aggFunc = lowestWins ? "MIN(r.validated_score)" : "MAX(r.validated_score)";
        String orderDir = lowestWins ? "ASC" : "DESC";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT u.id AS user_id, (u.first_name || ' ' || u.last_name) AS full_name, "
                + "u.institution, u.major, " + aggFunc + " AS best_score "
                + "FROM " + AppDatabaseHelper.TABLE_RESULTS + " r "
                + "JOIN " + AppDatabaseHelper.TABLE_USERS + " u ON r.student_id = u.id "
                + "WHERE r.challenge_id = ? AND r.review_status = ? AND r.validated_score IS NOT NULL "
                + "GROUP BY u.id "
                + "ORDER BY best_score " + orderDir + ", MIN(r.validated_at) ASC";

        try (Cursor c = db.rawQuery(sql, new String[]{
                String.valueOf(challengeId), ResultSubmission.REVIEW_VALIDATED})) {
            int rank = 1;
            while (c.moveToNext()) {
                RankingEntry entry = new RankingEntry();
                entry.setRank(rank++);
                entry.setUserId(c.getLong(c.getColumnIndexOrThrow("user_id")));
                entry.setFullName(c.getString(c.getColumnIndexOrThrow("full_name")));
                entry.setInstitution(c.getString(c.getColumnIndexOrThrow("institution")));
                entry.setMajor(c.getString(c.getColumnIndexOrThrow("major")));
                entry.setScoreOrPoints(c.getDouble(c.getColumnIndexOrThrow("best_score")));
                entry.setUnit(challenge.getObjectiveUnit());
                entry.setValidatedChallengesCount(1);
                entries.add(entry);
            }
        }
        return entries;
    }


    public List<RankingEntry> getGeneralRanking() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Long> challengeIds = new ArrayList<>();
        String sql = "SELECT DISTINCT c.id FROM " + AppDatabaseHelper.TABLE_CHALLENGES + " c "
                + "JOIN " + AppDatabaseHelper.TABLE_RESULTS + " r ON r.challenge_id = c.id "
                + "WHERE c.is_moderated_hidden = 0 AND r.review_status = ?";
        try (Cursor c = db.rawQuery(sql, new String[]{ResultSubmission.REVIEW_VALIDATED})) {
            while (c.moveToNext()) {
                challengeIds.add(c.getLong(0));
            }
        }

        Map<Long, RankingEntry> aggregated = new HashMap<>();
        for (long challengeId : challengeIds) {
            List<RankingEntry> challengeRank = getChallengeRanking(challengeId);
            for (RankingEntry row : challengeRank) {
                int pts;
                if (row.getRank() == 1) pts = 10;
                else if (row.getRank() == 2) pts = 7;
                else if (row.getRank() == 3) pts = 5;
                else pts = 2;

                RankingEntry agg = aggregated.get(row.getUserId());
                if (agg == null) {
                    agg = new RankingEntry();
                    agg.setUserId(row.getUserId());
                    agg.setFullName(row.getFullName());
                    agg.setInstitution(row.getInstitution());
                    agg.setMajor(row.getMajor());
                    agg.setUnit("pts");
                    agg.setScoreOrPoints(0);
                    agg.setValidatedChallengesCount(0);
                    aggregated.put(row.getUserId(), agg);
                }
                agg.setScoreOrPoints(agg.getScoreOrPoints() + pts);
                agg.setValidatedChallengesCount(agg.getValidatedChallengesCount() + 1);
            }
        }

        List<RankingEntry> result = new ArrayList<>(aggregated.values());
        Collections.sort(result, (a, b) -> {
            int cmp = Double.compare(b.getScoreOrPoints(), a.getScoreOrPoints());
            if (cmp != 0) return cmp;
            return Integer.compare(b.getValidatedChallengesCount(), a.getValidatedChallengesCount());
        });
        for (int i = 0; i < result.size(); i++) {
            result.get(i).setRank(i + 1);
        }
        return result;
    }
}

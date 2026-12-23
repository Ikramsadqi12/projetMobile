package com.campus.defissportifs.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.Participation;
import com.campus.defissportifs.model.RankingEntry;
import com.campus.defissportifs.model.Report;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.model.Role;

import java.util.List;

/**
 * Requêtes SQLite pour alimenter le tableau de bord personnalisé selon le rôle.
 */
public class DashboardDao {

    public static class DashboardMetrics {
        public String stat1Value;
        public String stat1Label;
        public String stat2Value;
        public String stat2Label;
        public String stat3Value;
        public String stat3Label;
    }

    private final AppDatabaseHelper dbHelper;
    private final RankingDao rankingDao;

    public DashboardDao(Context context) {
        this.dbHelper = AppDatabaseHelper.getInstance(context);
        this.rankingDao = new RankingDao(context);
    }

    public DashboardMetrics getMetricsForRole(Role role, long userId) {
        DashboardMetrics m = new DashboardMetrics();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        if (role == Role.ORGANIZER) {
            int created = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_CHALLENGES
                            + " WHERE organizer_id = ?",
                    new String[]{String.valueOf(userId)});
            int published = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_CHALLENGES
                            + " WHERE organizer_id = ? AND status = ?",
                    new String[]{String.valueOf(userId), Challenge.STATUS_PUBLISHED});
            int pendingEnrollments = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_PARTICIPATIONS + " p "
                            + "JOIN " + AppDatabaseHelper.TABLE_CHALLENGES + " c ON p.challenge_id = c.id "
                            + "WHERE c.organizer_id = ? AND p.status = ?",
                    new String[]{String.valueOf(userId), Participation.STATUS_PENDING});

            m.stat1Value = String.valueOf(created);
            m.stat1Label = "Défis créés";
            m.stat2Value = String.valueOf(published);
            m.stat2Label = "Publiés";
            m.stat3Value = String.valueOf(pendingEnrollments);
            m.stat3Label = "À confirmer";
        } else if (role == Role.MANAGER) {
            int pending = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_RESULTS + " WHERE review_status = ?",
                    new String[]{ResultSubmission.REVIEW_PENDING});
            int validated = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_RESULTS + " WHERE review_status = ?",
                    new String[]{ResultSubmission.REVIEW_VALIDATED});
            int rejected = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_RESULTS + " WHERE review_status = ?",
                    new String[]{ResultSubmission.REVIEW_REJECTED});

            m.stat1Value = String.valueOf(pending);
            m.stat1Label = "À vérifier";
            m.stat2Value = String.valueOf(validated);
            m.stat2Label = "Validés";
            m.stat3Value = String.valueOf(rejected);
            m.stat3Label = "Rejetés";
        } else if (role == Role.ADMIN) {
            int users = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_USERS, null);
            int challenges = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_CHALLENGES, null);
            int openReports = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_REPORTS + " WHERE status = ?",
                    new String[]{Report.STATUS_OPEN});

            m.stat1Value = String.valueOf(users);
            m.stat1Label = "Utilisateurs";
            m.stat2Value = String.valueOf(challenges);
            m.stat2Label = "Défis";
            m.stat3Value = String.valueOf(openReports);
            m.stat3Label = "Signalements";
        } else {
            int participations = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_PARTICIPATIONS
                            + " WHERE user_id = ? AND status != ?",
                    new String[]{String.valueOf(userId), Participation.STATUS_CANCELLED});
            int validatedResults = queryInt(db,
                    "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_RESULTS
                            + " WHERE student_id = ? AND review_status = ?",
                    new String[]{String.valueOf(userId), ResultSubmission.REVIEW_VALIDATED});
            int points = 0;
            List<RankingEntry> general = rankingDao.getGeneralRanking();
            for (RankingEntry entry : general) {
                if (entry.getUserId() == userId) {
                    points = (int) Math.round(entry.getScoreOrPoints());
                    break;
                }
            }

            m.stat1Value = String.valueOf(participations);
            m.stat1Label = "Inscriptions";
            m.stat2Value = String.valueOf(validatedResults);
            m.stat2Label = "Validés";
            m.stat3Value = points + " pts";
            m.stat3Label = "Classement";
        }
        return m;
    }

    private int queryInt(SQLiteDatabase db, String sql, String[] args) {
        try (Cursor c = db.rawQuery(sql, args)) {
            if (c.moveToFirst()) return c.getInt(0);
        }
        return 0;
    }
}

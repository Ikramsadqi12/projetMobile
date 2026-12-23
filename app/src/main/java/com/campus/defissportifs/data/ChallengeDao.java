package com.campus.defissportifs.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.Participation;
import com.campus.defissportifs.model.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class ChallengeDao {
    private final AppDatabaseHelper dbHelper;

    private static final String BASE_SELECT = "SELECT c.id AS _id, c.*, "
            + "(u.first_name || ' ' || u.last_name) AS organizer_name, "
            + "(SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_PARTICIPATIONS + " p "
            + " WHERE p.challenge_id = c.id AND p.status IN ('"
            + Participation.STATUS_PENDING + "','" + Participation.STATUS_CONFIRMED + "','" + Participation.STATUS_FINISHED + "')) AS participant_count "
            + "FROM " + AppDatabaseHelper.TABLE_CHALLENGES + " c "
            + "LEFT JOIN " + AppDatabaseHelper.TABLE_USERS + " u ON c.organizer_id = u.id ";

    public ChallengeDao(Context context) {
        this.dbHelper = AppDatabaseHelper.getInstance(context);
    }

    public long insert(Challenge challenge) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = toContentValues(challenge);
        cv.put("created_at", System.currentTimeMillis());
        return db.insert(AppDatabaseHelper.TABLE_CHALLENGES, null, cv);
    }

    public boolean update(Challenge challenge) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = toContentValues(challenge);
        return db.update(AppDatabaseHelper.TABLE_CHALLENGES, cv,
                "id = ?", new String[]{String.valueOf(challenge.getId())}) > 0;
    }

    public boolean updateStatus(long challengeId, String newStatus) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", newStatus);
        return db.update(AppDatabaseHelper.TABLE_CHALLENGES, cv,
                "id = ?", new String[]{String.valueOf(challengeId)}) > 0;
    }

    public boolean setModeratedHidden(long challengeId, boolean hidden) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_moderated_hidden", hidden ? 1 : 0);
        return db.update(AppDatabaseHelper.TABLE_CHALLENGES, cv,
                "id = ?", new String[]{String.valueOf(challengeId)}) > 0;
    }

    public boolean deleteChallenge(long challengeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(AppDatabaseHelper.TABLE_REPORTS,
                "target_type = 'CHALLENGE' AND target_id = ?",
                new String[]{String.valueOf(challengeId)});
        return db.delete(AppDatabaseHelper.TABLE_CHALLENGES,
                "id = ?", new String[]{String.valueOf(challengeId)}) > 0;
    }

    public Challenge getById(long challengeId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(BASE_SELECT + " WHERE c.id = ?",
                new String[]{String.valueOf(challengeId)})) {
            if (c.moveToFirst()) {
                return mapCursor(c);
            }
        }
        return null;
    }

    public List<Challenge> listRecent(Role role, long userId, int limit) {
        List<Challenge> all = searchChallenges(role, userId, "", null, null);
        if (all.size() > limit) {
            return new ArrayList<>(all.subList(0, limit));
        }
        return all;
    }

    /**
     * Retourne un Cursor avec l'alias _id requis par SimpleCursorAdapter.
     */
    public Cursor searchChallengesCursor(Role role, long userId, String query,
                                         String sportFilter, String statusFilter) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        // Visibilité selon le rôle
        if (role == Role.ADMIN) {
            // Le responsable voit tous les défis pour modération
        } else if (role == Role.ORGANIZER) {
            // L'organisateur voit les défis non masqués publiés/terminés/annulés, plus ses propres brouillons
            sql.append(" AND c.is_moderated_hidden = 0 AND (c.status != ? OR c.organizer_id = ?)");
            args.add(Challenge.STATUS_DRAFT);
            args.add(String.valueOf(userId));
        } else {
            // Étudiant / Gestionnaire ne voient pas les brouillons ni les défis masqués par modération
            sql.append(" AND c.is_moderated_hidden = 0 AND c.status != ?");
            args.add(Challenge.STATUS_DRAFT);
        }

        if (query != null && !query.trim().isEmpty()) {
            String like = "%" + query.trim().toLowerCase(Locale.US) + "%";
            sql.append(" AND (LOWER(c.title) LIKE ? OR LOWER(c.sport) LIKE ? OR LOWER(c.location) LIKE ? OR LOWER(c.description) LIKE ?)");
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
        }

        if (sportFilter != null && !sportFilter.isEmpty() && !"Tous les sports".equals(sportFilter)) {
            sql.append(" AND c.sport = ?");
            args.add(sportFilter);
        }

        if (statusFilter != null && !statusFilter.isEmpty() && !"Tous les statuts".equals(statusFilter)) {
            sql.append(" AND c.status = ?");
            args.add(mapStatusLabelToCode(statusFilter));
        }

        sql.append(" ORDER BY c.created_at DESC");
        return db.rawQuery(sql.toString(), args.toArray(new String[0]));
    }

    public List<Challenge> searchChallenges(Role role, long userId, String query,
                                            String sportFilter, String statusFilter) {
        List<Challenge> list = new ArrayList<>();
        try (Cursor c = searchChallengesCursor(role, userId, query, sportFilter, statusFilter)) {
            while (c.moveToNext()) {
                list.add(mapCursor(c));
            }
        }
        return list;
    }

    private String mapStatusLabelToCode(String label) {
        if ("Publié".equalsIgnoreCase(label)) return Challenge.STATUS_PUBLISHED;
        if ("Brouillon".equalsIgnoreCase(label)) return Challenge.STATUS_DRAFT;
        if ("Terminé".equalsIgnoreCase(label)) return Challenge.STATUS_FINISHED;
        if ("Annulé".equalsIgnoreCase(label)) return Challenge.STATUS_CANCELLED;
        return label;
    }

    private ContentValues toContentValues(Challenge challenge) {
        ContentValues cv = new ContentValues();
        cv.put("organizer_id", challenge.getOrganizerId());
        cv.put("title", challenge.getTitle().trim());
        cv.put("description", challenge.getDescription().trim());
        cv.put("sport", challenge.getSport().trim());
        cv.put("objective_label", challenge.getObjectiveLabel().trim());
        cv.put("objective_unit", challenge.getObjectiveUnit().trim());
        cv.put("ranking_rule", challenge.getRankingRule());
        cv.put("start_date", challenge.getStartDate().trim());
        cv.put("end_date", challenge.getEndDate().trim());
        cv.put("location", challenge.getLocation().trim());
        cv.put("max_participants", challenge.getMaxParticipants());
        cv.put("rules", challenge.getRules().trim());
        cv.put("status", challenge.getStatus());
        cv.put("is_moderated_hidden", challenge.isModeratedHidden() ? 1 : 0);
        return cv;
    }

    private Challenge mapCursor(Cursor c) {
        Challenge ch = new Challenge();
        ch.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        ch.setOrganizerId(c.getLong(c.getColumnIndexOrThrow("organizer_id")));
        ch.setOrganizerName(c.getString(c.getColumnIndexOrThrow("organizer_name")));
        ch.setTitle(c.getString(c.getColumnIndexOrThrow("title")));
        ch.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
        ch.setSport(c.getString(c.getColumnIndexOrThrow("sport")));
        ch.setObjectiveLabel(c.getString(c.getColumnIndexOrThrow("objective_label")));
        ch.setObjectiveUnit(c.getString(c.getColumnIndexOrThrow("objective_unit")));
        ch.setRankingRule(c.getString(c.getColumnIndexOrThrow("ranking_rule")));
        ch.setStartDate(c.getString(c.getColumnIndexOrThrow("start_date")));
        ch.setEndDate(c.getString(c.getColumnIndexOrThrow("end_date")));
        ch.setLocation(c.getString(c.getColumnIndexOrThrow("location")));
        ch.setMaxParticipants(c.getInt(c.getColumnIndexOrThrow("max_participants")));
        ch.setCurrentParticipants(c.getInt(c.getColumnIndexOrThrow("participant_count")));
        ch.setRules(c.getString(c.getColumnIndexOrThrow("rules")));
        ch.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        ch.setModeratedHidden(c.getInt(c.getColumnIndexOrThrow("is_moderated_hidden")) == 1);
        ch.setCreatedAt(c.getLong(c.getColumnIndexOrThrow("created_at")));
        return ch;
    }
}

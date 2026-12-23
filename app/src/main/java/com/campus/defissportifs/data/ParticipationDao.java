package com.campus.defissportifs.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.campus.defissportifs.model.Participation;

import java.util.ArrayList;
import java.util.List;


public class ParticipationDao {
    private final AppDatabaseHelper dbHelper;

    public ParticipationDao(Context context) {
        this.dbHelper = AppDatabaseHelper.getInstance(context);
    }

    public Participation getByChallengeAndUser(long challengeId, long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT p.*, (u.first_name || ' ' || u.last_name) AS student_name, "
                + "u.email AS student_email, u.institution AS student_institution, u.major AS student_major, "
                + "c.title AS challenge_title, c.sport AS challenge_sport, c.end_date AS challenge_end_date "
                + "FROM " + AppDatabaseHelper.TABLE_PARTICIPATIONS + " p "
                + "JOIN " + AppDatabaseHelper.TABLE_USERS + " u ON p.user_id = u.id "
                + "JOIN " + AppDatabaseHelper.TABLE_CHALLENGES + " c ON p.challenge_id = c.id "
                + "WHERE p.challenge_id = ? AND p.user_id = ?";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(challengeId), String.valueOf(userId)})) {
            if (c.moveToFirst()) {
                return mapCursor(c);
            }
        }
        return null;
    }

    public boolean joinOrRejoin(long challengeId, long userId) {
        Participation existing = getByChallengeAndUser(challengeId, userId);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (existing != null) {
            if (!Participation.STATUS_CANCELLED.equals(existing.getStatus())) {
                return false;
            }
            ContentValues cv = new ContentValues();
            cv.put("status", Participation.STATUS_PENDING);
            cv.put("joined_at", System.currentTimeMillis());
            return db.update(AppDatabaseHelper.TABLE_PARTICIPATIONS, cv,
                    "id = ?", new String[]{String.valueOf(existing.getId())}) > 0;
        }
        ContentValues cv = new ContentValues();
        cv.put("challenge_id", challengeId);
        cv.put("user_id", userId);
        cv.put("status", Participation.STATUS_PENDING);
        cv.put("joined_at", System.currentTimeMillis());
        return db.insert(AppDatabaseHelper.TABLE_PARTICIPATIONS, null, cv) > 0;
    }

    public boolean updateStatus(long challengeId, long userId, String newStatus) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", newStatus);
        return db.update(AppDatabaseHelper.TABLE_PARTICIPATIONS, cv,
                "challenge_id = ? AND user_id = ?",
                new String[]{String.valueOf(challengeId), String.valueOf(userId)}) > 0;
    }

    public boolean markAllConfirmedAsFinished(long challengeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", Participation.STATUS_FINISHED);
        return db.update(AppDatabaseHelper.TABLE_PARTICIPATIONS, cv,
                "challenge_id = ? AND status = ?",
                new String[]{String.valueOf(challengeId), Participation.STATUS_CONFIRMED}) > 0;
    }

    public List<Participation> listByChallenge(long challengeId) {
        List<Participation> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT p.*, (u.first_name || ' ' || u.last_name) AS student_name, "
                + "u.email AS student_email, u.institution AS student_institution, u.major AS student_major, "
                + "c.title AS challenge_title, c.sport AS challenge_sport, c.end_date AS challenge_end_date "
                + "FROM " + AppDatabaseHelper.TABLE_PARTICIPATIONS + " p "
                + "JOIN " + AppDatabaseHelper.TABLE_USERS + " u ON p.user_id = u.id "
                + "JOIN " + AppDatabaseHelper.TABLE_CHALLENGES + " c ON p.challenge_id = c.id "
                + "WHERE p.challenge_id = ? "
                + "ORDER BY CASE p.status "
                + "WHEN 'PENDING' THEN 1 WHEN 'CONFIRMED' THEN 2 WHEN 'FINISHED' THEN 3 ELSE 4 END, p.joined_at DESC";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(challengeId)})) {
            while (c.moveToNext()) {
                list.add(mapCursor(c));
            }
        }
        return list;
    }

    public List<Long> listActiveParticipantUserIds(long challengeId) {
        List<Long> ids = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT user_id FROM " + AppDatabaseHelper.TABLE_PARTICIPATIONS
                + " WHERE challenge_id = ? AND status != ?";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(challengeId), Participation.STATUS_CANCELLED})) {
            while (c.moveToNext()) {
                ids.add(c.getLong(0));
            }
        }
        return ids;
    }

    public List<Participation> listHistoryByUser(long userId) {
        List<Participation> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT p.*, (u.first_name || ' ' || u.last_name) AS student_name, "
                + "u.email AS student_email, u.institution AS student_institution, u.major AS student_major, "
                + "c.title AS challenge_title, c.sport AS challenge_sport, c.end_date AS challenge_end_date "
                + "FROM " + AppDatabaseHelper.TABLE_PARTICIPATIONS + " p "
                + "JOIN " + AppDatabaseHelper.TABLE_USERS + " u ON p.user_id = u.id "
                + "JOIN " + AppDatabaseHelper.TABLE_CHALLENGES + " c ON p.challenge_id = c.id "
                + "WHERE p.user_id = ? "
                + "ORDER BY p.joined_at DESC";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                list.add(mapCursor(c));
            }
        }
        return list;
    }

    private Participation mapCursor(Cursor c) {
        Participation p = new Participation();
        p.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        p.setChallengeId(c.getLong(c.getColumnIndexOrThrow("challenge_id")));
        p.setUserId(c.getLong(c.getColumnIndexOrThrow("user_id")));
        p.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        p.setJoinedAt(c.getLong(c.getColumnIndexOrThrow("joined_at")));
        p.setStudentName(c.getString(c.getColumnIndexOrThrow("student_name")));
        p.setStudentEmail(c.getString(c.getColumnIndexOrThrow("student_email")));
        p.setStudentInstitution(c.getString(c.getColumnIndexOrThrow("student_institution")));
        p.setStudentMajor(c.getString(c.getColumnIndexOrThrow("student_major")));
        p.setChallengeTitle(c.getString(c.getColumnIndexOrThrow("challenge_title")));
        p.setChallengeSport(c.getString(c.getColumnIndexOrThrow("challenge_sport")));
        p.setChallengeEndDate(c.getString(c.getColumnIndexOrThrow("challenge_end_date")));
        return p;
    }
}

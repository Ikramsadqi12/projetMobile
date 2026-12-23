package com.campus.defissportifs.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.campus.defissportifs.model.ResultSubmission;

import java.util.ArrayList;
import java.util.List;


public class ResultDao {
    private final AppDatabaseHelper dbHelper;

    private static final String BASE_SELECT = "SELECT r.*, "
            + "(u.first_name || ' ' || u.last_name) AS student_name, "
            + "u.institution AS student_institution, "
            + "c.title AS challenge_title, c.objective_unit AS challenge_unit "
            + "FROM " + AppDatabaseHelper.TABLE_RESULTS + " r "
            + "JOIN " + AppDatabaseHelper.TABLE_USERS + " u ON r.student_id = u.id "
            + "JOIN " + AppDatabaseHelper.TABLE_CHALLENGES + " c ON r.challenge_id = c.id ";

    public ResultDao(Context context) {
        this.dbHelper = AppDatabaseHelper.getInstance(context);
    }

    public long submitResult(long challengeId, long studentId, double score,
                             String proofLink, String proofImageUri, String comment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("challenge_id", challengeId);
        cv.put("student_id", studentId);
        cv.put("submitted_score", score);
        cv.put("proof_link", proofLink != null && !proofLink.trim().isEmpty() ? proofLink.trim() : null);
        cv.put("proof_image_uri", proofImageUri);
        cv.put("comment", comment != null && !comment.trim().isEmpty() ? comment.trim() : null);
        cv.put("review_status", ResultSubmission.REVIEW_PENDING);
        cv.put("submitted_at", System.currentTimeMillis());
        return db.insert(AppDatabaseHelper.TABLE_RESULTS, null, cv);
    }

    public ResultSubmission getLatestForChallengeAndStudent(long challengeId, long studentId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = BASE_SELECT + " WHERE r.challenge_id = ? AND r.student_id = ? "
                + "ORDER BY r.submitted_at DESC LIMIT 1";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(challengeId), String.valueOf(studentId)})) {
            if (c.moveToFirst()) {
                return mapCursor(c);
            }
        }
        return null;
    }

    public List<ResultSubmission> listPending(long challengeId) {
        return listByStatus(challengeId, ResultSubmission.REVIEW_PENDING);
    }

    public List<ResultSubmission> listByStatus(long challengeId, String reviewStatus) {
        List<ResultSubmission> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String orderBy = ResultSubmission.REVIEW_PENDING.equals(reviewStatus)
                ? "ORDER BY r.submitted_at ASC"
                : "ORDER BY COALESCE(r.validated_at, r.submitted_at) DESC";
        String sql;
        String[] args;
        if (challengeId > 0) {
            sql = BASE_SELECT + " WHERE r.challenge_id = ? AND r.review_status = ? " + orderBy;
            args = new String[]{String.valueOf(challengeId), reviewStatus};
        } else {
            sql = BASE_SELECT + " WHERE r.review_status = ? " + orderBy;
            args = new String[]{reviewStatus};
        }
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                list.add(mapCursor(c));
            }
        }
        return list;
    }

    public List<ResultSubmission> listByStudent(long studentId) {
        List<ResultSubmission> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = BASE_SELECT + " WHERE r.student_id = ? ORDER BY r.submitted_at DESC";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(studentId)})) {
            while (c.moveToNext()) {
                list.add(mapCursor(c));
            }
        }
        return list;
    }

    public boolean validateResult(long resultId, double validatedScore, long reviewerId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("review_status", ResultSubmission.REVIEW_VALIDATED);
        cv.put("validated_score", validatedScore);
        cv.put("rejection_reason", (String) null);
        cv.put("reviewer_id", reviewerId);
        cv.put("validated_at", System.currentTimeMillis());
        return db.update(AppDatabaseHelper.TABLE_RESULTS, cv,
                "id = ?", new String[]{String.valueOf(resultId)}) > 0;
    }

    public boolean rejectResult(long resultId, String reason, long reviewerId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("review_status", ResultSubmission.REVIEW_REJECTED);
        cv.put("rejection_reason", reason.trim());
        cv.put("validated_score", (Double) null);
        cv.put("reviewer_id", reviewerId);
        cv.put("validated_at", System.currentTimeMillis());
        return db.update(AppDatabaseHelper.TABLE_RESULTS, cv,
                "id = ?", new String[]{String.valueOf(resultId)}) > 0;
    }

    private ResultSubmission mapCursor(Cursor c) {
        ResultSubmission r = new ResultSubmission();
        r.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        r.setChallengeId(c.getLong(c.getColumnIndexOrThrow("challenge_id")));
        r.setStudentId(c.getLong(c.getColumnIndexOrThrow("student_id")));
        r.setSubmittedScore(c.getDouble(c.getColumnIndexOrThrow("submitted_score")));
        r.setProofLink(c.getString(c.getColumnIndexOrThrow("proof_link")));
        r.setProofImageUri(c.getString(c.getColumnIndexOrThrow("proof_image_uri")));
        r.setComment(c.getString(c.getColumnIndexOrThrow("comment")));
        r.setReviewStatus(c.getString(c.getColumnIndexOrThrow("review_status")));
        r.setRejectionReason(c.getString(c.getColumnIndexOrThrow("rejection_reason")));

        int valIdx = c.getColumnIndexOrThrow("validated_score");
        if (!c.isNull(valIdx)) r.setValidatedScore(c.getDouble(valIdx));

        int revIdx = c.getColumnIndexOrThrow("reviewer_id");
        if (!c.isNull(revIdx)) r.setReviewerId(c.getLong(revIdx));

        r.setSubmittedAt(c.getLong(c.getColumnIndexOrThrow("submitted_at")));
        int valAtIdx = c.getColumnIndexOrThrow("validated_at");
        if (!c.isNull(valAtIdx)) r.setValidatedAt(c.getLong(valAtIdx));

        r.setStudentName(c.getString(c.getColumnIndexOrThrow("student_name")));
        r.setStudentInstitution(c.getString(c.getColumnIndexOrThrow("student_institution")));
        r.setChallengeTitle(c.getString(c.getColumnIndexOrThrow("challenge_title")));
        r.setChallengeUnit(c.getString(c.getColumnIndexOrThrow("challenge_unit")));
        return r;
    }
}

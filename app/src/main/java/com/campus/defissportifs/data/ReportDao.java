package com.campus.defissportifs.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.campus.defissportifs.model.AdminStats;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.Report;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.model.User;

import java.util.ArrayList;
import java.util.List;


public class ReportDao {
    private final AppDatabaseHelper dbHelper;

    public ReportDao(Context context) {
        this.dbHelper = AppDatabaseHelper.getInstance(context);
    }

    public long createReport(long reporterId, String targetType, long targetId, String reason) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("reporter_id", reporterId);
        cv.put("target_type", targetType);
        cv.put("target_id", targetId);
        cv.put("reason", reason.trim());
        cv.put("status", Report.STATUS_OPEN);
        cv.put("created_at", System.currentTimeMillis());
        return db.insert(AppDatabaseHelper.TABLE_REPORTS, null, cv);
    }

    public List<Report> listAll() {
        List<Report> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT rep.*, (u.first_name || ' ' || u.last_name) AS reporter_name, "
                + "CASE WHEN rep.target_type = 'CHALLENGE' THEN "
                + "(SELECT c.title FROM " + AppDatabaseHelper.TABLE_CHALLENGES + " c WHERE c.id = rep.target_id) "
                + "ELSE (SELECT (tu.first_name || ' ' || tu.last_name) FROM " + AppDatabaseHelper.TABLE_USERS + " tu WHERE tu.id = rep.target_id) "
                + "END AS target_label "
                + "FROM " + AppDatabaseHelper.TABLE_REPORTS + " rep "
                + "JOIN " + AppDatabaseHelper.TABLE_USERS + " u ON rep.reporter_id = u.id "
                + "ORDER BY CASE rep.status WHEN 'OPEN' THEN 1 ELSE 2 END, rep.created_at DESC";

        try (Cursor c = db.rawQuery(sql, null)) {
            while (c.moveToNext()) {
                Report r = new Report();
                r.setId(c.getLong(c.getColumnIndexOrThrow("id")));
                r.setReporterId(c.getLong(c.getColumnIndexOrThrow("reporter_id")));
                r.setReporterName(c.getString(c.getColumnIndexOrThrow("reporter_name")));
                r.setTargetType(c.getString(c.getColumnIndexOrThrow("target_type")));
                r.setTargetId(c.getLong(c.getColumnIndexOrThrow("target_id")));
                String label = c.getString(c.getColumnIndexOrThrow("target_label"));
                r.setTargetLabel(label != null ? label : ("#" + r.getTargetId()));
                r.setReason(c.getString(c.getColumnIndexOrThrow("reason")));
                r.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
                r.setCreatedAt(c.getLong(c.getColumnIndexOrThrow("created_at")));
                list.add(r);
            }
        }
        return list;
    }

    public boolean resolveReport(long reportId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", Report.STATUS_RESOLVED);
        return db.update(AppDatabaseHelper.TABLE_REPORTS, cv, "id = ?",
                new String[]{String.valueOf(reportId)}) > 0;
    }

    public AdminStats getAdminStats() {
        AdminStats s = new AdminStats();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        s.totalUsers = queryCount(db, "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_USERS);
        s.activeUsers = queryCount(db, "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_USERS
                + " WHERE status = '" + User.STATUS_ACTIVE + "'");
        s.suspendedUsers = queryCount(db, "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_USERS
                + " WHERE status = '" + User.STATUS_SUSPENDED + "'");
        s.totalChallenges = queryCount(db, "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_CHALLENGES);
        s.publishedChallenges = queryCount(db, "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_CHALLENGES
                + " WHERE status = '" + Challenge.STATUS_PUBLISHED + "' AND is_moderated_hidden = 0");
        s.totalParticipations = queryCount(db, "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_PARTICIPATIONS);
        s.pendingResults = queryCount(db, "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_RESULTS
                + " WHERE review_status = '" + ResultSubmission.REVIEW_PENDING + "'");
        s.validatedResults = queryCount(db, "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_RESULTS
                + " WHERE review_status = '" + ResultSubmission.REVIEW_VALIDATED + "'");
        s.openReports = queryCount(db, "SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_REPORTS
                + " WHERE status = '" + Report.STATUS_OPEN + "'");
        return s;
    }

    private int queryCount(SQLiteDatabase db, String sql) {
        try (Cursor c = db.rawQuery(sql, null)) {
            if (c.moveToFirst()) return c.getInt(0);
        }
        return 0;
    }
}

package com.campus.defissportifs.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.campus.defissportifs.model.NotificationItem;

import java.util.ArrayList;
import java.util.List;


public class NotificationDao {
    private final AppDatabaseHelper dbHelper;
    private final ParticipationDao participationDao;

    public NotificationDao(Context context) {
        this.dbHelper = AppDatabaseHelper.getInstance(context);
        this.participationDao = new ParticipationDao(context);
    }

    public void createNotification(long userId, long challengeId, String title, String message, String type) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("challenge_id", challengeId);
        cv.put("title", title);
        cv.put("message", message);
        cv.put("type", type);
        cv.put("is_read", 0);
        cv.put("created_at", System.currentTimeMillis());
        db.insert(AppDatabaseHelper.TABLE_NOTIFICATIONS, null, cv);
    }

    public void notifyChallengeParticipants(long challengeId, String title, String message, String type) {
        List<Long> userIds = participationDao.listActiveParticipantUserIds(challengeId);
        for (long userId : userIds) {
            createNotification(userId, challengeId, title, message, type);
        }
    }

    /**
     * Retourne un Cursor avec l'alias _id requis par SimpleCursorAdapter.
     */
    public Cursor listByUserCursor(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.rawQuery(
                "SELECT id AS _id, id, user_id, challenge_id, title, message, type, is_read, created_at "
                        + "FROM " + AppDatabaseHelper.TABLE_NOTIFICATIONS
                        + " WHERE user_id = ? ORDER BY created_at DESC",
                new String[]{String.valueOf(userId)});
    }

    public List<NotificationItem> listByUser(long userId) {
        List<NotificationItem> list = new ArrayList<>();
        try (Cursor c = listByUserCursor(userId)) {
            while (c.moveToNext()) {
                NotificationItem item = new NotificationItem();
                item.setId(c.getLong(c.getColumnIndexOrThrow("id")));
                item.setUserId(c.getLong(c.getColumnIndexOrThrow("user_id")));
                item.setChallengeId(c.getLong(c.getColumnIndexOrThrow("challenge_id")));
                item.setTitle(c.getString(c.getColumnIndexOrThrow("title")));
                item.setMessage(c.getString(c.getColumnIndexOrThrow("message")));
                item.setType(c.getString(c.getColumnIndexOrThrow("type")));
                item.setRead(c.getInt(c.getColumnIndexOrThrow("is_read")) == 1);
                item.setCreatedAt(c.getLong(c.getColumnIndexOrThrow("created_at")));
                list.add(item);
            }
        }
        return list;
    }

    public int countUnread(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + AppDatabaseHelper.TABLE_NOTIFICATIONS
                + " WHERE user_id = ? AND is_read = 0", new String[]{String.valueOf(userId)})) {
            if (c.moveToFirst()) return c.getInt(0);
        }
        return 0;
    }

    public void markAsRead(long notificationId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_read", 1);
        db.update(AppDatabaseHelper.TABLE_NOTIFICATIONS, cv, "id = ?",
                new String[]{String.valueOf(notificationId)});
    }

    public void markAllAsRead(long userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_read", 1);
        db.update(AppDatabaseHelper.TABLE_NOTIFICATIONS, cv, "user_id = ?",
                new String[]{String.valueOf(userId)});
    }
}

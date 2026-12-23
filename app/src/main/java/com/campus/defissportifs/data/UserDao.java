package com.campus.defissportifs.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.model.User;
import com.campus.defissportifs.util.PasswordUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class UserDao {
    private final AppDatabaseHelper dbHelper;

    public UserDao(Context context) {
        this.dbHelper = AppDatabaseHelper.getInstance(context);
    }

    public User authenticate(String email, String plainPassword) {
        if (email == null || plainPassword == null) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(AppDatabaseHelper.TABLE_USERS, null,
                "LOWER(email) = ?", new String[]{email.trim().toLowerCase(Locale.US)},
                null, null, null)) {
            if (c.moveToFirst()) {
                User user = mapCursor(c);
                if (PasswordUtils.verifyPassword(plainPassword, user.getPasswordHash())) {
                    return user;
                }
            }
        }
        return null;
    }

    public boolean isEmailRegistered(String email) {
        if (email == null) return false;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT 1 FROM " + AppDatabaseHelper.TABLE_USERS
                + " WHERE LOWER(email) = ? LIMIT 1", new String[]{email.trim().toLowerCase(Locale.US)})) {
            return c.moveToFirst();
        }
    }

    public long register(User user, String plainPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("last_name", user.getLastName().trim());
        cv.put("first_name", user.getFirstName().trim());
        cv.put("email", user.getEmail().trim().toLowerCase(Locale.US));
        cv.put("password_hash", PasswordUtils.hashPassword(plainPassword));
        cv.put("institution", user.getInstitution().trim());
        cv.put("major", user.getMajor().trim());
        cv.put("role", user.getRole().getCode());
        cv.put("status", User.STATUS_ACTIVE);
        cv.put("created_at", System.currentTimeMillis());
        return db.insert(AppDatabaseHelper.TABLE_USERS, null, cv);
    }

    public User getById(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(AppDatabaseHelper.TABLE_USERS, null,
                "id = ?", new String[]{String.valueOf(userId)}, null, null, null)) {
            if (c.moveToFirst()) {
                return mapCursor(c);
            }
        }
        return null;
    }

    public boolean updateProfile(long userId, String firstName, String lastName, String institution, String major) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("first_name", firstName.trim());
        cv.put("last_name", lastName.trim());
        cv.put("institution", institution.trim());
        cv.put("major", major.trim());
        return db.update(AppDatabaseHelper.TABLE_USERS, cv, "id = ?", new String[]{String.valueOf(userId)}) > 0;
    }

    public List<User> searchUsers(String query, Role roleFilter) {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        StringBuilder sql = new StringBuilder("SELECT * FROM " + AppDatabaseHelper.TABLE_USERS + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            String like = "%" + query.trim().toLowerCase(Locale.US) + "%";
            sql.append(" AND (LOWER(first_name) LIKE ? OR LOWER(last_name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(institution) LIKE ?)");
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (roleFilter != null) {
            sql.append(" AND role = ?");
            args.add(roleFilter.getCode());
        }
        sql.append(" ORDER BY created_at DESC");

        try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) {
                list.add(mapCursor(c));
            }
        }
        return list;
    }

    public boolean updateRole(long userId, Role newRole) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("role", newRole.getCode());
        return db.update(AppDatabaseHelper.TABLE_USERS, cv, "id = ?", new String[]{String.valueOf(userId)}) > 0;
    }

    public boolean updateStatus(long userId, String status) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        return db.update(AppDatabaseHelper.TABLE_USERS, cv, "id = ?", new String[]{String.valueOf(userId)}) > 0;
    }

    public boolean deleteUser(long userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(AppDatabaseHelper.TABLE_USERS, "id = ?", new String[]{String.valueOf(userId)}) > 0;
    }

    private User mapCursor(Cursor c) {
        User u = new User();
        u.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        u.setLastName(c.getString(c.getColumnIndexOrThrow("last_name")));
        u.setFirstName(c.getString(c.getColumnIndexOrThrow("first_name")));
        u.setEmail(c.getString(c.getColumnIndexOrThrow("email")));
        u.setPasswordHash(c.getString(c.getColumnIndexOrThrow("password_hash")));
        u.setInstitution(c.getString(c.getColumnIndexOrThrow("institution")));
        u.setMajor(c.getString(c.getColumnIndexOrThrow("major")));
        u.setRole(Role.fromCode(c.getString(c.getColumnIndexOrThrow("role"))));
        u.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        u.setCreatedAt(c.getLong(c.getColumnIndexOrThrow("created_at")));
        return u;
    }
}

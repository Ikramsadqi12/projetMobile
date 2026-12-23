package com.campus.defissportifs.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


public class AppDatabaseHelper extends SQLiteOpenHelper {

    public static  final String DATABASE_NAME = "defis_sportifs.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_CHALLENGES = "challenges";
    public static final String TABLE_PARTICIPATIONS = "participations";
    public static final String TABLE_RESULTS = "results";
    public static final String TABLE_NOTIFICATIONS = "notifications";
    public static final String TABLE_REPORTS = "reports";

    private static volatile AppDatabaseHelper instance;

    public static AppDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabaseHelper.class) {
                if (instance == null) {
                    instance = new AppDatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private AppDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "last_name TEXT NOT NULL,"
                + "first_name TEXT NOT NULL,"
                + "email TEXT NOT NULL UNIQUE,"
                + "password_hash TEXT NOT NULL,"
                + "institution TEXT NOT NULL,"
                + "major TEXT NOT NULL,"
                + "role TEXT NOT NULL,"
                + "status TEXT NOT NULL DEFAULT 'ACTIVE',"
                + "created_at INTEGER NOT NULL"
                + ");");

        db.execSQL("CREATE TABLE " + TABLE_CHALLENGES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "organizer_id INTEGER NOT NULL,"
                + "title TEXT NOT NULL,"
                + "description TEXT NOT NULL,"
                + "sport TEXT NOT NULL,"
                + "objective_label TEXT NOT NULL,"
                + "objective_unit TEXT NOT NULL,"
                + "ranking_rule TEXT NOT NULL,"
                + "start_date TEXT NOT NULL,"
                + "end_date TEXT NOT NULL,"
                + "location TEXT NOT NULL,"
                + "max_participants INTEGER NOT NULL,"
                + "rules TEXT NOT NULL,"
                + "status TEXT NOT NULL,"
                + "is_moderated_hidden INTEGER NOT NULL DEFAULT 0,"
                + "created_at INTEGER NOT NULL,"
                + "FOREIGN KEY(organizer_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE"
                + ");");

        db.execSQL("CREATE TABLE " + TABLE_PARTICIPATIONS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "challenge_id INTEGER NOT NULL,"
                + "user_id INTEGER NOT NULL,"
                + "status TEXT NOT NULL,"
                + "joined_at INTEGER NOT NULL,"
                + "UNIQUE(challenge_id, user_id),"
                + "FOREIGN KEY(challenge_id) REFERENCES " + TABLE_CHALLENGES + "(id) ON DELETE CASCADE,"
                + "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE"
                + ");");

        db.execSQL("CREATE TABLE " + TABLE_RESULTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "challenge_id INTEGER NOT NULL,"
                + "student_id INTEGER NOT NULL,"
                + "submitted_score REAL NOT NULL,"
                + "proof_link TEXT,"
                + "proof_image_uri TEXT,"
                + "comment TEXT,"
                + "review_status TEXT NOT NULL DEFAULT 'PENDING',"
                + "rejection_reason TEXT,"
                + "validated_score REAL,"
                + "reviewer_id INTEGER,"
                + "submitted_at INTEGER NOT NULL,"
                + "validated_at INTEGER,"
                + "FOREIGN KEY(challenge_id) REFERENCES " + TABLE_CHALLENGES + "(id) ON DELETE CASCADE,"
                + "FOREIGN KEY(student_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE,"
                + "FOREIGN KEY(reviewer_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE SET NULL"
                + ");");

        db.execSQL("CREATE TABLE " + TABLE_NOTIFICATIONS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL,"
                + "challenge_id INTEGER NOT NULL,"
                + "title TEXT NOT NULL,"
                + "message TEXT NOT NULL,"
                + "type TEXT NOT NULL,"
                + "is_read INTEGER NOT NULL DEFAULT 0,"
                + "created_at INTEGER NOT NULL,"
                + "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE,"
                + "FOREIGN KEY(challenge_id) REFERENCES " + TABLE_CHALLENGES + "(id) ON DELETE CASCADE"
                + ");");

        db.execSQL("CREATE TABLE " + TABLE_REPORTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "reporter_id INTEGER NOT NULL,"
                + "target_type TEXT NOT NULL,"
                + "target_id INTEGER NOT NULL,"
                + "reason TEXT NOT NULL,"
                + "status TEXT NOT NULL DEFAULT 'OPEN',"
                + "created_at INTEGER NOT NULL,"
                + "FOREIGN KEY(reporter_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE"
                + ");");

        SeedDataHelper.seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 : aucune migration nécessaire ; conserver les données existantes lors des futures évolutions.
        if (oldVersion < 2) {
            // Exemple de migration future sans perte de données : ALTER TABLE ...
        }
    }
}

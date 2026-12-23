package com.campus.defissportifs.data;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.NotificationItem;
import com.campus.defissportifs.model.Participation;
import com.campus.defissportifs.model.Report;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.model.User;
import com.campus.defissportifs.util.PasswordUtils;


final class SeedDataHelper {

    private SeedDataHelper() {}

    static void seed(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        long day = 86_400_000L;
        String defaultHash = PasswordUtils.hashPassword("123456");

        // 1. Utilisateurs (les 4 rôles)
        long uHamzaJ = insertUser(db, "Jellab", "Hamza", "etudiant@campus.ma", defaultHash,
                "ENSA", "Génie Informatique", Role.STUDENT, User.STATUS_ACTIVE, now - 15 * day);
        long uIkram = insertUser(db, "Sadqi", "Ikram", "ikram@campus.ma", defaultHash,
                "FST", "Data Science", Role.STUDENT, User.STATUS_ACTIVE, now - 14 * day);
        long uHamzaL = insertUser(db, "Lakhioui", "Hamza", "hamza.l@campus.ma", defaultHash,
                "EST", "Réseaux & Télécoms", Role.STUDENT, User.STATUS_ACTIVE, now - 13 * day);
        long uHaithem = insertUser(db, "Ben Bouselham", "Haithem", "haithem@campus.ma", defaultHash,
                "ENSIAS", "Génie Logiciel", Role.STUDENT, User.STATUS_ACTIVE, now - 12 * day);

        long uOrganizer = insertUser(db, "El Amrani", "Yassine", "organisateur@campus.ma", defaultHash,
                "Bureau des Sports", "Management du Sport", Role.ORGANIZER, User.STATUS_ACTIVE, now - 20 * day);
        long uManager = insertUser(db, "Bennani", "Salma", "gestionnaire@campus.ma", defaultHash,
                "Comité Campus", "Arbitrage & Mesures", Role.MANAGER, User.STATUS_ACTIVE, now - 20 * day);
        long uAdmin = insertUser(db, "Tazi", "Karim", "admin@campus.ma", defaultHash,
                "Direction Universitaire", "Administration", Role.ADMIN, User.STATUS_ACTIVE, now - 25 * day);

        // 2. Défis sportifs
        long cRun5k = insertChallenge(db, uOrganizer,
                "Course 5 km du Campus",
                "Parcourez 5 km sur la piste universitaire et réalisez le meilleur chrono individuel.",
                "Course à pied", "Chrono sur 5 km", "min", Challenge.RULE_LOWEST_WINS,
                "2026-12-01", "2026-12-20", "Piste d'athlétisme centrale", 50,
                "Course individuelle chronométrée. Capture Strava ou photo du chrono obligatoire.",
                Challenge.STATUS_PUBLISHED, now - 10 * day);

        long cPushups = insertChallenge(db, uOrganizer,
                "Défi Gainage & Pompes",
                "Maximum de pompes strictes réalisées en 2 minutes devant témoin ou vidéo.",
                "Musculation / Fitness", "Max pompes en 2 min", "reps", Challenge.RULE_HIGHEST_WINS,
                "2026-12-02", "2026-12-22", "Salle de musculation B", 40,
                "Exécution complète poitrine proche du sol, bras tendus en haut.",
                Challenge.STATUS_PUBLISHED, now - 8 * day);

        long cSwimming = insertChallenge(db, uOrganizer,
                "Sprint Natation 200 m",
                "Épreuve chronométrée de nage libre sur 200 mètres en bassin de 25 m.",
                "Natation", "Temps 200 m nage libre", "sec", Challenge.RULE_LOWEST_WINS,
                "2026-11-15", "2026-11-30", "Piscine universitaire", 30,
                "Départ plongé, virages réglementaires, validation par le maître-nageur.",
                Challenge.STATUS_FINISHED, now - 18 * day);

        long cBasket = insertChallenge(db, uOrganizer,
                "Concours Paniers à 3 points",
                "25 tirs depuis 5 positions autour de l'arc en 90 secondes.",
                "Basketball", "Paniers réussis / 25", "pts", Challenge.RULE_HIGHEST_WINS,
                "2026-12-05", "2026-12-28", "Gymnase principal", 32,
                "Un ballon par tentative, 5 tirs par spot. Score sur 25.",
                Challenge.STATUS_PUBLISHED, now - 5 * day);

        long cCycling = insertChallenge(db, uOrganizer,
                "Sortie Vélo Endurance 30 km",
                "Parcours cycliste inter-campus de 30 km avec suivi GPS.",
                "Cyclisme", "Distance validée", "km", Challenge.RULE_HIGHEST_WINS,
                "2026-12-10", "2026-12-30", "Circuit Parc Technologique", 25,
                "Port du casque obligatoire, trace GPX ou lien d'activité requis.",
                Challenge.STATUS_DRAFT, now - 2 * day);

        // 3. Participations
        insertParticipation(db, cRun5k, uHamzaJ, Participation.STATUS_CONFIRMED, now - 9 * day);
        insertParticipation(db, cRun5k, uIkram, Participation.STATUS_CONFIRMED, now - 9 * day);
        insertParticipation(db, cRun5k, uHamzaL, Participation.STATUS_PENDING, now - 2 * day);
        insertParticipation(db, cRun5k, uHaithem, Participation.STATUS_CONFIRMED, now - 8 * day);

        insertParticipation(db, cPushups, uHamzaJ, Participation.STATUS_CONFIRMED, now - 7 * day);
        insertParticipation(db, cPushups, uIkram, Participation.STATUS_CONFIRMED, now - 6 * day);
        insertParticipation(db, cPushups, uHaithem, Participation.STATUS_PENDING, now - 1 * day);

        insertParticipation(db, cSwimming, uHamzaJ, Participation.STATUS_FINISHED, now - 17 * day);
        insertParticipation(db, cSwimming, uIkram, Participation.STATUS_FINISHED, now - 17 * day);
        insertParticipation(db, cSwimming, uHamzaL, Participation.STATUS_FINISHED, now - 16 * day);
        insertParticipation(db, cSwimming, uHaithem, Participation.STATUS_FINISHED, now - 16 * day);

        // 4. Résultats (validés + en attente pour F8 et F9)
        // Sprint Natation (défi terminé, résultats validés)
        insertResult(db, cSwimming, uIkram, 152.4, "https://chrono-campus.example/run/102", null,
                "Très bonne glisse sur les 100 derniers mètres", ResultSubmission.REVIEW_VALIDATED,
                null, 152.4, uManager, now - 14 * day, now - 13 * day);
        insertResult(db, cSwimming, uHamzaJ, 158.0, "https://chrono-campus.example/run/101", null,
                "Départ rapide, légère fatigue au dernier virage", ResultSubmission.REVIEW_VALIDATED,
                null, 158.0, uManager, now - 14 * day, now - 13 * day);
        insertResult(db, cSwimming, uHaithem, 163.5, null, null,
                "Chrono officiel piscine", ResultSubmission.REVIEW_VALIDATED,
                null, 163.5, uManager, now - 14 * day, now - 13 * day);
        insertResult(db, cSwimming, uHamzaL, 171.2, null, null,
                "Première participation natation", ResultSubmission.REVIEW_VALIDATED,
                null, 171.2, uManager, now - 14 * day, now - 13 * day);

        // Course 5 km (mix validés + en attente pour vérification)
        insertResult(db, cRun5k, uIkram, 21.3, "https://strava.example/activities/8841", null,
                "Chrono matinal sur piste sèche", ResultSubmission.REVIEW_VALIDATED,
                null, 21.3, uManager, now - 4 * day, now - 3 * day);
        insertResult(db, cRun5k, uHaithem, 22.8, "https://strava.example/activities/8890", null,
                "Piste ventée au 4e km", ResultSubmission.REVIEW_VALIDATED,
                null, 22.8, uManager, now - 3 * day, now - 2 * day);
        insertResult(db, cRun5k, uHamzaJ, 20.9, "https://strava.example/activities/8925", null,
                "Record personnel battu, preuve jointe", ResultSubmission.REVIEW_PENDING,
                null, null, null, now - 1 * day, null);

        // Défi Gainage & Pompes (en attente)
        insertResult(db, cPushups, uIkram, 48, "https://video-campus.example/pompes-ikram", null,
                "Série complète validée par témoin", ResultSubmission.REVIEW_PENDING,
                null, null, null, now - 12 * 3600_000L, null);

        // 5. Notifications (F11)
        insertNotification(db, uHamzaJ, cSwimming, "Résultat validé",
                "Votre score (158 sec) pour « Sprint Natation 200 m » a été validé.",
                NotificationItem.TYPE_RESULT_VALIDATED, false, now - 13 * day);
        insertNotification(db, uHamzaJ, cSwimming, "Classement publié",
                "Le classement final de « Sprint Natation 200 m » est disponible.",
                NotificationItem.TYPE_RANKING_PUBLISHED, false, now - 12 * day);
        insertNotification(db, uHamzaJ, cRun5k, "Participation confirmée",
                "Votre inscription au défi « Course 5 km du Campus » a été confirmée.",
                NotificationItem.TYPE_JOIN, true, now - 8 * day);

        // 6. Signalements initiaux (F12)
        insertReport(db, uIkram, Report.TARGET_CHALLENGE, cBasket,
                "Vérifier l'horaire d'ouverture du gymnase pour la dernière semaine.",
                Report.STATUS_OPEN, now - 2 * day);
        insertReport(db, uOrganizer, Report.TARGET_USER, uHamzaL,
                "Inscription en doublon signalée sur l'événement précédent.",
                Report.STATUS_RESOLVED, now - 5 * day);
    }

    private static long insertUser(SQLiteDatabase db, String lastName, String firstName, String email,
                                   String passwordHash, String institution, String major,
                                   Role role, String status, long createdAt) {
        ContentValues cv = new ContentValues();
        cv.put("last_name", lastName);
        cv.put("first_name", firstName);
        cv.put("email", email);
        cv.put("password_hash", passwordHash);
        cv.put("institution", institution);
        cv.put("major", major);
        cv.put("role", role.getCode());
        cv.put("status", status);
        cv.put("created_at", createdAt);
        return db.insert(AppDatabaseHelper.TABLE_USERS, null, cv);
    }

    private static long insertChallenge(SQLiteDatabase db, long organizerId, String title, String description,
                                        String sport, String objectiveLabel, String objectiveUnit,
                                        String rankingRule, String startDate, String endDate,
                                        String location, int maxParticipants, String rules,
                                        String status, long createdAt) {
        ContentValues cv = new ContentValues();
        cv.put("organizer_id", organizerId);
        cv.put("title", title);
        cv.put("description", description);
        cv.put("sport", sport);
        cv.put("objective_label", objectiveLabel);
        cv.put("objective_unit", objectiveUnit);
        cv.put("ranking_rule", rankingRule);
        cv.put("start_date", startDate);
        cv.put("end_date", endDate);
        cv.put("location", location);
        cv.put("max_participants", maxParticipants);
        cv.put("rules", rules);
        cv.put("status", status);
        cv.put("is_moderated_hidden", 0);
        cv.put("created_at", createdAt);
        return db.insert(AppDatabaseHelper.TABLE_CHALLENGES, null, cv);
    }

    private static void insertParticipation(SQLiteDatabase db, long challengeId, long userId,
                                            String status, long joinedAt) {
        ContentValues cv = new ContentValues();
        cv.put("challenge_id", challengeId);
        cv.put("user_id", userId);
        cv.put("status", status);
        cv.put("joined_at", joinedAt);
        db.insert(AppDatabaseHelper.TABLE_PARTICIPATIONS, null, cv);
    }

    private static void insertResult(SQLiteDatabase db, long challengeId, long studentId,
                                     double submittedScore, String proofLink, String proofImageUri,
                                     String comment, String reviewStatus, String rejectionReason,
                                     Double validatedScore, Long reviewerId,
                                     long submittedAt, Long validatedAt) {
        ContentValues cv = new ContentValues();
        cv.put("challenge_id", challengeId);
        cv.put("student_id", studentId);
        cv.put("submitted_score", submittedScore);
        cv.put("proof_link", proofLink);
        cv.put("proof_image_uri", proofImageUri);
        cv.put("comment", comment);
        cv.put("review_status", reviewStatus);
        cv.put("rejection_reason", rejectionReason);
        if (validatedScore != null) cv.put("validated_score", validatedScore);
        if (reviewerId != null) cv.put("reviewer_id", reviewerId);
        cv.put("submitted_at", submittedAt);
        if (validatedAt != null) cv.put("validated_at", validatedAt);
        db.insert(AppDatabaseHelper.TABLE_RESULTS, null, cv);
    }

    private static void insertNotification(SQLiteDatabase db, long userId, long challengeId,
                                           String title, String message, String type,
                                           boolean isRead, long createdAt) {
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("challenge_id", challengeId);
        cv.put("title", title);
        cv.put("message", message);
        cv.put("type", type);
        cv.put("is_read", isRead ? 1 : 0);
        cv.put("created_at", createdAt);
        db.insert(AppDatabaseHelper.TABLE_NOTIFICATIONS, null, cv);
    }

    private static void insertReport(SQLiteDatabase db, long reporterId, String targetType,
                                     long targetId, String reason, String status, long createdAt) {
        ContentValues cv = new ContentValues();
        cv.put("reporter_id", reporterId);
        cv.put("target_type", targetType);
        cv.put("target_id", targetId);
        cv.put("reason", reason);
        cv.put("status", status);
        cv.put("created_at", createdAt);
        db.insert(AppDatabaseHelper.TABLE_REPORTS, null, cv);
    }
}

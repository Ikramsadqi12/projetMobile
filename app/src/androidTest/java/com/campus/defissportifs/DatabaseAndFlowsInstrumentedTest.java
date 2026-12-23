package com.campus.defissportifs;

import android.content.Context;
import android.database.Cursor;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.campus.defissportifs.data.AppDatabaseHelper;
import com.campus.defissportifs.data.ChallengeDao;
import com.campus.defissportifs.data.DashboardDao;
import com.campus.defissportifs.data.NotificationDao;
import com.campus.defissportifs.data.ParticipationDao;
import com.campus.defissportifs.data.RankingDao;
import com.campus.defissportifs.data.ReportDao;
import com.campus.defissportifs.data.ResultDao;
import com.campus.defissportifs.data.UserDao;
import com.campus.defissportifs.model.AdminStats;
import com.campus.defissportifs.model.Challenge;
import com.campus.defissportifs.model.NotificationItem;
import com.campus.defissportifs.model.Participation;
import com.campus.defissportifs.model.RankingEntry;
import com.campus.defissportifs.model.Report;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.model.User;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests instrumentés complets sur la base SQLite réelle (F1 à F12 + SimpleCursorAdapter _id).
 */
@RunWith(AndroidJUnit4.class)
public class DatabaseAndFlowsInstrumentedTest {

    private Context context;
    private UserDao userDao;
    private ChallengeDao challengeDao;
    private ParticipationDao participationDao;
    private ResultDao resultDao;
    private RankingDao rankingDao;
    private NotificationDao notificationDao;
    private ReportDao reportDao;
    private DashboardDao dashboardDao;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        // Partir d'une base propre et ré-initialisée pour chaque test
        context.deleteDatabase(AppDatabaseHelper.DATABASE_NAME);
        userDao = new UserDao(context);
        challengeDao = new ChallengeDao(context);
        participationDao = new ParticipationDao(context);
        resultDao = new ResultDao(context);
        rankingDao = new RankingDao(context);
        notificationDao = new NotificationDao(context);
        reportDao = new ReportDao(context);
        dashboardDao = new DashboardDao(context);
    }

    @Test
    public void testFullEndToEndDatabaseFlowsF1ToF12() {
        // F1 : Connexion des comptes pré-remplis
        User student = userDao.authenticate("etudiant@campus.ma", "123456");
        User organizer = userDao.authenticate("organisateur@campus.ma", "123456");
        User manager = userDao.authenticate("gestionnaire@campus.ma", "123456");
        User admin = userDao.authenticate("admin@campus.ma", "123456");
        assertNotNull(student);
        assertNotNull(organizer);
        assertNotNull(manager);
        assertNotNull(admin);
        assertNull(userDao.authenticate("etudiant@campus.ma", "mauvais"));

        // F2 : Inscription d'un nouvel étudiant + vérification unicité e-mail
        assertTrue(userDao.isEmailRegistered("etudiant@campus.ma"));
        User newStudent = new User();
        newStudent.setFirstName("Nadia");
        newStudent.setLastName("El Fassi");
        newStudent.setEmail("nadia@campus.ma");
        newStudent.setInstitution("ENSA");
        newStudent.setMajor("Génie Civil");
        newStudent.setRole(Role.STUDENT);
        long newStudentId = userDao.register(newStudent, "secret123");
        assertTrue(newStudentId > 0);
        assertNotNull(userDao.authenticate("nadia@campus.ma", "secret123"));

        // F3 : Tableaux de bord des 4 rôles
        assertEquals("Inscriptions", dashboardDao.getMetricsForRole(Role.STUDENT, student.getId()).stat1Label);
        assertEquals("Défis créés", dashboardDao.getMetricsForRole(Role.ORGANIZER, organizer.getId()).stat1Label);
        assertEquals("À vérifier", dashboardDao.getMetricsForRole(Role.MANAGER, manager.getId()).stat1Label);
        assertEquals("Utilisateurs", dashboardDao.getMetricsForRole(Role.ADMIN, admin.getId()).stat1Label);

        // F5 : Création et publication d'un défi par l'Organisateur
        Challenge ch = new Challenge();
        ch.setOrganizerId(organizer.getId());
        ch.setTitle("Tournoi Bad Test");
        ch.setDescription("Tournoi interne");
        ch.setSport("Badminton");
        ch.setObjectiveLabel("Points marqués");
        ch.setObjectiveUnit("pts");
        ch.setRankingRule(Challenge.RULE_HIGHEST_WINS);
        ch.setStartDate("2026-12-10");
        ch.setEndDate("2026-12-25");
        ch.setLocation("Gymnase C");
        ch.setMaxParticipants(16);
        ch.setRules("Match en 21 pts");
        ch.setStatus(Challenge.STATUS_PUBLISHED);
        long challengeId = challengeDao.insert(ch);
        assertTrue(challengeId > 0);

        // F4 : Recherche par Cursor (_id requis par SimpleCursorAdapter)
        try (Cursor cursor = challengeDao.searchChallengesCursor(
                Role.STUDENT, newStudentId, "Bad Test", "Badminton", "Publié")) {
            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());
            assertEquals(challengeId, cursor.getLong(cursor.getColumnIndexOrThrow("_id")));
        }

        // F4 & F6 : Participation + confirmation par l'organisateur
        assertTrue(participationDao.joinOrRejoin(challengeId, newStudentId));
        Participation p = participationDao.getByChallengeAndUser(challengeId, newStudentId);
        assertNotNull(p);
        assertEquals(Participation.STATUS_PENDING, p.getStatus());
        assertTrue(participationDao.updateStatus(challengeId, newStudentId, Participation.STATUS_CONFIRMED));

        // F7 & F8 : Soumission d'un résultat puis validation par le gestionnaire
        long resId = resultDao.submitResult(challengeId, newStudentId, 21.0, "https://exemple.ma/proof", null, "Victoire");
        assertTrue(resId > 0);
        assertFalse(resultDao.listPending(challengeId).isEmpty());
        assertTrue(resultDao.validateResult(resId, 21.0, manager.getId()));

        // F9 : Classement du défi et classement général basés uniquement sur les validés
        List<RankingEntry> chRanking = rankingDao.getChallengeRanking(challengeId);
        assertEquals(1, chRanking.size());
        assertEquals(newStudentId, chRanking.get(0).getUserId());
        assertEquals(21.0, chRanking.get(0).getScoreOrPoints(), 0.01);
        assertFalse(rankingDao.getGeneralRanking().isEmpty());

        // F10 : Mise à jour profil + historique
        assertTrue(userDao.updateProfile(newStudentId, "Nadia", "El Fassi", "EMI", "Génie Industriel"));
        assertEquals("EMI", userDao.getById(newStudentId).getInstitution());
        assertEquals(1, participationDao.listHistoryByUser(newStudentId).size());

        // F11 : Notifications (Cursor _id + lecture)
        notificationDao.createNotification(newStudentId, challengeId, "Test", "Message", NotificationItem.TYPE_RESULT_VALIDATED);
        assertEquals(1, notificationDao.countUnread(newStudentId));
        try (Cursor nCursor = notificationDao.listByUserCursor(newStudentId)) {
            assertEquals(1, nCursor.getCount());
            assertTrue(nCursor.moveToFirst());
            long notifId = nCursor.getLong(nCursor.getColumnIndexOrThrow("_id"));
            notificationDao.markAsRead(notifId);
        }
        assertEquals(0, notificationDao.countUnread(newStudentId));

        // F12 : Administration (rôle, suspension, modération défi, signalements, stats, suppression)
        assertTrue(userDao.updateStatus(newStudentId, User.STATUS_SUSPENDED));
        assertTrue(userDao.getById(newStudentId).isSuspended());
        assertTrue(userDao.updateRole(newStudentId, Role.ORGANIZER));
        assertEquals(Role.ORGANIZER, userDao.getById(newStudentId).getRole());

        assertTrue(challengeDao.setModeratedHidden(challengeId, true));
        assertTrue(challengeDao.getById(challengeId).isModeratedHidden());

        long reportId = reportDao.createReport(student.getId(), Report.TARGET_CHALLENGE, challengeId, "Motif test");
        assertTrue(reportId > 0);
        assertTrue(reportDao.resolveReport(reportId));

        AdminStats stats = reportDao.getAdminStats();
        assertTrue(stats.totalUsers >= 8);
        assertTrue(stats.totalChallenges >= 6);

        assertTrue(userDao.deleteUser(newStudentId));
        assertNull(userDao.getById(newStudentId));
    }
}

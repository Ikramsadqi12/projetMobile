package com.campus.defissportifs;

import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.util.PasswordUtils;
import com.campus.defissportifs.util.RoleGuard;
import com.campus.defissportifs.util.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;


public class ValidationAndSecurityTest {

    @Test
    public void testEmailValidation() {
        assertTrue(ValidationUtils.isValidEmail("etudiant@campus.ma"));
        assertFalse(ValidationUtils.isValidEmail("invalid-email"));
        assertFalse(ValidationUtils.isValidEmail(""));
    }

    @Test
    public void testDateRangeValidation() {
        assertTrue(ValidationUtils.isValidDateRange("2026-12-01", "2026-12-20"));
        assertTrue(ValidationUtils.isValidDateRange("2026-12-10", "2026-12-10"));
        assertFalse(ValidationUtils.isValidDateRange("2026-12-20", "2026-12-01"));
        assertFalse(ValidationUtils.isValidDateRange("2026-02-30", "2026-03-05"));
    }

    @Test
    public void testNumericValidation() {
        assertEquals(Double.valueOf(21.5), ValidationUtils.parseNonNegativeDouble("21,5"));
        assertNull(ValidationUtils.parseNonNegativeDouble("-3"));
        assertTrue(ValidationUtils.isValidPositiveInt("50"));
        assertFalse(ValidationUtils.isValidPositiveInt("0"));
    }

    @Test
    public void testPasswordHashing() {
        String hash = PasswordUtils.hashPassword("123456");
        assertTrue(PasswordUtils.verifyPassword("123456", hash));
        assertFalse(PasswordUtils.verifyPassword("wrong", hash));
    }

    @Test
    public void testRolePermissions() {
        assertTrue(RoleGuard.canParticipateAndSubmit(Role.STUDENT));
        assertFalse(RoleGuard.canCreateChallenge(Role.STUDENT));

        assertTrue(RoleGuard.canCreateChallenge(Role.ORGANIZER));
        assertTrue(RoleGuard.canEditChallenge(Role.ORGANIZER, 5L, 5L));
        assertFalse(RoleGuard.canEditChallenge(Role.ORGANIZER, 5L, 9L));
        assertTrue(RoleGuard.canDeleteChallenge(Role.ORGANIZER, 5L, 5L));
        assertFalse(RoleGuard.canDeleteChallenge(Role.ORGANIZER, 5L, 9L));
        assertTrue(RoleGuard.canDeleteChallenge(Role.ADMIN, 7L, 9L));
        assertFalse(RoleGuard.canDeleteChallenge(Role.STUDENT, 5L, 5L));

        assertTrue(RoleGuard.canReviewResults(Role.MANAGER));
        assertFalse(RoleGuard.canAccessAdmin(Role.MANAGER));

        assertTrue(RoleGuard.canAccessAdmin(Role.ADMIN));
        assertNotNull(Role.fromCode("Gestionnaire de résultats"));
    }
}

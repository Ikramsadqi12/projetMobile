package com.campus.defissportifs.util;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.campus.defissportifs.R;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.ui.activity.LoginActivity;


public final class RoleGuard {
    private RoleGuard() {}

    public static boolean canCreateChallenge(Role role) {
        return role == Role.ORGANIZER;
    }

    public static boolean canEditChallenge(Role role, long currentUserId, long organizerId) {
        return role == Role.ORGANIZER && currentUserId == organizerId;
    }

    public static boolean canDeleteChallenge(Role role, long currentUserId, long organizerId) {
        return (role == Role.ORGANIZER && currentUserId == organizerId) || role == Role.ADMIN;
    }

    public static boolean canManageParticipants(Role role, long currentUserId, long organizerId) {
        return role == Role.ORGANIZER && currentUserId == organizerId;
    }

    public static boolean canParticipateAndSubmit(Role role) {
        return role == Role.STUDENT;
    }

    public static boolean canReviewResults(Role role) {
        return role == Role.MANAGER;
    }

    public static boolean canAccessAdmin(Role role) {
        return role == Role.ADMIN;
    }

    /**
     * Vérifie qu'une session active existe et possède l'un des rôles autorisés.
     */
    public static boolean enforceRole(Activity activity, SessionManager session, Role... allowedRoles) {
        if (!session.isLoggedIn()) {
            Intent intent = new Intent(activity, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            activity.finish();
            return false;
        }
        Role current = session.getUserRole();
        for (Role allowed : allowedRoles) {
            if (current == allowed) {
                return true;
            }
        }
        Toast.makeText(activity, R.string.error_access_denied, Toast.LENGTH_LONG).show();
        activity.finish();
        return false;
    }
}

package com.campus.defissportifs.util;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;

import androidx.annotation.ColorInt;
import androidx.core.content.ContextCompat;

import com.campus.defissportifs.R;
import com.campus.defissportifs.model.Role;

/**
 * Palette dynamique selon le rôle de l'utilisateur connecté.
 */
public final class RoleThemeUtils {

    private RoleThemeUtils() {}

    @ColorInt
    public static int getPrimaryColor(Context context, Role role) {
        if (role == null) return ContextCompat.getColor(context, R.color.primary);
        switch (role) {
            case ORGANIZER:
                return ContextCompat.getColor(context, R.color.role_organizer_primary);
            case MANAGER:
                return ContextCompat.getColor(context, R.color.role_manager_primary);
            case ADMIN:
                return ContextCompat.getColor(context, R.color.role_admin_primary);
            case STUDENT:
            default:
                return ContextCompat.getColor(context, R.color.role_student_primary);
        }
    }

    @ColorInt
    public static int getDarkColor(Context context, Role role) {
        if (role == null) return ContextCompat.getColor(context, R.color.primary_dark);
        switch (role) {
            case ORGANIZER:
                return ContextCompat.getColor(context, R.color.role_organizer_dark);
            case MANAGER:
                return ContextCompat.getColor(context, R.color.role_manager_dark);
            case ADMIN:
                return ContextCompat.getColor(context, R.color.role_admin_dark);
            case STUDENT:
            default:
                return ContextCompat.getColor(context, R.color.role_student_dark);
        }
    }

    @ColorInt
    public static int getLightColor(Context context, Role role) {
        if (role == null) return ContextCompat.getColor(context, R.color.primary_light);
        switch (role) {
            case ORGANIZER:
                return ContextCompat.getColor(context, R.color.role_organizer_light);
            case MANAGER:
                return ContextCompat.getColor(context, R.color.role_manager_light);
            case ADMIN:
                return ContextCompat.getColor(context, R.color.role_admin_light);
            case STUDENT:
            default:
                return ContextCompat.getColor(context, R.color.role_student_light);
        }
    }

    @ColorInt
    public static int getSoftBgColor(Context context, Role role) {
        if (role == null) return ContextCompat.getColor(context, R.color.surface_variant);
        switch (role) {
            case ORGANIZER:
                return ContextCompat.getColor(context, R.color.role_organizer_bg);
            case MANAGER:
                return ContextCompat.getColor(context, R.color.role_manager_bg);
            case ADMIN:
                return ContextCompat.getColor(context, R.color.role_admin_bg);
            case STUDENT:
            default:
                return ContextCompat.getColor(context, R.color.role_student_bg);
        }
    }

    public static GradientDrawable createHeaderGradient(Context context, Role role) {
        int start = getDarkColor(context, role);
        int end = getPrimaryColor(context, role);
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{start, end}
        );
        drawable.setCornerRadius(0f);
        return drawable;
    }
}

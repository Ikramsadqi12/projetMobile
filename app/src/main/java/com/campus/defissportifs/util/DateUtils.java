package com.campus.defissportifs.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public final class DateUtils {
    private DateUtils() {}

    public static String formatDateTime(long timestampMillis) {
        if (timestampMillis <= 0) return "-";
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);
        return sdf.format(new Date(timestampMillis));
    }

    public static String formatDate(long timestampMillis) {
        if (timestampMillis <= 0) return "-";
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
        return sdf.format(new Date(timestampMillis));
    }

    public static String formatScore(double score, String unit) {
        String formatted;
        if (score == (long) score) {
            formatted = String.format(Locale.FRANCE, "%d", (long) score);
        } else {
            formatted = String.format(Locale.FRANCE, "%.2f", score);
        }
        return (unit != null && !unit.trim().isEmpty()) ? formatted + " " + unit.trim() : formatted;
    }
}

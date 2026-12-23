package com.campus.defissportifs.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;


public final class ValidationUtils {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    private ValidationUtils() {}

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return isNotBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isValidPositiveInt(String text) {
        if (!isNotBlank(text)) return false;
        try {
            return Integer.parseInt(text.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static Double parseNonNegativeDouble(String text) {
        if (!isNotBlank(text)) return null;
        try {
            double val = Double.parseDouble(text.trim().replace(',', '.'));
            return val >= 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean isValidDateRange(String startDate, String endDate) {
        if (!isNotBlank(startDate) || !isNotBlank(endDate)) return false;
        String s = startDate.trim();
        String e = endDate.trim();
        if (!DATE_PATTERN.matcher(s).matches() || !DATE_PATTERN.matcher(e).matches()) {
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf.setLenient(false);
        try {
            Date d1 = sdf.parse(s);
            Date d2 = sdf.parse(e);
            return d1 != null && d2 != null && !d2.before(d1);
        } catch (ParseException ex) {
            return false;
        }
    }

    public static boolean isValidOptionalUrl(String url) {
        if (!isNotBlank(url)) return true;
        String trimmed = url.trim().toLowerCase(Locale.US);
        return trimmed.startsWith("http://") || trimmed.startsWith("https://");
    }
}

package com.cybershield.ai.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Consistent date and time formatting utilities across chat, scans, and PDF reports.
 */
public final class DateTimeUtils {
    private DateTimeUtils() {}

    public static String formatTime(long timestampMs) {
        return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date(timestampMs));
    }

    public static String formatDateTime(long timestampMs) {
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date(timestampMs));
    }
}

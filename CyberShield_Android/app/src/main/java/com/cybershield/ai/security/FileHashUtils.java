package com.cybershield.ai.security;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.io.InputStream;
import java.security.MessageDigest;

/**
 * Privacy-preserving cryptographic file hashing utility (computes SHA-256 on device).
 */
public final class FileHashUtils {

    private FileHashUtils() {}

    public static String computeSha256(Context context, Uri fileUri) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream is = context.getContentResolver().openInputStream(fileUri)) {
            if (is == null) throw new IllegalStateException("Cannot open selected file");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        byte[] hashBytes = digest.digest();
        StringBuilder hex = new StringBuilder(hashBytes.length * 2);
        for (byte b : hashBytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    public static String getFileName(Context context, Uri uri) {
        String result = "selected_file";
        ContentResolver cr = context.getContentResolver();
        try (Cursor cursor = cr.query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) result = cursor.getString(idx);
            }
        } catch (Exception ignored) {
            // Fallback to URI path segment
        }
        return result;
    }

    public static long getFileSize(Context context, Uri uri) {
        ContentResolver cr = context.getContentResolver();
        try (Cursor cursor = cr.query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (idx >= 0) return cursor.getLong(idx);
            }
        } catch (Exception ignored) {
        }
        return -1L;
    }
}

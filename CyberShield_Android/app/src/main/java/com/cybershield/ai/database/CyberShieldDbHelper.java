package com.cybershield.ai.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.cybershield.ai.models.ChatMessage;
import com.cybershield.ai.models.LearningProgress;
import com.cybershield.ai.models.NetworkDeviceNote;
import com.cybershield.ai.models.ScanResult;
import com.cybershield.ai.models.SecurityAlert;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Local SQLite database supporting offline operation and automatic fallback when Firebase is unconfigured.
 */
public class CyberShieldDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "cybershield_ai.db";
    private static final int DB_VERSION = 1;
    private static CyberShieldDbHelper instance;
    private final Gson gson = new Gson();

    public static synchronized CyberShieldDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new CyberShieldDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private CyberShieldDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE chat_messages ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "conversation_id TEXT NOT NULL,"
                + "role TEXT NOT NULL,"
                + "content TEXT NOT NULL,"
                + "source_label TEXT,"
                + "attachment_summary TEXT,"
                + "timestamp INTEGER NOT NULL,"
                + "is_error INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE scan_results ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "target TEXT NOT NULL,"
                + "scan_type TEXT NOT NULL,"
                + "status TEXT NOT NULL,"
                + "risk_score INTEGER NOT NULL,"
                + "indicators_json TEXT,"
                + "explanation TEXT,"
                + "recommendations_json TEXT,"
                + "api_source TEXT,"
                + "is_demo INTEGER DEFAULT 0,"
                + "timestamp INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE security_alerts ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "title TEXT NOT NULL,"
                + "description TEXT NOT NULL,"
                + "severity TEXT NOT NULL,"
                + "is_demo INTEGER DEFAULT 1,"
                + "timestamp INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE learning_progress ("
                + "category_id TEXT PRIMARY KEY,"
                + "category_title TEXT NOT NULL,"
                + "completed INTEGER DEFAULT 0,"
                + "best_score INTEGER DEFAULT 0,"
                + "total_questions INTEGER DEFAULT 0,"
                + "badge_name TEXT,"
                + "updated_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE network_devices ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "device_name TEXT NOT NULL,"
                + "device_type TEXT NOT NULL,"
                + "trust_note TEXT,"
                + "added_at INTEGER NOT NULL)");

        seedInitialAlerts(db);
    }

    private void seedInitialAlerts(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        insertAlertRaw(db, "Demo Security Reminder: Review App Permissions",
                "Check Camera, Microphone, and Location access in the Privacy Center.", "INFO", 1, now);
        insertAlertRaw(db, "Demo Tip: Verify QR Destinations Before Opening",
                "Use the Smart Camera Scanner to inspect QR links safely before launching a browser.", "WARNING", 1, now - 3600000L);
    }

    private void insertAlertRaw(SQLiteDatabase db, String title, String desc, String sev, int isDemo, long ts) {
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("description", desc);
        cv.put("severity", sev);
        cv.put("is_demo", isDemo);
        cv.put("timestamp", ts);
        db.insert("security_alerts", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS chat_messages");
        db.execSQL("DROP TABLE IF EXISTS scan_results");
        db.execSQL("DROP TABLE IF EXISTS security_alerts");
        db.execSQL("DROP TABLE IF EXISTS learning_progress");
        db.execSQL("DROP TABLE IF EXISTS network_devices");
        onCreate(db);
    }

    // ---- Chat Messages ----

    public long insertChatMessage(ChatMessage msg) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("conversation_id", msg.getConversationId());
        cv.put("role", msg.getRole());
        cv.put("content", msg.getContent());
        cv.put("source_label", msg.getSourceLabel());
        cv.put("attachment_summary", msg.getAttachmentSummary());
        cv.put("timestamp", msg.getTimestamp());
        cv.put("is_error", msg.isError() ? 1 : 0);
        long id = db.insert("chat_messages", null, cv);
        msg.setId(id);
        return id;
    }

    public List<ChatMessage> getMessagesForConversation(String conversationId) {
        List<ChatMessage> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT id, conversation_id, role, content, source_label, attachment_summary, timestamp, is_error "
                        + "FROM chat_messages WHERE conversation_id = ? ORDER BY timestamp ASC, id ASC",
                new String[]{conversationId})) {
            while (c.moveToNext()) {
                ChatMessage m = new ChatMessage();
                m.setId(c.getLong(0));
                m.setConversationId(c.getString(1));
                m.setRole(c.getString(2));
                m.setContent(c.getString(3));
                m.setSourceLabel(c.getString(4));
                m.setAttachmentSummary(c.getString(5));
                m.setTimestamp(c.getLong(6));
                m.setError(c.getInt(7) == 1);
                list.add(m);
            }
        }
        return list;
    }

    public void clearConversation(String conversationId) {
        getWritableDatabase().delete("chat_messages", "conversation_id = ?", new String[]{conversationId});
    }

    public void clearAllConversations() {
        getWritableDatabase().delete("chat_messages", null, null);
    }

    // ---- Scan Results / Threat Reports ----

    public long insertScanResult(ScanResult result) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("target", result.getTarget());
        cv.put("scan_type", result.getScanType());
        cv.put("status", result.getStatus());
        cv.put("risk_score", result.getRiskScore());
        cv.put("indicators_json", gson.toJson(result.getIndicators()));
        cv.put("explanation", result.getExplanation());
        cv.put("recommendations_json", gson.toJson(result.getRecommendations()));
        cv.put("api_source", result.getApiSource());
        cv.put("is_demo", result.isDemo() ? 1 : 0);
        cv.put("timestamp", result.getTimestamp());
        long id = db.insert("scan_results", null, cv);
        result.setId(id);
        return id;
    }

    public List<ScanResult> getAllScanResults() {
        List<ScanResult> results = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Type listType = new TypeToken<List<String>>() {}.getType();
        try (Cursor c = db.rawQuery(
                "SELECT id, target, scan_type, status, risk_score, indicators_json, explanation, "
                        + "recommendations_json, api_source, is_demo, timestamp FROM scan_results ORDER BY timestamp DESC",
                null)) {
            while (c.moveToNext()) {
                ScanResult r = new ScanResult();
                r.setId(c.getLong(0));
                r.setTarget(c.getString(1));
                r.setScanType(c.getString(2));
                r.setStatus(c.getString(3));
                r.setRiskScore(c.getInt(4));
                List<String> inds = gson.fromJson(c.getString(5), listType);
                r.setIndicators(inds != null ? inds : new ArrayList<>());
                r.setExplanation(c.getString(6));
                List<String> recs = gson.fromJson(c.getString(7), listType);
                r.setRecommendations(recs != null ? recs : new ArrayList<>());
                r.setApiSource(c.getString(8));
                r.setDemo(c.getInt(9) == 1);
                r.setTimestamp(c.getLong(10));
                results.add(r);
            }
        }
        return results;
    }

    // ---- Security Alerts ----

    public List<SecurityAlert> getRecentAlerts() {
        List<SecurityAlert> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT id, title, description, severity, is_demo, timestamp FROM security_alerts ORDER BY timestamp DESC LIMIT 10",
                null)) {
            while (c.moveToNext()) {
                SecurityAlert a = new SecurityAlert();
                a.setId(c.getLong(0));
                a.setTitle(c.getString(1));
                a.setDescription(c.getString(2));
                a.setSeverity(c.getString(3));
                a.setDemo(c.getInt(4) == 1);
                a.setTimestamp(c.getLong(5));
                list.add(a);
            }
        }
        return list;
    }

    public void addAlert(SecurityAlert alert) {
        SQLiteDatabase db = getWritableDatabase();
        insertAlertRaw(db, alert.getTitle(), alert.getDescription(), alert.getSeverity(),
                alert.isDemo() ? 1 : 0, alert.getTimestamp());
    }

    // ---- Learning Progress ----

    public void upsertLearningProgress(LearningProgress p) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("category_id", p.getCategoryId());
        cv.put("category_title", p.getCategoryTitle());
        cv.put("completed", p.isCompleted() ? 1 : 0);
        cv.put("best_score", p.getBestScore());
        cv.put("total_questions", p.getTotalQuestions());
        cv.put("badge_name", p.getBadgeName());
        cv.put("updated_at", p.getUpdatedAt());
        db.insertWithOnConflict("learning_progress", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<LearningProgress> getAllLearningProgress() {
        List<LearningProgress> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT category_id, category_title, completed, best_score, total_questions, badge_name, updated_at "
                        + "FROM learning_progress", null)) {
            while (c.moveToNext()) {
                list.add(new LearningProgress(
                        c.getString(0),
                        c.getString(1),
                        c.getInt(2) == 1,
                        c.getInt(3),
                        c.getInt(4),
                        c.getString(5),
                        c.getLong(6)
                ));
            }
        }
        return list;
    }

    // ---- Network Known Devices Inventory ----

    public long insertNetworkDevice(NetworkDeviceNote note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("device_name", note.getDeviceName());
        cv.put("device_type", note.getDeviceType());
        cv.put("trust_note", note.getTrustNote());
        cv.put("added_at", note.getAddedAt());
        long id = db.insert("network_devices", null, cv);
        note.setId(id);
        return id;
    }

    public List<NetworkDeviceNote> getAllNetworkDevices() {
        List<NetworkDeviceNote> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT id, device_name, device_type, trust_note, added_at FROM network_devices ORDER BY added_at DESC",
                null)) {
            while (c.moveToNext()) {
                list.add(new NetworkDeviceNote(
                        c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4)
                ));
            }
        }
        return list;
    }

    public void deleteNetworkDevice(long id) {
        getWritableDatabase().delete("network_devices", "id = ?", new String[]{String.valueOf(id)});
    }
}

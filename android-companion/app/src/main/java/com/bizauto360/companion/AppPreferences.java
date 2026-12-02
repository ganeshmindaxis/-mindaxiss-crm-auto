package com.bizauto360.companion;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AppPreferences {

    private static final String PREF_NAME = "bizauto360_prefs";
    private static final String KEY_SERVER_URL = "server_url";
    private static final String KEY_API_KEY = "device_api_key";
    private static final String KEY_AUTO_SYNC = "auto_sync_enabled";
    private static final String KEY_EVENT_LOGS = "event_logs";
    private static final String KEY_LAST_SYNC_TIME = "last_sync_time";
    private static final String KEY_TEST_PHONE = "test_phone_number";
    private static final String KEY_LAST_CALL_STATE = "last_call_state";
    private static final String KEY_SAVED_NUMBER = "saved_call_number";
    private static final String KEY_LAST_INCOMING = "last_call_incoming";
    private static final String KEY_LAST_SYNCED_CALL_DATE = "last_synced_call_date";

    public static final String DEFAULT_SERVER_URL = "https://mindaxiss-crm-auto.onrender.com";

    private final SharedPreferences prefs;

    public AppPreferences(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getServerUrl() {
        return prefs.getString(KEY_SERVER_URL, DEFAULT_SERVER_URL);
    }

    public void setServerUrl(String url) {
        if (url != null) {
            url = url.trim();
            if (url.endsWith("/")) {
                url = url.substring(0, url.length() - 1);
            }
        }
        prefs.edit().putString(KEY_SERVER_URL, url).apply();
    }

    public String getApiKey() {
        return prefs.getString(KEY_API_KEY, "");
    }

    public void setApiKey(String apiKey) {
        prefs.edit().putString(KEY_API_KEY, apiKey != null ? apiKey.trim() : "").apply();
    }

    public boolean isAutoSyncEnabled() {
        return prefs.getBoolean(KEY_AUTO_SYNC, true);
    }

    public void setAutoSyncEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_SYNC, enabled).apply();
    }

    public String getLastSyncTime() {
        return prefs.getString(KEY_LAST_SYNC_TIME, "Never");
    }

    public void setLastSyncTime(String time) {
        prefs.edit().putString(KEY_LAST_SYNC_TIME, time).apply();
    }

    public String getTestPhone() {
        return prefs.getString(KEY_TEST_PHONE, "9322300446");
    }

    public void setTestPhone(String phone) {
        prefs.edit().putString(KEY_TEST_PHONE, phone != null ? phone.trim() : "").apply();
    }

    public int getLastCallState() {
        return prefs.getInt(KEY_LAST_CALL_STATE, 0);
    }

    public void setLastCallState(int state) {
        prefs.edit().putInt(KEY_LAST_CALL_STATE, state).apply();
    }

    public String getSavedNumber() {
        return prefs.getString(KEY_SAVED_NUMBER, "");
    }

    public void setSavedNumber(String number) {
        prefs.edit().putString(KEY_SAVED_NUMBER, number != null ? number : "").apply();
    }

    public boolean isLastIncoming() {
        return prefs.getBoolean(KEY_LAST_INCOMING, false);
    }

    public void setLastIncoming(boolean incoming) {
        prefs.edit().putBoolean(KEY_LAST_INCOMING, incoming).apply();
    }

    public long getLastSyncedCallDate() {
        return prefs.getLong(KEY_LAST_SYNCED_CALL_DATE, 0L);
    }

    public void setLastSyncedCallDate(long callDate) {
        prefs.edit().putLong(KEY_LAST_SYNCED_CALL_DATE, callDate).apply();
    }

    public synchronized void addLog(String message, boolean success) {
        try {
            String existing = prefs.getString(KEY_EVENT_LOGS, "[]");
            JSONArray array = new JSONArray(existing);

            JSONObject log = new JSONObject();
            String timestamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
            log.put("time", timestamp);
            log.put("message", message);
            log.put("success", success);

            JSONArray updated = new JSONArray();
            updated.put(log);
            for (int i = 0; i < Math.min(array.length(), 25); i++) {
                updated.put(array.get(i));
            }

            prefs.edit().putString(KEY_EVENT_LOGS, updated.toString()).apply();
            setLastSyncTime(timestamp);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public synchronized List<String> getLogs() {
        List<String> list = new ArrayList<>();
        try {
            String existing = prefs.getString(KEY_EVENT_LOGS, "[]");
            JSONArray array = new JSONArray(existing);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String tag = obj.optBoolean("success", true) ? "[OK]" : "[ERR]";
                list.add(tag + " " + obj.optString("time") + " - " + obj.optString("message"));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return list;
    }
}

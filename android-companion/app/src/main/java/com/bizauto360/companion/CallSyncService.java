package com.bizauto360.companion;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.database.Cursor;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.CallLog;

public class CallSyncService extends Service {

    public static final String ACTION_START_FOREGROUND = "ACTION_START_FOREGROUND";
    public static final String ACTION_PROCESS_CALL = "ACTION_PROCESS_CALL";
    public static final String EXTRA_HINT_NUMBER = "EXTRA_HINT_NUMBER";
    public static final String EXTRA_WAS_INCOMING = "EXTRA_WAS_INCOMING";

    private static final int NOTIFICATION_ID = 3601;
    private static final String CHANNEL_ID = "mindaxiss_call_channel";
    private static final Object SYNC_LOCK = new Object();

    private AppPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = new AppPreferences(this);
        createNotificationChannel(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startInForeground("MindAxiss Telephony Active", "24/7 background call sync & auto-reply active");

        if (intent != null && ACTION_PROCESS_CALL.equals(intent.getAction())) {
            String hintNumber = intent.getStringExtra(EXTRA_HINT_NUMBER);
            boolean wasIncoming = intent.getBooleanExtra(EXTRA_WAS_INCOMING, true);

            // Wait 1.5 seconds for Android OS to flush CallLog.Calls to database
            handler.postDelayed(() -> queryLatestCallAndSync(getApplicationContext(), hintNumber, wasIncoming, null), 1500);
        }

        return START_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        // Automatically restart the foreground service if the user swipes the app away from Recents
        if (prefs != null && prefs.isAutoSyncEnabled() && !prefs.getApiKey().isEmpty()) {
            try {
                Intent restartIntent = new Intent(getApplicationContext(), CallSyncService.class);
                restartIntent.setAction(ACTION_START_FOREGROUND);
                int flags = PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE;
                PendingIntent pendingIntent = PendingIntent.getService(getApplicationContext(), 3602, restartIntent, flags);
                AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                if (alarmManager != null) {
                    alarmManager.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 1200, pendingIntent);
                }
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * Reads the latest call from Android CallLog and syncs it to MindAxiss Cloud.
     * Can be invoked from CallSyncService or directly via BroadcastReceiver.goAsync() fallback.
     */
    public static void queryLatestCallAndSync(Context context, String hintNumber, boolean wasIncoming, Runnable onComplete) {
        AppPreferences prefs = new AppPreferences(context);
        if (!prefs.isAutoSyncEnabled() || prefs.getApiKey().isEmpty()) {
            if (onComplete != null) onComplete.run();
            return;
        }

        String phoneNumber = hintNumber != null ? hintNumber : "";
        String callerName = "Unknown";
        String callType = wasIncoming ? "MISSED" : "OUTGOING";
        int duration = 0;
        long callDate = 0L;

        try {
            ContentResolver cr = context.getContentResolver();
            String[] projection = new String[]{
                    CallLog.Calls.NUMBER,
                    CallLog.Calls.CACHED_NAME,
                    CallLog.Calls.TYPE,
                    CallLog.Calls.DURATION,
                    CallLog.Calls.DATE
            };

            try (Cursor cursor = cr.query(
                    CallLog.Calls.CONTENT_URI,
                    projection,
                    null,
                    null,
                    CallLog.Calls.DATE + " DESC"
            )) {
                if (cursor != null && cursor.moveToFirst()) {
                    int numberIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER);
                    int nameIdx = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME);
                    int typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE);
                    int durIdx = cursor.getColumnIndex(CallLog.Calls.DURATION);
                    int dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE);

                    if (dateIdx >= 0) {
                        callDate = cursor.getLong(dateIdx);
                    }
                    if (numberIdx >= 0 && cursor.getString(numberIdx) != null) {
                        phoneNumber = cursor.getString(numberIdx);
                    }
                    if (nameIdx >= 0 && cursor.getString(nameIdx) != null) {
                        callerName = cursor.getString(nameIdx);
                    }
                    if (durIdx >= 0) {
                        duration = cursor.getInt(durIdx);
                    }
                    if (typeIdx >= 0) {
                        int rawType = cursor.getInt(typeIdx);
                        switch (rawType) {
                            case CallLog.Calls.INCOMING_TYPE:
                                callType = "INCOMING";
                                break;
                            case CallLog.Calls.OUTGOING_TYPE:
                                callType = "OUTGOING";
                                break;
                            case CallLog.Calls.MISSED_TYPE:
                            case 5: // REJECTED_TYPE
                                callType = "MISSED";
                                break;
                            default:
                                callType = duration > 0 ? "INCOMING" : "MISSED";
                        }
                    }
                }
            }
        } catch (SecurityException se) {
            prefs.addLog("CallLog permission denied: " + se.getMessage(), false);
        } catch (Exception e) {
            prefs.addLog("CallLog query error: " + e.getMessage(), false);
        }

        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            if (onComplete != null) onComplete.run();
            return;
        }

        // Deduplicate exact same CallLog entry atomically across receiver/service threads
        synchronized (SYNC_LOCK) {
            if (callDate > 0L && callDate == prefs.getLastSyncedCallDate()) {
                if (onComplete != null) onComplete.run();
                return;
            }
            if (callDate > 0L) {
                prefs.setLastSyncedCallDate(callDate);
            }
        }

        final String finalPhone = phoneNumber;
        final String finalName = callerName;
        final String finalType = callType;
        final int finalDuration = duration;

        String serverUrl = prefs.getServerUrl();
        String apiKey = prefs.getApiKey();

        ApiClient apiClient = new ApiClient();
        apiClient.syncCall(serverUrl, apiKey, finalPhone, finalName, finalType, finalDuration,
                "Auto-synced from MindAxiss Companion", new ApiClient.ApiCallback() {
                    @Override
                    public void onSuccess(String responseBody) {
                        prefs.addLog(finalType + " call from " + finalPhone + " synced. Auto-message triggered.", true);
                        showNotification(context, "Auto-Message Triggered", finalType + " call from " + finalPhone + " synced.");

                        try {
                            org.json.JSONObject root = new org.json.JSONObject(responseBody);
                            org.json.JSONObject data = root.optJSONObject("data");
                            if (data != null && data.optBoolean("sendSimSms", false)) {
                                String smsText = data.optString("autoReplySms", "");
                                if (!smsText.isEmpty()) {
                                    SmsSender.sendSms(context, prefs, finalPhone, smsText);
                                }
                            }
                        } catch (Exception ex) {
                            prefs.addLog("Could not dispatch SIM SMS: " + ex.getMessage(), false);
                        } finally {
                            if (onComplete != null) onComplete.run();
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        prefs.addLog("Sync failed for " + finalPhone + ": " + errorMessage, false);
                        if (onComplete != null) onComplete.run();
                    }
                });
    }

    private void startInForeground(String title, String text) {
        Notification notification = buildNotification(title, text);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private Notification buildNotification(String title, String text) {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(this, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this);
        }

        return builder
                .setContentTitle(title)
                .setContentText(text)
                .setSmallIcon(android.R.drawable.sym_call_incoming)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    public static void showNotification(Context context, String title, String text) {
        createNotificationChannel(context);
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            Notification.Builder builder;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                builder = new Notification.Builder(context, CHANNEL_ID);
            } else {
                builder = new Notification.Builder(context);
            }

            Notification n = builder
                    .setContentTitle(title)
                    .setContentText(text)
                    .setSmallIcon(android.R.drawable.stat_notify_chat)
                    .setAutoCancel(true)
                    .build();
            manager.notify((int) System.currentTimeMillis(), n);
        }
    }

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "MindAxiss Telephony Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Background monitoring of phone calls for MindAxiss automations");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

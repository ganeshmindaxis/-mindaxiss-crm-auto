package com.bizauto360.companion;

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
import android.provider.CallLog;

public class CallSyncService extends Service {

    public static final String ACTION_START_FOREGROUND = "ACTION_START_FOREGROUND";
    public static final String ACTION_PROCESS_CALL = "ACTION_PROCESS_CALL";
    public static final String EXTRA_HINT_NUMBER = "EXTRA_HINT_NUMBER";
    public static final String EXTRA_WAS_INCOMING = "EXTRA_WAS_INCOMING";

    private static final int NOTIFICATION_ID = 3601;
    private static final String CHANNEL_ID = "bizauto360_channel";

    private AppPreferences prefs;
    private ApiClient apiClient;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = new AppPreferences(this);
        apiClient = new ApiClient();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startInForeground("BizAuto360 Telephony Hub Active", "Monitoring calls for automatic post-call follow-ups");

        if (intent != null && ACTION_PROCESS_CALL.equals(intent.getAction())) {
            String hintNumber = intent.getStringExtra(EXTRA_HINT_NUMBER);
            boolean wasIncoming = intent.getBooleanExtra(EXTRA_WAS_INCOMING, true);

            // Wait 1.5 seconds for Android OS to flush CallLog.Calls to database
            handler.postDelayed(() -> readLatestCallAndSync(hintNumber, wasIncoming), 1500);
        }

        return START_STICKY;
    }

    private void readLatestCallAndSync(String hintNumber, boolean wasIncoming) {
        String phoneNumber = hintNumber != null ? hintNumber : "";
        String callerName = "Unknown";
        String callType = wasIncoming ? "MISSED" : "OUTGOING";
        int duration = 0;

        try {
            ContentResolver cr = getContentResolver();
            String[] projection = new String[]{
                    CallLog.Calls.NUMBER,
                    CallLog.Calls.CACHED_NAME,
                    CallLog.Calls.TYPE,
                    CallLog.Calls.DURATION,
                    CallLog.Calls.DATE
            };

            Cursor cursor = cr.query(
                    CallLog.Calls.CONTENT_URI,
                    projection,
                    null,
                    null,
                    CallLog.Calls.DATE + " DESC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                int numberIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER);
                int nameIdx = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME);
                int typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE);
                int durIdx = cursor.getColumnIndex(CallLog.Calls.DURATION);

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
                cursor.close();
            }
        } catch (SecurityException se) {
            prefs.addLog("CallLog permission denied: " + se.getMessage(), false);
        } catch (Exception e) {
            prefs.addLog("CallLog query error: " + e.getMessage(), false);
        }

        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return;
        }

        final String finalPhone = phoneNumber;
        final String finalName = callerName;
        final String finalType = callType;
        final int finalDuration = duration;

        String serverUrl = prefs.getServerUrl();
        String apiKey = prefs.getApiKey();

        if (apiKey.isEmpty()) {
            prefs.addLog("Cannot sync call: Device API Key not configured", false);
            return;
        }

        apiClient.syncCall(serverUrl, apiKey, finalPhone, finalName, finalType, finalDuration,
                "Auto-synced from Android Companion", new ApiClient.ApiCallback() {
                    @Override
                    public void onSuccess(String responseBody) {
                        prefs.addLog(finalType + " call from " + finalPhone + " synced. Auto-message triggered.", true);
                        showNotification("Auto-Message Triggered", finalType + " call from " + finalPhone + " synced.");

                        // Option 1: Automatic Phone SIM SMS Dispatch (Zero API Cost)
                        try {
                            org.json.JSONObject root = new org.json.JSONObject(responseBody);
                            org.json.JSONObject data = root.optJSONObject("data");
                            if (data != null && data.optBoolean("sendSimSms", false)) {
                                String smsText = data.optString("autoReplySms", "");
                                if (!smsText.isEmpty()) {
                                    SmsSender.sendSms(CallSyncService.this, prefs, finalPhone, smsText);
                                }
                            }
                        } catch (Exception ex) {
                            prefs.addLog("Could not dispatch SIM SMS: " + ex.getMessage(), false);
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        prefs.addLog("Sync failed for " + finalPhone + ": " + errorMessage, false);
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
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0)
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

    private void showNotification(String title, String text) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            Notification.Builder builder;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                builder = new Notification.Builder(this, CHANNEL_ID);
            } else {
                builder = new Notification.Builder(this);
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

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "BizAuto360 Companion Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Background monitoring of phone calls for business automations");
            NotificationManager manager = getSystemService(NotificationManager.class);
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

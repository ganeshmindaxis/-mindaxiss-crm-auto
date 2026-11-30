package com.bizauto360.companion;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.telephony.TelephonyManager;
import android.util.Log;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CallReceiver extends BroadcastReceiver {

    private static final String TAG = "BizAutoCallReceiver";
    private static int lastState = TelephonyManager.CALL_STATE_IDLE;
    private static long callStartTime = 0;
    private static boolean isIncoming = false;
    private static String savedNumber = "";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() == null) return;

        if (intent.getAction().equals(Intent.ACTION_BOOT_COMPLETED)) {
            // Restart background service on boot
            CallSyncService.startService(context);
            return;
        }

        if (intent.getAction().equals("android.intent.action.PHONE_STATE")) {
            String stateStr = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
            String number = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
            if (number != null && !number.isEmpty()) {
                savedNumber = number;
            }

            int state = TelephonyManager.CALL_STATE_IDLE;
            if (TelephonyManager.EXTRA_STATE_RINGING.equals(stateStr)) {
                state = TelephonyManager.CALL_STATE_RINGING;
            } else if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(stateStr)) {
                state = TelephonyManager.CALL_STATE_OFFHOOK;
            }

            onCustomCallStateChanged(context, state, savedNumber);
        }
    }

    private void onCustomCallStateChanged(Context context, int state, String number) {
        if (lastState == state) {
            return;
        }

        switch (state) {
            case TelephonyManager.CALL_STATE_RINGING:
                isIncoming = true;
                callStartTime = System.currentTimeMillis();
                savedNumber = number;
                Log.d(TAG, "Incoming call ringing from: " + number);
                break;

            case TelephonyManager.CALL_STATE_OFFHOOK:
                if (lastState != TelephonyManager.CALL_STATE_RINGING) {
                    isIncoming = false;
                    callStartTime = System.currentTimeMillis();
                    Log.d(TAG, "Outgoing call started to: " + number);
                }
                break;

            case TelephonyManager.CALL_STATE_IDLE:
                if (lastState == TelephonyManager.CALL_STATE_RINGING) {
                    // Ringing but never answered -> Missed Call
                    Log.d(TAG, "Missed call from: " + savedNumber);
                    syncCallToServer(context, savedNumber, "MISSED", 0);
                } else if (isIncoming) {
                    // Incoming call answered and hung up
                    long duration = (System.currentTimeMillis() - callStartTime) / 1000;
                    Log.d(TAG, "Incoming call completed. Duration: " + duration + "s");
                    syncCallToServer(context, savedNumber, "INCOMING", duration);
                } else {
                    // Outgoing call ended
                    long duration = (System.currentTimeMillis() - callStartTime) / 1000;
                    Log.d(TAG, "Outgoing call completed. Duration: " + duration + "s");
                    syncCallToServer(context, savedNumber, "OUTGOING", duration);
                }
                break;
        }
        lastState = state;
    }

    private void syncCallToServer(Context context, String number, String callType, long duration) {
        if (number == null || number.isEmpty()) {
            number = "Unknown Caller";
        }

        SharedPreferences prefs = context.getSharedPreferences("BizAutoPrefs", Context.MODE_PRIVATE);
        String baseUrl = prefs.getString("server_url", "http://10.0.2.2:8080");
        String apiKey = prefs.getString("api_key", "");

        if (apiKey.isEmpty()) {
            Log.w(TAG, "Cannot sync call: Device API Key is not configured.");
            return;
        }

        CallLogRequest request = new CallLogRequest(number, callType, duration, System.currentTimeMillis());
        ApiService apiService = RetrofitClient.getApiService(baseUrl);

        apiService.logCallEvent(apiKey, request).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                if (response.isSuccessful()) {
                    Log.i(TAG, "Call event successfully uploaded to BizAuto360 SaaS!");
                    prefs.edit().putLong("last_sync_time", System.currentTimeMillis()).apply();
                } else {
                    Log.e(TAG, "Server rejected call event upload with HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                Log.e(TAG, "Network failure syncing call event: " + t.getMessage());
            }
        });
    }
}

package com.bizauto360.companion;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telephony.TelephonyManager;

public class CallReceiver extends BroadcastReceiver {

    private static int lastState = TelephonyManager.CALL_STATE_IDLE;
    private static String savedNumber = "";
    private static boolean isIncoming = false;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(intent.getAction())) {
            return;
        }

        AppPreferences prefs = new AppPreferences(context);
        if (!prefs.isAutoSyncEnabled() || prefs.getApiKey().isEmpty()) {
            return;
        }

        String stateStr = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
        String number = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);

        int state = TelephonyManager.CALL_STATE_IDLE;
        if (TelephonyManager.EXTRA_STATE_RINGING.equals(stateStr)) {
            state = TelephonyManager.CALL_STATE_RINGING;
        } else if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(stateStr)) {
            state = TelephonyManager.CALL_STATE_OFFHOOK;
        } else if (TelephonyManager.EXTRA_STATE_IDLE.equals(stateStr)) {
            state = TelephonyManager.CALL_STATE_IDLE;
        }

        onCallStateChanged(context, state, number);
    }

    private void onCallStateChanged(Context context, int state, String number) {
        if (lastState == state) {
            return;
        }

        switch (state) {
            case TelephonyManager.CALL_STATE_RINGING:
                isIncoming = true;
                savedNumber = number;
                break;

            case TelephonyManager.CALL_STATE_OFFHOOK:
                if (lastState != TelephonyManager.CALL_STATE_RINGING) {
                    isIncoming = false;
                }
                break;

            case TelephonyManager.CALL_STATE_IDLE:
                // Call just ended or was missed/rejected
                Intent serviceIntent = new Intent(context, CallSyncService.class);
                serviceIntent.setAction(CallSyncService.ACTION_PROCESS_CALL);
                serviceIntent.putExtra(CallSyncService.EXTRA_HINT_NUMBER, savedNumber);
                serviceIntent.putExtra(CallSyncService.EXTRA_WAS_INCOMING, isIncoming);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent);
                } else {
                    context.startService(serviceIntent);
                }

                // Reset
                isIncoming = false;
                savedNumber = "";
                break;
        }

        lastState = state;
    }
}

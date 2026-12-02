package com.bizauto360.companion;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telephony.TelephonyManager;

import java.util.concurrent.Executors;

public class CallReceiver extends BroadcastReceiver {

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

        onCallStateChanged(context, prefs, state, number);
    }

    private void onCallStateChanged(Context context, AppPreferences prefs, int state, String number) {
        int lastState = prefs.getLastCallState();
        String savedNumber = prefs.getSavedNumber();
        boolean isIncoming = prefs.isLastIncoming();

        if (state == TelephonyManager.CALL_STATE_RINGING) {
            prefs.setLastIncoming(true);
            if (number != null && !number.isEmpty()) {
                prefs.setSavedNumber(number);
            }
            prefs.setLastCallState(state);
            return;
        }

        if (state == TelephonyManager.CALL_STATE_OFFHOOK) {
            if (lastState != TelephonyManager.CALL_STATE_RINGING) {
                prefs.setLastIncoming(false);
            }
            prefs.setLastCallState(state);
            return;
        }

        if (state == TelephonyManager.CALL_STATE_IDLE) {
            prefs.setLastCallState(state);
            prefs.setLastIncoming(false);
            prefs.setSavedNumber("");

            // Try starting the Foreground Service first
            boolean serviceStarted = false;
            try {
                Intent serviceIntent = new Intent(context, CallSyncService.class);
                serviceIntent.setAction(CallSyncService.ACTION_PROCESS_CALL);
                serviceIntent.putExtra(CallSyncService.EXTRA_HINT_NUMBER, savedNumber);
                serviceIntent.putExtra(CallSyncService.EXTRA_WAS_INCOMING, isIncoming || lastState == TelephonyManager.CALL_STATE_IDLE);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent);
                } else {
                    context.startService(serviceIntent);
                }
                serviceStarted = true;
            } catch (Exception ignored) {
                // Android 12+ may throw ForegroundServiceStartNotAllowedException when app is closed & battery restricted
                serviceStarted = false;
            }

            if (!serviceStarted) {
                // Direct background fallback via BroadcastReceiver.goAsync() so calls ALWAYS sync even if app is closed!
                final PendingResult pendingResult = goAsync();
                final boolean incomingHint = isIncoming || lastState == TelephonyManager.CALL_STATE_IDLE;
                Executors.newSingleThreadExecutor().execute(() -> {
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException ignored) {
                    }
                    CallSyncService.queryLatestCallAndSync(context.getApplicationContext(), savedNumber, incomingHint, () -> {
                        try {
                            pendingResult.finish();
                        } catch (Exception ignored) {
                        }
                    });
                });
            }
        }
    }
}

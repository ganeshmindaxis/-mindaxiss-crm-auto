package com.bizauto360.companion;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
                "android.intent.action.QUICKBOOT_POWERON".equals(action) ||
                Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {

            AppPreferences prefs = new AppPreferences(context);
            if (prefs.isAutoSyncEnabled() && !prefs.getApiKey().isEmpty()) {
                try {
                    Intent serviceIntent = new Intent(context, CallSyncService.class);
                    serviceIntent.setAction(CallSyncService.ACTION_START_FOREGROUND);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent);
                    } else {
                        context.startService(serviceIntent);
                    }
                    prefs.addLog("Companion service auto-started (" + action + ")", true);
                } catch (Exception e) {
                    prefs.addLog("Boot auto-start deferred (CallReceiver still active): " + e.getMessage(), false);
                }
            }
        }
    }
}

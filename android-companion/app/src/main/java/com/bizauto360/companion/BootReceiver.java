package com.bizauto360.companion;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()) ||
                "android.intent.action.QUICKBOOT_POWERON".equals(intent.getAction())) {

            AppPreferences prefs = new AppPreferences(context);
            if (prefs.isAutoSyncEnabled() && !prefs.getApiKey().isEmpty()) {
                Intent serviceIntent = new Intent(context, CallSyncService.class);
                serviceIntent.setAction(CallSyncService.ACTION_START_FOREGROUND);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent);
                } else {
                    context.startService(serviceIntent);
                }
                prefs.addLog("Companion service auto-started on phone boot", true);
            }
        }
    }
}

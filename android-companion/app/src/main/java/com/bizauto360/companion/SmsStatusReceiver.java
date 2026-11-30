package com.bizauto360.companion;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsManager;

public class SmsStatusReceiver extends BroadcastReceiver {

    public static final String ACTION_SMS_SENT = "com.bizauto360.companion.ACTION_SMS_SENT";
    public static final String EXTRA_PHONE = "EXTRA_PHONE";

    @Override
    public void onReceive(Context context, Intent intent) {
        String phone = intent.getStringExtra(EXTRA_PHONE);
        if (phone == null) phone = "caller";

        AppPreferences prefs = new AppPreferences(context);
        int resultCode = getResultCode();

        if (resultCode == Activity.RESULT_OK) {
            prefs.addLog("✓ SIM SMS delivered to cell network for " + phone, true);
        } else {
            String reason = "Error code " + resultCode;
            if (resultCode == SmsManager.RESULT_ERROR_GENERIC_FAILURE) {
                reason = "Carrier Generic Failure (Check SIM balance / active SMS pack)";
            } else if (resultCode == SmsManager.RESULT_ERROR_NO_SERVICE) {
                reason = "No cellular network service";
            } else if (resultCode == SmsManager.RESULT_ERROR_RADIO_OFF) {
                reason = "Cellular radio off / Airplane mode";
            } else if (resultCode == SmsManager.RESULT_ERROR_LIMIT_EXCEEDED) {
                reason = "Android OS SMS limit reached";
            }
            prefs.addLog("✗ SIM SMS delivery failed for " + phone + ": " + reason, false);
        }
    }
}

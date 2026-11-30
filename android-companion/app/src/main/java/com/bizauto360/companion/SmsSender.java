package com.bizauto360.companion;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telephony.SmsManager;
import android.telephony.SubscriptionManager;
import java.util.ArrayList;

public class SmsSender {

    public static boolean sendSms(Context context, AppPreferences prefs, String phoneNumber, String message) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty() || message == null || message.trim().isEmpty()) {
            if (prefs != null) prefs.addLog("Cannot send SMS: Empty phone or message", false);
            return false;
        }

        // Clean and normalize phone number for domestic Indian networks
        String cleanPhone = phoneNumber.replaceAll("[^0-9+]", "").trim();
        String destPhone = cleanPhone;

        // In India, sending SMS to +91 is often blocked as international ISD by prepaid SIMs.
        // Normalizing to standard 10-digit domestic format guarantees delivery via free daily SMS quota.
        if (cleanPhone.startsWith("+91") && cleanPhone.length() == 13) {
            destPhone = cleanPhone.substring(3);
        } else if (cleanPhone.startsWith("91") && cleanPhone.length() == 12) {
            destPhone = cleanPhone.substring(2);
        } else if (cleanPhone.startsWith("0") && cleanPhone.length() == 11) {
            destPhone = cleanPhone.substring(1);
        }

        try {
            SmsManager smsManager = null;

            // 1. Resolve for default active SMS subscription (Dual-SIM safe on Samsung/Android 12-14)
            try {
                int subId = SubscriptionManager.getDefaultSmsSubscriptionId();
                if (subId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
                    smsManager = SmsManager.getSmsManagerForSubscriptionId(subId);
                }
            } catch (Throwable ignored) {}

            // 2. Try context system service on Android 12+ (API 31+)
            if (smsManager == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    smsManager = context.getSystemService(SmsManager.class);
                } catch (Throwable ignored) {}
            }

            // 3. Fallback to default SmsManager singleton
            if (smsManager == null) {
                smsManager = SmsManager.getDefault();
            }

            if (smsManager == null) {
                if (prefs != null) prefs.addLog("✗ Telephony error: SmsManager could not be initialized", false);
                return false;
            }

            // Prepare Sent PendingIntent with SmsStatusReceiver for delivery confirmation
            Intent sentIntent = new Intent(context, SmsStatusReceiver.class);
            sentIntent.setAction(SmsStatusReceiver.ACTION_SMS_SENT);
            sentIntent.putExtra(SmsStatusReceiver.EXTRA_PHONE, destPhone);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent pi = PendingIntent.getBroadcast(
                    context,
                    (int) (System.currentTimeMillis() & 0xfffffff),
                    sentIntent,
                    flags
            );

            ArrayList<String> parts = smsManager.divideMessage(message);
            if (parts.size() <= 1) {
                smsManager.sendTextMessage(destPhone, null, message, pi, null);
            } else {
                ArrayList<PendingIntent> sentIntents = new ArrayList<>();
                for (int i = 0; i < parts.size(); i++) {
                    sentIntents.add(pi);
                }
                smsManager.sendMultipartTextMessage(destPhone, null, parts, sentIntents, null);
            }

            if (prefs != null) {
                prefs.addLog("✓ SIM SMS dispatched to " + destPhone + " (" + parts.size() + " parts via SIM card)", true);
            }
            return true;
        } catch (SecurityException se) {
            if (prefs != null) prefs.addLog("✗ SMS Permission missing: " + se.getMessage(), false);
            return false;
        } catch (Exception e) {
            if (prefs != null) prefs.addLog("✗ Failed to dispatch SIM SMS to " + destPhone + ": " + e.getMessage(), false);
            return false;
        }
    }
}

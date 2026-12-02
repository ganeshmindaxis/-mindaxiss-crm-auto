package com.bizauto360.companion;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final int PERMISSION_REQ_CODE = 1001;

    private TextView tvStatusBadge;
    private Switch switchAutoSync;
    private EditText etServerUrl;
    private EditText etApiKey;
    private EditText etTestPhoneNumber;
    private Button btnTestConnection;
    private TextView tvPermissionsStatus;
    private Button btnGrantPermissions;
    private TextView tvBackgroundStatus;
    private Button btnBackgroundSetup;
    private Button btnSimulateCall;
    private Button btnTestSimSms;
    private TextView tvEventLogs;

    private AppPreferences prefs;
    private ApiClient apiClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = new AppPreferences(this);
        apiClient = new ApiClient();

        initViews();
        loadSavedSettings();
        checkPermissions();
        updateLogsDisplay();
        startCompanionService();
    }

    private void initViews() {
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        switchAutoSync = findViewById(R.id.switchAutoSync);
        etServerUrl = findViewById(R.id.etServerUrl);
        etApiKey = findViewById(R.id.etApiKey);
        etTestPhoneNumber = findViewById(R.id.etTestPhoneNumber);
        btnTestConnection = findViewById(R.id.btnTestConnection);
        tvPermissionsStatus = findViewById(R.id.tvPermissionsStatus);
        btnGrantPermissions = findViewById(R.id.btnGrantPermissions);
        tvBackgroundStatus = findViewById(R.id.tvBackgroundStatus);
        btnBackgroundSetup = findViewById(R.id.btnBackgroundSetup);
        btnSimulateCall = findViewById(R.id.btnSimulateCall);
        btnTestSimSms = findViewById(R.id.btnTestSimSms);
        tvEventLogs = findViewById(R.id.tvEventLogs);

        switchAutoSync.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setAutoSyncEnabled(isChecked);
            updateStatusBadge();
            if (isChecked) {
                startCompanionService();
            }
        });

        btnTestConnection.setOnClickListener(v -> handleTestConnection());
        btnGrantPermissions.setOnClickListener(v -> requestRequiredPermissions());
        btnBackgroundSetup.setOnClickListener(v -> openAlwaysOnBackgroundSettings());
        btnSimulateCall.setOnClickListener(v -> handleSimulateCall());
        btnTestSimSms.setOnClickListener(v -> handleTestSimSms());
    }

    private void loadSavedSettings() {
        etServerUrl.setText(prefs.getServerUrl());
        etApiKey.setText(prefs.getApiKey());
        etTestPhoneNumber.setText(prefs.getTestPhone());
        switchAutoSync.setChecked(prefs.isAutoSyncEnabled());
        updateStatusBadge();
    }

    private void saveSettings() {
        String url = etServerUrl.getText().toString().trim();
        String key = etApiKey.getText().toString().trim();
        String testPhone = etTestPhoneNumber.getText().toString().trim();
        prefs.setServerUrl(url);
        prefs.setApiKey(key);
        if (!testPhone.isEmpty()) {
            prefs.setTestPhone(testPhone);
        }
    }

    private void updateStatusBadge() {
        String key = prefs.getApiKey();
        boolean enabled = prefs.isAutoSyncEnabled();

        if (key.isEmpty()) {
            tvStatusBadge.setText("STATUS: SETUP REQUIRED (ADD API KEY)");
            tvStatusBadge.setTextColor(getColor(R.color.amber_500));
        } else if (!enabled) {
            tvStatusBadge.setText("STATUS: PAUSED");
            tvStatusBadge.setTextColor(getColor(R.color.rose_500));
        } else {
            tvStatusBadge.setText("STATUS: ACTIVE & SYNCING");
            tvStatusBadge.setTextColor(getColor(R.color.emerald_500));
        }
    }

    private void handleTestConnection() {
        saveSettings();
        String url = prefs.getServerUrl();
        String key = prefs.getApiKey();

        if (key.isEmpty()) {
            Toast.makeText(this, "Please enter your Device API Key first", Toast.LENGTH_SHORT).show();
            return;
        }

        btnTestConnection.setEnabled(false);
        btnTestConnection.setText("Pinging MindAxiss Cloud...");

        apiClient.ping(url, key, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                runOnUiThread(() -> {
                    btnTestConnection.setEnabled(true);
                    btnTestConnection.setText("Save & Test Cloud Connection");
                    prefs.addLog("Ping successful! Connected to MindAxiss cloud hub.", true);
                    updateLogsDisplay();
                    updateStatusBadge();
                    Toast.makeText(MainActivity.this, "Connected successfully to MindAxiss!", Toast.LENGTH_LONG).show();
                    startCompanionService();
                });
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> {
                    btnTestConnection.setEnabled(true);
                    btnTestConnection.setText("Save & Test Cloud Connection");
                    prefs.addLog("Connection failed: " + errorMessage, false);
                    updateLogsDisplay();
                    Toast.makeText(MainActivity.this, "Connection failed: " + errorMessage, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void handleSimulateCall() {
        saveSettings();
        String url = prefs.getServerUrl();
        String key = prefs.getApiKey();


        btnSimulateCall.setEnabled(false);
        btnSimulateCall.setText("Sending Test Event...");

        String inputPhone = etTestPhoneNumber.getText().toString().trim();
        if (inputPhone.isEmpty()) {
            inputPhone = prefs.getTestPhone();
        }
        final String testPhone = (inputPhone.startsWith("+") || inputPhone.length() != 10) ? inputPhone : "+91" + inputPhone;
        String testCallerName = "Test Demo Lead";

        apiClient.syncCall(url, key, testPhone, testCallerName, "MISSED", 0,
                "Manual test sync from Companion UI", new ApiClient.ApiCallback() {
                    @Override
                    public void onSuccess(String responseBody) {
                        runOnUiThread(() -> {
                            btnSimulateCall.setEnabled(true);
                            btnSimulateCall.setText("⚡ Send Test Missed Call Event");
                            prefs.addLog("Test MISSED call (" + testPhone + ") dispatched. Auto-message triggered!", true);

                            // Option 1: Trigger test SIM SMS if enabled
                            try {
                                org.json.JSONObject root = new org.json.JSONObject(responseBody);
                                org.json.JSONObject data = root.optJSONObject("data");
                                if (data != null && data.optBoolean("sendSimSms", false)) {
                                    String smsText = data.optString("autoReplySms", "");
                                    if (!smsText.isEmpty()) {
                                        SmsSender.sendSms(MainActivity.this, prefs, testPhone, smsText);
                                    }
                                }
                            } catch (Exception ignored) {
                            }

                            updateLogsDisplay();
                            Toast.makeText(MainActivity.this, "Missed call synced! Check WhatsApp & SMS.", Toast.LENGTH_LONG).show();
                        });
                    }

                    @Override
                    public void onError(String errorMessage) {
                        runOnUiThread(() -> {
                            btnSimulateCall.setEnabled(true);
                            btnSimulateCall.setText("⚡ Send Test Missed Call Event");
                            prefs.addLog("Test sync failed: " + errorMessage, false);
                            updateLogsDisplay();
                            Toast.makeText(MainActivity.this, "Test failed: " + errorMessage, Toast.LENGTH_LONG).show();
                        });
                    }
                });
    }

    private void handleTestSimSms() {
        if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Please grant SMS permission first", Toast.LENGTH_SHORT).show();
            requestRequiredPermissions();
            return;
        }

        String inputNumber = etTestPhoneNumber.getText().toString().trim();
        if (inputNumber.isEmpty()) {
            inputNumber = prefs.getTestPhone();
        }
        String targetNumber = inputNumber;
        String testMessage = "Namaste! This is a test SMS from BizAuto360 Companion via SIM card (Zero Cost). Your automatic SMS is working!";

        prefs.addLog("Testing direct SIM SMS to " + targetNumber + "...", true);
        boolean dispatched = SmsSender.sendSms(this, prefs, targetNumber, testMessage);
        if (dispatched) {
            Toast.makeText(this, "Test SIM SMS dispatched! Check your SMS inbox.", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Could not send SMS. Check logs.", Toast.LENGTH_LONG).show();
        }
        updateLogsDisplay();
    }

    private void checkPermissions() {
        boolean stateGranted = checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED;
        boolean logGranted = checkSelfPermission(Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED;
        boolean smsGranted = checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;

        if (stateGranted && logGranted && smsGranted) {
            tvPermissionsStatus.setText("✓ Phone, Call Log & SMS Permissions: Active & Granted");
            tvPermissionsStatus.setTextColor(getColor(R.color.emerald_500));
            btnGrantPermissions.setText("Permissions Configured");
            btnGrantPermissions.setEnabled(false);
        } else {
            tvPermissionsStatus.setText("⚠ Call detection & Auto-SMS require Phone, Call Log & SMS permissions.");
            tvPermissionsStatus.setTextColor(getColor(R.color.amber_500));
            btnGrantPermissions.setText("Grant Required Permissions");
            btnGrantPermissions.setEnabled(true);
        }

        checkBackgroundOptimizationStatus();
    }

    private void checkBackgroundOptimizationStatus() {
        boolean batteryUnrestricted = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            batteryUnrestricted = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
        }

        if (batteryUnrestricted) {
            tvBackgroundStatus.setText("✓ 24/7 Background Battery: Unrestricted (Works Even When Closed)");
            tvBackgroundStatus.setTextColor(getColor(R.color.emerald_500));
            btnBackgroundSetup.setText("Open Autostart / App Battery Settings");
        } else {
            tvBackgroundStatus.setText("⚠ Battery Restricted: Tap below & choose 'Allow / Don't Optimize' for 24/7 sync");
            tvBackgroundStatus.setTextColor(getColor(R.color.amber_500));
            btnBackgroundSetup.setText("Enable 24/7 Background Sync (Always-On)");
        }
    }

    private void openAlwaysOnBackgroundSettings() {
        boolean promptedBattery = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                try {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                    promptedBattery = true;
                } catch (Exception ignored) {
                }
            }
        }

        if (!promptedBattery) {
            // Try common OEM Autostart settings (Xiaomi, Oppo, Realme, Vivo, OnePlus), then fallback to App Details
            Intent[] oemIntents = new Intent[]{
                    new Intent().setClassName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
                    new Intent().setClassName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
                    new Intent().setClassName("com.oplus.safecenter", "com.oplus.safecenter.permission.startup.StartupAppListActivity"),
                    new Intent().setClassName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"),
                    new Intent().setClassName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"),
                    new Intent().setClassName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")
            };
            boolean opened = false;
            for (Intent oem : oemIntents) {
                try {
                    if (getPackageManager().resolveActivity(oem, PackageManager.MATCH_DEFAULT_ONLY) != null) {
                        startActivity(oem);
                        opened = true;
                        break;
                    }
                } catch (Exception ignored) {
                }
            }
            if (!opened) {
                Intent appDetails = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                appDetails.setData(Uri.parse("package:" + getPackageName()));
                startActivity(appDetails);
            }
            Toast.makeText(this, "Enable 'Auto-launch / Allow background activity' once for 24/7 sync", Toast.LENGTH_LONG).show();
        }
    }

    private void requestRequiredPermissions() {
        List<String> list = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            list.add(Manifest.permission.READ_PHONE_STATE);
        }
        if (checkSelfPermission(Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            list.add(Manifest.permission.READ_CALL_LOG);
        }
        if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            list.add(Manifest.permission.SEND_SMS);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                list.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }

        if (!list.isEmpty()) {
            requestPermissions(list.toArray(new String[0]), PERMISSION_REQ_CODE);
        }

        requestBatteryOptimizationExemption();
    }

    private void requestBatteryOptimizationExemption() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                try {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQ_CODE) {
            checkPermissions();
            startCompanionService();
        }
    }

    private void startCompanionService() {
        if (prefs.isAutoSyncEnabled() && !prefs.getApiKey().isEmpty()) {
            try {
                Intent serviceIntent = new Intent(this, CallSyncService.class);
                serviceIntent.setAction(CallSyncService.ACTION_START_FOREGROUND);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent);
                } else {
                    startService(serviceIntent);
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void updateLogsDisplay() {
        List<String> logs = prefs.getLogs();
        if (logs.isEmpty()) {
            tvEventLogs.setText("No events recorded yet.\nConnect with your API Key and place a call to test automatic sync.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String log : logs) {
                sb.append(log).append("\n\n");
            }
            tvEventLogs.setText(sb.toString().trim());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkPermissions();
        updateLogsDisplay();
    }
}

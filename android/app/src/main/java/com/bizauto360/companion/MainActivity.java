package com.bizauto360.companion;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQ_CODE = 101;
    private EditText etServerUrl, etApiKey;
    private TextView tvLastSync, tvServiceStatus;
    private Button btnSave;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("BizAutoPrefs", Context.MODE_PRIVATE);

        etServerUrl = findViewById(R.id.etServerUrl);
        etApiKey = findViewById(R.id.etApiKey);
        tvLastSync = findViewById(R.id.tvLastSync);
        tvServiceStatus = findViewById(R.id.tvServiceStatus);
        btnSave = findViewById(R.id.btnSaveConfig);

        loadSavedConfig();
        requestTelephonyPermissions();

        btnSave.setOnClickListener(v -> saveConfigAndStart());
    }

    private void loadSavedConfig() {
        String url = prefs.getString("server_url", "http://10.0.2.2:8080");
        String key = prefs.getString("api_key", "");
        long lastSync = prefs.getLong("last_sync_time", 0);

        etServerUrl.setText(url);
        etApiKey.setText(key);

        if (lastSync > 0) {
            tvLastSync.setText("Last Synced Call: " + new Date(lastSync).toString());
        }
    }

    private void saveConfigAndStart() {
        String url = etServerUrl.getText().toString().trim();
        String key = etApiKey.getText().toString().trim();

        if (url.isEmpty() || key.isEmpty()) {
            Toast.makeText(this, "Please enter both Backend URL and Device API Key", Toast.LENGTH_SHORT).show();
            return;
        }

        prefs.edit()
                .putString("server_url", url)
                .putString("api_key", key)
                .apply();

        CallSyncService.startService(this);
        Toast.makeText(this, "Configuration Saved! Companion Service Running.", Toast.LENGTH_LONG).show();
    }

    private void requestTelephonyPermissions() {
        List<String> permissions = new ArrayList<>();
        permissions.add(Manifest.permission.READ_PHONE_STATE);
        permissions.add(Manifest.permission.READ_CALL_LOG);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        List<String> needed = new ArrayList<>();
        for (String p : permissions) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                needed.add(p);
            }
        }

        if (!needed.isEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toArray(new String[0]), PERMISSION_REQ_CODE);
        } else {
            CallSyncService.startService(this);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQ_CODE) {
            CallSyncService.startService(this);
        }
    }
}

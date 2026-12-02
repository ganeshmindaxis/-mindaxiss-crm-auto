package com.bizauto360.companion;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {

    private final ExecutorService executor = Executors.newCachedThreadPool();

    public interface ApiCallback {
        void onSuccess(String responseBody);
        void onError(String errorMessage);
    }

    public ApiClient() {
    }

    public void ping(String serverUrl, String apiKey, ApiCallback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(serverUrl + "/api/v1/devices/ping");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(30000);
                conn.setReadTimeout(65000);
                conn.setRequestProperty("X-Device-Api-Key", apiKey);
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                String body = readStream(is);

                if (code >= 200 && code < 300) {
                    callback.onSuccess(body);
                } else {
                    callback.onError("HTTP " + code + ": " + body);
                }
            } catch (Exception e) {
                callback.onError("Connection failed: " + e.getMessage());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    public void syncCall(String serverUrl, String apiKey, String phoneNumber, String callerName,
                         String callType, int durationSeconds, String notes, ApiCallback callback) {
        executor.execute(() -> syncCallWithRetry(serverUrl, apiKey, phoneNumber, callerName, callType, durationSeconds, notes, callback, 1));
    }

    private void syncCallWithRetry(String serverUrl, String apiKey, String phoneNumber, String callerName,
                                   String callType, int durationSeconds, String notes, ApiCallback callback, int retriesLeft) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(serverUrl + "/api/v1/calls/log");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(65000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("X-Device-Api-Key", apiKey);
            conn.setRequestProperty("Accept", "application/json");

            JSONObject json = new JSONObject();
            json.put("phoneNumber", phoneNumber);
            json.put("callerName", callerName != null ? callerName : "Unknown");
            json.put("callType", callType != null ? callType.toUpperCase() : "INCOMING");
            json.put("durationSeconds", durationSeconds);
            json.put("notes", notes != null ? notes : "Logged via MindAxiss Android Companion");

            byte[] bytes = json.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bytes);
                os.flush();
            }

            int code = conn.getResponseCode();
            InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            String body = readStream(is);

            if (code >= 200 && code < 300) {
                callback.onSuccess(body);
            } else {
                callback.onError("Sync failed (HTTP " + code + "): " + body);
            }
        } catch (Exception e) {
            if (retriesLeft > 0) {
                try {
                    Thread.sleep(2500);
                } catch (InterruptedException ignored) {
                }
                syncCallWithRetry(serverUrl, apiKey, phoneNumber, callerName, callType, durationSeconds, notes, callback, retriesLeft - 1);
            } else {
                callback.onError("Failed to sync call: " + e.getMessage());
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readStream(InputStream is) {
        if (is == null) return "";
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return "";
        }
    }
}

package com.foo.mal2017_ass_2.network;

import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RemoteApiClient {

    public interface ApiCallback {
        void onSuccess(String responseBody);
        void onError(String errorMessage);
    }

    private static RemoteApiClient instance;
    private final ExecutorService workerPool;
    private final Handler mainHandler;

    private RemoteApiClient() {
        workerPool = Executors.newFixedThreadPool(3);
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized RemoteApiClient getInstance() {
        if (instance == null) {
            instance = new RemoteApiClient();
        }
        return instance;
    }

    public void get(String fullUrl, ApiCallback callback) {
        executeRequest("GET", fullUrl, null, callback);
    }

    public void post(String fullUrl, String jsonBody, ApiCallback callback) {
        executeRequest("POST", fullUrl, jsonBody, callback);
    }

    public void put(String fullUrl, String jsonBody, ApiCallback callback) {
        executeRequest("PUT", fullUrl, jsonBody, callback);
    }

    public void delete(String fullUrl, ApiCallback callback) {
        executeRequest("DELETE", fullUrl, null, callback);
    }

    private void executeRequest(String method, String fullUrl, String jsonBody, ApiCallback callback) {
        workerPool.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(fullUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod(method);
                conn.setConnectTimeout(ApiConstants.CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(ApiConstants.READ_TIMEOUT_MS);
                conn.setRequestProperty("Accept", "application/json");

                if (jsonBody != null && ("POST".equals(method) || "PUT".equals(method))) {
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    conn.setDoOutput(true);
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                    }
                }

                int code = conn.getResponseCode();
                InputStream stream = (code >= 200 && code < 300)
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                StringBuilder sb = new StringBuilder();
                if (stream != null) {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sb.append(line);
                        }
                    }
                }

                String result = sb.toString();
                if (code >= 200 && code < 300) {
                    mainHandler.post(() -> callback.onSuccess(result));
                } else {
                    mainHandler.post(() -> callback.onError("HTTP " + code + ": " + result));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(
                        e.getMessage() != null ? e.getMessage() : "VPN / Server unreachable"));
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }
}
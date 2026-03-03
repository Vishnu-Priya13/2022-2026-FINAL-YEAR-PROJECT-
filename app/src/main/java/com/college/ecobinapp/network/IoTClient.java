package com.college.ecobinapp.network;

import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class IoTClient {

    // Interface to pass the result back to your DashboardActivity
    public interface SensorCallback {
        void onSensorResult(int sensorValue);
        void onError(String errorMsg);
    }

    // Use an ExecutorService to handle background network threads
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    /**
     * Checks the IoT sensor data from a given URL (e.g., your ESP8266 IP address)
     * * @param deviceUrl The URL or IP of your hardware (e.g., "http://192.168.1.100/status")
     * @param callback  The callback to trigger when data is received
     */
    public static void checkSensorData(String deviceUrl, SensorCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(deviceUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000); // 5 seconds timeout
                connection.setReadTimeout(5000);

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    String inputLine = in.readLine();
                    in.close();

                    if (inputLine != null) {
                        // Assuming the hardware returns a plain text "1" or "0"
                        int sensorValue = Integer.parseInt(inputLine.trim());

                        // Send success back to the main UI thread
                        mainHandler.post(() -> callback.onSensorResult(sensorValue));
                    } else {
                        mainHandler.post(() -> callback.onError("Empty response from sensor"));
                    }
                } else {
                    mainHandler.post(() -> callback.onError("Failed to connect. HTTP Code: " + responseCode));
                }
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        });
    }
}
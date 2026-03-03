package com.college.ecobinapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import com.college.ecobinapp.R;
import com.college.ecobinapp.database.DatabaseHelper;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import java.util.UUID;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;



public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvPoints;
    private Button btnScanQR, btnInbox;
    private DatabaseHelper dbHelper;
    private String currentUser;
    private int currentPoints;
    private static final UUID BT_MODULE_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);
        currentUser = getIntent().getStringExtra("USERNAME");

        tvWelcome = findViewById(R.id.tvWelcome);
        tvPoints = findViewById(R.id.tvPoints);
        btnScanQR = findViewById(R.id.btnScanQR);
        btnInbox = findViewById(R.id.btnInbox);

        tvWelcome.setText("Welcome, " + currentUser + "!");
        updatePointsDisplay();

        btnScanQR.setOnClickListener(v -> startQRScanner());

        btnInbox.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, CouponInboxActivity.class);
            intent.putExtra("USERNAME", currentUser);
            startActivity(intent);
        });
    }

    private void updatePointsDisplay() {
        currentPoints = dbHelper.getPoints(currentUser);
        tvPoints.setText(String.valueOf(currentPoints));
    }

    private void startQRScanner() {
        ScanOptions options = new ScanOptions();
        options.setPrompt(""); // We leave this blank because our custom XML has the text
        options.setBeepEnabled(true);
        options.setOrientationLocked(true); // Lock it!
        options.setCaptureActivity(CustomScannerActivity.class); // Use our new UI

        qrLauncher.launch(options);
    }

    private final ActivityResultLauncher<ScanOptions> qrLauncher = registerForActivityResult(new ScanContract(), result -> {
        if (result.getContents() != null) {
            String scannedBinId = result.getContents();
            verifyWithIoTSensor(scannedBinId);
        } else {
            Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
        }
    });

    @SuppressLint("MissingPermission") // For a college project, we'll assume permissions are granted manually
    private void verifyWithIoTSensor(String scannedMacAddress) {
        Toast.makeText(this, "Connecting to Bin: " + scannedMacAddress + "...", Toast.LENGTH_SHORT).show();

        executorService.execute(() -> {
            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
                runOnUiThread(() -> Toast.makeText(DashboardActivity.this, "Please turn on Bluetooth!", Toast.LENGTH_LONG).show());
                return;
            }

            try {
                // Connect to the MAC address scanned from the QR code
                BluetoothDevice device = bluetoothAdapter.getRemoteDevice(scannedMacAddress);
                BluetoothSocket socket = device.createRfcommSocketToServiceRecord(BT_MODULE_UUID);

                socket.connect(); // This blocks until connected or fails
                InputStream inputStream = socket.getInputStream();

                boolean trashDetected = false;
                long startTime = System.currentTimeMillis();
                byte[] buffer = new byte[1024];

                // Listen to the ESP32 for up to 3 seconds
                while (System.currentTimeMillis() - startTime < 3000) {
                    if (inputStream.available() > 0) {
                        int bytes = inputStream.read(buffer);
                        String readMessage = new String(buffer, 0, bytes);

                        // Check if the ESP32 sent your specific string
                        if (readMessage.contains("Sensor detected object")) {
                            trashDetected = true;
                            break; // Exit the loop early since we found it!
                        }
                    }
                }

                socket.close(); // Always close the socket when done

                // Update the UI back on the main thread
                boolean finalTrashDetected = trashDetected;
                runOnUiThread(() -> {
                    if (finalTrashDetected) {
                        Toast.makeText(DashboardActivity.this, "Trash detected! +5 Points", Toast.LENGTH_SHORT).show();
                        awardPoints();
                    } else {
                        Toast.makeText(DashboardActivity.this, "No trash detected. Try again.", Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(DashboardActivity.this, "Failed to connect to Bin.", Toast.LENGTH_LONG).show());
            }
        });
    }

    private void awardPoints() {
        currentPoints += 5;
        dbHelper.updatePoints(currentUser, currentPoints);

        if (currentPoints > 0 && currentPoints % 20 == 0) {
            generateCoupon();
        }

        updatePointsDisplay();
    }

    private void generateCoupon() {
        String randomCode = "AMZN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        dbHelper.addCoupon(currentUser, randomCode);
        Toast.makeText(this, "🎉 You earned a new coupon! Check your inbox.", Toast.LENGTH_LONG).show();
    }
}
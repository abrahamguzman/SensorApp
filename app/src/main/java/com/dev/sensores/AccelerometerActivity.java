package com.dev.sensores;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AccelerometerActivity extends AppCompatActivity implements SensorEventListener {
    private Button btnSaveData, btnDeleteData;
    private TextView txtCurrentAcceleration, txtAccelerationData;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private float currentX, currentY, currentZ;
    private final String FILE_NAME = "accelerometer_data.txt";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_accelerometer);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtCurrentAcceleration = findViewById(R.id.txt_current_acceleration);
        txtAccelerationData = findViewById(R.id.txt_acceleration_data);
        btnSaveData = findViewById(R.id.btn_save_acceleration_data);
        btnDeleteData = findViewById(R.id.btn_delete_acceleration_data);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        btnSaveData.setOnClickListener(v -> saveData());
        btnDeleteData.setOnClickListener(v -> deleteData());
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {

    }

    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (sensorEvent.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            return;
        }

        currentX = sensorEvent.values[0];
        currentY = sensorEvent.values[1];
        currentZ = sensorEvent.values[2];

        Log.i("AccelerometerActivity", "X: " + currentX + " Y: " + currentY + " Z: " + currentZ);

        txtCurrentAcceleration.setText(String.format(Locale.US, "X: %.2f\nY: %.2f\nZ: %.2f", currentX, currentY, currentZ));
    }

    private void saveData() {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        String data = String.format(Locale.US, "%s - X: %.2f, Y: %.2f, Z: %.2f\n", time, currentX, currentY, currentZ);

        try {
            FileOutputStream fos = openFileOutput(FILE_NAME, MODE_APPEND);
            fos.write(data.getBytes());
            fos.close();
            Toast.makeText(this, "Datos guardados correctamente", Toast.LENGTH_SHORT).show();
            loadData();
        } catch (IOException e) {
            Log.e("AccelerometerActivity", "Error saving data: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            FileInputStream fis = openFileInput(FILE_NAME);
            InputStreamReader isr = new InputStreamReader(fis);
            BufferedReader br = new BufferedReader(isr);
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            txtAccelerationData.setText(sb.toString());
            br.close();
        } catch (IOException e) {
            Log.e("AccelerometerActivity", "Error loading data: " + e.getMessage());
        }
    }

    private void deleteData() {
        try {
            FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
            fos.write("".getBytes());
            fos.close();
            Toast.makeText(this, "Datos eliminados correctamente", Toast.LENGTH_SHORT).show();
            loadData();
        } catch (IOException e) {
            Log.e("AccelerometerActivity", "Error deleting data: " + e.getMessage());
        }
    }
}
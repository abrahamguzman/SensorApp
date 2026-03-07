package com.dev.sensores;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnAccelerometer = findViewById(R.id.btn_accelerometer);
        Button btnBattery = findViewById(R.id.btn_battery);
        Button btnBatteryLevel = findViewById(R.id.btn_battery_level);

        btnAccelerometer.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AccelerometerActivity.class);
            startActivity(intent);
        });

        btnBattery.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BatteryActivity.class);
            startActivity(intent);
        });

        btnBatteryLevel.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BatteryLevelActivity.class);
            startActivity(intent);
        });
    }
}
package com.dev.sensores;

import static androidx.core.content.ContextCompat.registerReceiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BatteryLevel extends AppCompatActivity {

    private TextView txtBatteryLevel;

    private BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);

            txtBatteryLevel.setText("Nivel de batería: " + level + "%");

            if (level <= 20) {
                Toast.makeText(context, "⚠ Batería baja", Toast.LENGTH_SHORT).show();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batterylevel);

        txtBatteryLevel = findViewById(R.id.txt_battery_level);
    }



}


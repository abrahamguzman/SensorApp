package com.dev.sensores;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BatteryLevelActivity extends AppCompatActivity {

    private TextView txtBatteryLevel;
    //private Button btnGetBatteryLevel;

    private BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d("BatteryLevelActivity", "Received battery level change broadcast");

            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);

            int batteryPct = (int) ((level / (float) scale) * 100);

            txtBatteryLevel.setText("Porcentaje de batería: " + batteryPct + "%");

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

        //btnGetBatteryLevel = findViewById(R.id.btn_get_battery_level);
        //btnGetBatteryLevel.setOnClickListener(v -> getLevelBattery());
    }


    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(batteryReceiver);
    }


    /*private void getLevelBattery() {
        BatteryManager batteryManager = (BatteryManager) getSystemService(BATTERY_SERVICE);

        if (batteryManager == null) {
            return;
        }

        int batteryLevel = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        txtBatteryLevel.setText("Nivel de batería: " + batteryLevel + "%");
    }*/

}

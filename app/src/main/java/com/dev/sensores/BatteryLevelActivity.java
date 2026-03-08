package com.dev.sensores;

import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.sqlite.SQLiteDatabase;
import android.os.BatteryManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class BatteryLevelActivity extends AppCompatActivity {
    private int currentBatteryLevel = 0;
    private ArrayList<String> dataList;
    private DabaseHelper dbHelper;

    private TextView txtBatteryLevel;
    private Button btnSaveBatteryLevelData;
    private Button btnDeleteBatteryLevelData;
    private ListView listViewBatteryLevelData;

    private BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d("BatteryLevelActivity", "Received battery level change broadcast");

            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);

            currentBatteryLevel = (int) ((level / (float) scale) * 100);
            txtBatteryLevel.setText("Porcentaje de batería: " + currentBatteryLevel + "%");

            if (level <= 20) {
                Toast.makeText(context, "⚠ Batería baja", Toast.LENGTH_SHORT).show();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_batterylevel);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dataList = new ArrayList<>();
        txtBatteryLevel = findViewById(R.id.txt_battery_level);
        btnSaveBatteryLevelData = findViewById(R.id.btn_save_battery_level_data);
        btnDeleteBatteryLevelData = findViewById(R.id.btn_delete_battery_level_data);
        listViewBatteryLevelData = findViewById(R.id.list_battery_level_data);
        dbHelper = new DabaseHelper(this);

        btnSaveBatteryLevelData.setOnClickListener(v -> saveData());
        loadData();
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

    private void loadData() {
        dataList.clear();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        var cursor = db.query("battery_levels", null, null, null, null, null, null);

        while (cursor.moveToNext()) {
            int level = cursor.getInt(cursor.getColumnIndexOrThrow("level"));
            String hour = cursor.getString(cursor.getColumnIndexOrThrow("hour"));

            dataList.add("Nivel: " + level + "% - Hora: " + hour);
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dataList);
        listViewBatteryLevelData.setAdapter(adapter);
    }

    private void saveData() {
        String currentTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("level", currentBatteryLevel);
        values.put("hour", currentTime);

        long result = db.insert("battery_levels", null, values);

        if (result != -1) {
            Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show();
            loadData();
        } else {
            Toast.makeText(this, "Error al guardar los datos", Toast.LENGTH_SHORT).show();
        }
    }
}

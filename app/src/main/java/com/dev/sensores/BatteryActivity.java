package com.dev.sensores;

import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.sqlite.SQLiteDatabase;
import android.os.BatteryManager;
import android.os.Bundle;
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
import java.util.Locale;

public class BatteryActivity extends AppCompatActivity {

    private TextView txtCurrentBattery;
    private ListView listBatteryData;
    private DabaseHelper dbHelper;
    private float currentTemperature = 0.0f;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> dataList;


    private BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int temperature = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            currentTemperature = temperature / 10.0f;
            txtCurrentBattery.setText(String.format(Locale.getDefault(), "Temperatura actual: %.1f °C", currentTemperature));
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_battery);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtCurrentBattery = findViewById(R.id.txt_current_battery);
        listBatteryData = findViewById(R.id.list_battery_data);

        dbHelper = new DabaseHelper(this);
        dataList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dataList);
        listBatteryData.setAdapter(adapter);


        Button btnSaveData = findViewById(R.id.btn_save_battery_data);
        btnSaveData.setOnClickListener(v -> saveData());

        Button btnDeleteData = findViewById(R.id.btn_delete_battery_data);
        btnDeleteData.setOnClickListener(v -> deleteData());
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

    private void saveData() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(System.currentTimeMillis());

        values.put("temperature", currentTemperature);
        values.put("hour", time);

        long result = db.insert("temperatures", null, values);

        if (result != -1) {
            Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show();
            loadData();
        } else {
            Toast.makeText(this, "Error al guardar los datos", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadData() {
        dataList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        var cursor = db.query("temperatures", null, null, null, null, null, null);

        while (cursor.moveToNext()) {
            float temperature = cursor.getFloat(cursor.getColumnIndexOrThrow("temperature"));
            String hour = cursor.getString(cursor.getColumnIndexOrThrow("hour"));
            dataList.add(String.format(Locale.getDefault(), "Temperatura: %.1f °C - %s", temperature, hour));
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }

    private void deleteData() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int deletedRows = db.delete("temperatures", null, null);
        if (deletedRows > 0) {
            Toast.makeText(this, "Datos eliminados", Toast.LENGTH_SHORT).show();
            loadData();
        } else {
            Toast.makeText(this, "No se pudieron eliminar los datos", Toast.LENGTH_SHORT).show();
        }
    }
}
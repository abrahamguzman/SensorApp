package com.dev.sensores;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "battery.sdb";
    private static final int DATABASE_VERSION = 2;

    public DabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        String CREATE_TEMPERATURES_TABLE = "CREATE TABLE temperatures (id INTEGER PRIMARY KEY AUTOINCREMENT, temperature REAL, hour TEXT)";
        String CREATE_BATTERY_LEVELS_TABLE = "CREATE TABLE battery_levels (id INTEGER PRIMARY KEY AUTOINCREMENT, level INTEGER, hour TEXT)";

        sqLiteDatabase.execSQL(CREATE_TEMPERATURES_TABLE);
        sqLiteDatabase.execSQL(CREATE_BATTERY_LEVELS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
    }
}

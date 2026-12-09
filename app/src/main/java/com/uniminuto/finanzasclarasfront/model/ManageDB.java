package com.uniminuto.finanzasclarasfront.model;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class ManageDB extends SQLiteOpenHelper {

    private static final String DATA_BASE = "dbfinanzasclaras";
    private static final int VERSION = 1;
    public static final String TABLE_USERS = "users";

    private static final String CREATE_TABLE = "CREATE TABLE " + TABLE_USERS + " (" +
            "id_usu INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "usu_name VARCHAR(35) NOT NULL UNIQUE, " +
            "pin_hash VARCHAR(64) NOT NULL)";

    private static final String DELETE_TABLE = "DROP TABLE IF EXISTS " + TABLE_USERS;

    public ManageDB(Context context) {
        super(context, DATA_BASE, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        Log.i("DATABASE", "Se creó la tabla: " + TABLE_USERS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(DELETE_TABLE);
        onCreate(db);
    }
}
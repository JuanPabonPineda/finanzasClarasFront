package com.uniminuto.finanzasclarasfront.model;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class ManageDB extends SQLiteOpenHelper {

    private static final String DATA_BASE = "dbfinanzasclaras";
    /*
     * Versiones de la base de datos:
     * 1 - users
     * 2 - accounts (HU-03 Gestionar cuentas)
     * 3 - categories (HU-04 Gestionar categorías)
     */
    private static final int VERSION = 3;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_ACCOUNTS = "accounts";
    public static final String TABLE_CATEGORIES = "categories";

    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + " (" +
            "id_usu INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "usu_name VARCHAR(35) NOT NULL UNIQUE, " +
            "pin_hash VARCHAR(64) NOT NULL)";

    /** HU-03: cuentas del usuario (efectivo, banco o tarjeta de crédito) */
    private static final String CREATE_TABLE_ACCOUNTS = "CREATE TABLE " + TABLE_ACCOUNTS + " (" +
            "id_acc INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "acc_name VARCHAR(30) NOT NULL UNIQUE COLLATE NOCASE, " +
            "acc_type VARCHAR(10) NOT NULL CHECK (acc_type IN ('EFECTIVO', 'BANCO', 'TARJETA')), " +
            "initial_balance INTEGER NOT NULL DEFAULT 0 CHECK (initial_balance >= 0), " +
            "active INTEGER NOT NULL DEFAULT 1, " +
            "created_at INTEGER NOT NULL)";

    /** HU-04: categorías de ingresos y gastos (no se repite el nombre dentro del mismo tipo) */
    private static final String CREATE_TABLE_CATEGORIES = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
            "id_cat INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "cat_name VARCHAR(30) NOT NULL COLLATE NOCASE, " +
            "cat_type VARCHAR(7) NOT NULL CHECK (cat_type IN ('INGRESO', 'GASTO')), " +
            "UNIQUE (cat_type, cat_name))";

    /** Categorías que se crean la primera vez */
    private static final String[][] DEFAULT_CATEGORIES = {
            {"Alimentación", "GASTO"}, {"Transporte", "GASTO"}, {"Vivienda", "GASTO"},
            {"Servicios", "GASTO"}, {"Salud", "GASTO"}, {"Entretenimiento", "GASTO"},
            {"Otros gastos", "GASTO"},
            {"Salario", "INGRESO"}, {"Ventas", "INGRESO"}, {"Otros ingresos", "INGRESO"}
    };

    public ManageDB(Context context) {
        super(context, DATA_BASE, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_ACCOUNTS);
        createCategories(db);
        Log.i("DATABASE", "Se crearon las tablas: " + TABLE_USERS + ", " + TABLE_ACCOUNTS +
                ", " + TABLE_CATEGORIES);
    }

    /** Migración por pasos: no se borran los datos que ya existen */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(CREATE_TABLE_ACCOUNTS);
            Log.i("DATABASE", "Migración v2: se creó la tabla " + TABLE_ACCOUNTS);
        }
        if (oldVersion < 3) {
            createCategories(db);
            Log.i("DATABASE", "Migración v3: se creó la tabla " + TABLE_CATEGORIES);
        }
    }

    private void createCategories(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_CATEGORIES);
        for (String[] c : DEFAULT_CATEGORIES) {
            db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (cat_name, cat_type) VALUES (?, ?)", c);
        }
    }
}

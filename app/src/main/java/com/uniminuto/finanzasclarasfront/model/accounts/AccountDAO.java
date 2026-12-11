package com.uniminuto.finanzasclarasfront.model.accounts;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.uniminuto.finanzasclarasfront.model.ManageDB;

import java.util.ArrayList;
import java.util.List;

/** HU-03: acceso a la tabla accounts */
public class AccountDAO {

    private static final String COLUMNS = "id_acc, acc_name, acc_type, initial_balance, active, created_at";

    private final ManageDB manageDB;

    public AccountDAO(Context context) {
        this.manageDB = new ManageDB(context);
    }

    /** Devuelve el id nuevo, o -1 si no se pudo guardar (por ejemplo, nombre repetido) */
    public long insert(Account account) {
        SQLiteDatabase db = manageDB.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("acc_name", account.getName());
        values.put("acc_type", account.getType());
        values.put("initial_balance", account.getInitialBalance());
        values.put("active", account.isActive() ? 1 : 0);
        values.put("created_at", account.getCreatedAt());
        long id = db.insert(ManageDB.TABLE_ACCOUNTS, null, values);
        db.close();
        return id;
    }

    /** Actualiza nombre, tipo y saldo inicial. Devuelve false si no se pudo */
    public boolean update(Account account) {
        ContentValues values = new ContentValues();
        values.put("acc_name", account.getName());
        values.put("acc_type", account.getType());
        values.put("initial_balance", account.getInitialBalance());
        return updateValues(account.getId(), values);
    }

    /** Activa o desactiva la cuenta */
    public boolean setActive(long accountId, boolean active) {
        ContentValues values = new ContentValues();
        values.put("active", active ? 1 : 0);
        return updateValues(accountId, values);
    }

    public boolean delete(long accountId) {
        SQLiteDatabase db = manageDB.getWritableDatabase();
        int rows = db.delete(ManageDB.TABLE_ACCOUNTS, "id_acc = ?",
                new String[]{String.valueOf(accountId)});
        db.close();
        return rows > 0;
    }

    /** Todas las cuentas: primero las activas, luego por nombre */
    public List<Account> findAll() {
        return query("SELECT " + COLUMNS + " FROM " + ManageDB.TABLE_ACCOUNTS +
                " ORDER BY active DESC, acc_name COLLATE NOCASE", null);
    }

    /** Solo las cuentas activas (para elegir cuenta al registrar un movimiento) */
    public List<Account> findActive() {
        return query("SELECT " + COLUMNS + " FROM " + ManageDB.TABLE_ACCOUNTS +
                " WHERE active = 1 ORDER BY acc_name COLLATE NOCASE", null);
    }

    /** true si ya existe otra cuenta con ese nombre (sin importar mayúsculas) */
    public boolean existsName(String name, long excludeId) {
        SQLiteDatabase db = manageDB.getReadableDatabase();
        boolean exists;
        try (Cursor c = db.rawQuery(
                "SELECT 1 FROM " + ManageDB.TABLE_ACCOUNTS +
                        " WHERE acc_name = ? AND id_acc <> ? LIMIT 1",
                new String[]{name, String.valueOf(excludeId)})) {
            exists = c.moveToFirst();
        }
        db.close();
        return exists;
    }

    private boolean updateValues(long accountId, ContentValues values) {
        SQLiteDatabase db = manageDB.getWritableDatabase();
        int rows;
        try {
            rows = db.update(ManageDB.TABLE_ACCOUNTS, values, "id_acc = ?",
                    new String[]{String.valueOf(accountId)});
        } catch (SQLiteConstraintException e) {
            rows = 0;
        }
        db.close();
        return rows > 0;
    }

    private List<Account> query(String sql, String[] args) {
        SQLiteDatabase db = manageDB.getReadableDatabase();
        List<Account> list = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                Account account = new Account(c.getString(1), c.getString(2), c.getLong(3));
                account.setId(c.getLong(0));
                account.setActive(c.getInt(4) == 1);
                account.setCreatedAt(c.getLong(5));
                list.add(account);
            }
        }
        db.close();
        return list;
    }
}

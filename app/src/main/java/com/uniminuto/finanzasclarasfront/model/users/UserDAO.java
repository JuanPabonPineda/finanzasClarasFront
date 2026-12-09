package com.uniminuto.finanzasclarasfront.model.users;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uniminuto.finanzasclarasfront.model.ManageDB;

public class UserDAO {

    private final ManageDB manageDB;

    public UserDAO(Context context) {
        this.manageDB = new ManageDB(context);
    }

    public long insert(User user) {
        SQLiteDatabase db = manageDB.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("usu_name", user.getName());
        values.put("pin_hash", user.getPinHash());
        long id = db.insert(ManageDB.TABLE_USERS, null, values);
        db.close();
        return id;
    }

    public User findByName(String name) {
        SQLiteDatabase db = manageDB.getReadableDatabase();
        User user = null;
        try (Cursor c = db.rawQuery(
                "SELECT id_usu, usu_name, pin_hash FROM " + ManageDB.TABLE_USERS +
                        " WHERE usu_name = ?", new String[]{name})) {
            if (c.moveToFirst()) {
                user = new User(c.getString(1), c.getString(2));
                user.setId(c.getLong(0));
            }
        }
        db.close();
        return user;
    }

    public boolean hasAnyUser() {
        SQLiteDatabase db = manageDB.getReadableDatabase();
        boolean exists = false;
        try (Cursor c = db.rawQuery(
                "SELECT EXISTS (SELECT 1 FROM " + ManageDB.TABLE_USERS + " LIMIT 1)", null)) {
            if (c.moveToFirst()) {
                exists = c.getInt(0) == 1;
            }
        }
        db.close();
        return exists;
    }
}
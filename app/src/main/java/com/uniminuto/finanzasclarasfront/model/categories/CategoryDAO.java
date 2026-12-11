package com.uniminuto.finanzasclarasfront.model.categories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.uniminuto.finanzasclarasfront.model.ManageDB;

import java.util.ArrayList;
import java.util.List;

/** HU-04: acceso a la tabla categories */
public class CategoryDAO {

    private final ManageDB manageDB;

    public CategoryDAO(Context context) {
        this.manageDB = new ManageDB(context);
    }

    /** Devuelve el id nuevo, o -1 si no se pudo guardar */
    public long insert(Category category) {
        SQLiteDatabase db = manageDB.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("cat_name", category.getName());
        values.put("cat_type", category.getType());
        long id = db.insert(ManageDB.TABLE_CATEGORIES, null, values);
        db.close();
        return id;
    }

    /** Cambia el nombre. Devuelve false si no se pudo (por ejemplo, nombre repetido) */
    public boolean updateName(long categoryId, String newName) {
        SQLiteDatabase db = manageDB.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("cat_name", newName);
        int rows;
        try {
            rows = db.update(ManageDB.TABLE_CATEGORIES, values, "id_cat = ?",
                    new String[]{String.valueOf(categoryId)});
        } catch (SQLiteConstraintException e) {
            rows = 0;
        }
        db.close();
        return rows > 0;
    }

    public boolean delete(long categoryId) {
        SQLiteDatabase db = manageDB.getWritableDatabase();
        int rows = db.delete(ManageDB.TABLE_CATEGORIES, "id_cat = ?",
                new String[]{String.valueOf(categoryId)});
        db.close();
        return rows > 0;
    }

    /** Categorías de un tipo (INGRESO o GASTO), ordenadas por nombre */
    public List<Category> findByType(String type) {
        SQLiteDatabase db = manageDB.getReadableDatabase();
        List<Category> list = new ArrayList<>();
        try (Cursor c = db.rawQuery(
                "SELECT id_cat, cat_name, cat_type FROM " + ManageDB.TABLE_CATEGORIES +
                        " WHERE cat_type = ? ORDER BY cat_name COLLATE NOCASE",
                new String[]{type})) {
            while (c.moveToNext()) {
                Category category = new Category(c.getString(1), c.getString(2));
                category.setId(c.getLong(0));
                list.add(category);
            }
        }
        db.close();
        return list;
    }

    /** true si ya existe otra categoría del mismo tipo con ese nombre (sin importar mayúsculas) */
    public boolean existsName(String type, String name, long excludeId) {
        SQLiteDatabase db = manageDB.getReadableDatabase();
        boolean exists;
        try (Cursor c = db.rawQuery(
                "SELECT 1 FROM " + ManageDB.TABLE_CATEGORIES +
                        " WHERE cat_type = ? AND cat_name = ? AND id_cat <> ? LIMIT 1",
                new String[]{type, name, String.valueOf(excludeId)})) {
            exists = c.moveToFirst();
        }
        db.close();
        return exists;
    }
}

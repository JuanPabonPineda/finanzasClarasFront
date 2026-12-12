package com.uniminuto.finanzasclarasfront.classes;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.uniminuto.finanzasclarasfront.model.movimientos.MovimientoDBHelper;
import com.uniminuto.finanzasclarasfront.model.movimientos.movimiento;

import java.util.List;

public class MovementsLink {

    private static final String TABLE_MOVEMENTS = "movimientos";

    private final MovimientoDBHelper helper;

    public MovementsLink(Context context) {
        this.helper = new MovimientoDBHelper(context.getApplicationContext());
    }

    public long[] totalsByAccount(String accountName) {
        return totals(helper.consultarPorCuenta(accountName));
    }

    public void renameAccount(String oldName, String newName) {
        if (oldName.equals(newName)) return;
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("cuenta", newName);
        db.update(TABLE_MOVEMENTS, values, "cuenta = ?", new String[]{oldName});
    }

    public int countByCategory(String categoryName, String type) {
        int count = 0;
        for (movimiento m : helper.consultarPorCategoria(categoryName)) {
            if (type.equals(m.getTipo())) count++;
        }
        return count;
    }

    public void renameCategory(String oldName, String newName, String type) {
        if (oldName.equals(newName)) return;
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("categoria", newName);
        db.update(TABLE_MOVEMENTS, values, "categoria = ? AND tipo = ?", new String[]{oldName, type});
    }

    static long[] totals(List<movimiento> movements) {
        long income = 0, expenses = 0;
        for (movimiento m : movements) {
            if (movimiento.INGRESO.equals(m.getTipo())) {
                income += m.getMonto();
            } else if (movimiento.GASTO.equals(m.getTipo())) {
                expenses += m.getMonto();
            }
        }
        return new long[]{income, expenses, movements.size()};
    }
}

package com.uniminuto.finanzasclarasfront.classes;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.uniminuto.finanzasclarasfront.model.movimientos.MovimientoDBHelper;
import com.uniminuto.finanzasclarasfront.model.movimientos.movimiento;

import java.util.List;

/**
 * Conexión con la tabla "movimientos" (MovimientoDBHelper).
 * Los movimientos guardan la cuenta por su nombre, así que aquí se calculan
 * los totales de cada cuenta y se actualiza el nombre si la cuenta se renombra.
 */
public class MovementsLink {

    private static final String TABLE_MOVEMENTS = "movimientos";

    private final MovimientoDBHelper helper;

    public MovementsLink(Context context) {
        this.helper = new MovimientoDBHelper(context.getApplicationContext());
    }

    /** Totales de una cuenta: [0] ingresos, [1] gastos, [2] cantidad de movimientos */
    public long[] totalsByAccount(String accountName) {
        return totals(helper.consultarPorCuenta(accountName));
    }

    /** Cambia el nombre de la cuenta en los movimientos ya registrados */
    public void renameAccount(String oldName, String newName) {
        if (oldName.equals(newName)) return;
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("cuenta", newName);
        db.update(TABLE_MOVEMENTS, values, "cuenta = ?", new String[]{oldName});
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

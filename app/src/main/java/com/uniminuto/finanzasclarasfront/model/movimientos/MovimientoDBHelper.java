package com.uniminuto.finanzasclarasfront.model.movimientos;

import android.database.sqlite.SQLiteOpenHelper;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import android.database.Cursor;
import java.util.ArrayList;
public class MovimientoDBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "finanzasclaras.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_MOVIMIENTOS = "movimientos";
    private static final String CREATE_TABLE_MOVIMIENTOS =
            "CREATE TABLE " + TABLE_MOVIMIENTOS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "tipo TEXT NOT NULL, " +
                    "monto INTEGER NOT NULL, " +
                    "cuenta TEXT NOT NULL, " +
                    "categoria TEXT NOT NULL, " +
                    "fecha TEXT NOT NULL, " +
                    "descripcion TEXT" +
                    ")";

    public MovimientoDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_MOVIMIENTOS);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Aquí gestionaremos futuras actualizaciones de la base de datos.
    }
    public long insertarMovimiento(movimiento movimiento) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();

        valores.put("tipo", movimiento.getTipo());
        valores.put("monto", movimiento.getMonto());
        valores.put("cuenta", movimiento.getCuenta());
        valores.put("categoria", movimiento.getCategoria());
        valores.put("fecha", movimiento.getFecha());
        valores.put("descripcion", movimiento.getDescripcion());

        long resultado = db.insert(TABLE_MOVIMIENTOS, null, valores);

        return resultado;
    }
    public ArrayList<movimiento> consultarMovimientos() {

        ArrayList<movimiento> listaMovimientos = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MOVIMIENTOS + " ORDER BY fecha DESC",
                null
        );

        while (cursor.moveToNext()) {

            long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
            String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));
            long monto = cursor.getLong(cursor.getColumnIndexOrThrow("monto"));
            String cuenta = cursor.getString(cursor.getColumnIndexOrThrow("cuenta"));
            String categoria = cursor.getString(cursor.getColumnIndexOrThrow("categoria"));
            String fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha"));
            String descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"));

            movimiento nuevoMovimiento = new movimiento(
                    tipo, monto, cuenta, categoria, fecha, descripcion
            );

            nuevoMovimiento.setId(id);

            listaMovimientos.add(nuevoMovimiento);
        }

        cursor.close();

        return listaMovimientos;
    }
    public ArrayList<movimiento> consultarPorCategoria(String categoria) {

        ArrayList<movimiento> listaMovimientos = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MOVIMIENTOS +
                        " WHERE categoria = ? ORDER BY fecha DESC",
                new String[]{categoria}
        );

        while (cursor.moveToNext()) {

            long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
            String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));
            long monto = cursor.getLong(cursor.getColumnIndexOrThrow("monto"));
            String cuenta = cursor.getString(cursor.getColumnIndexOrThrow("cuenta"));
            String categoriaMovimiento = cursor.getString(cursor.getColumnIndexOrThrow("categoria"));
            String fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha"));
            String descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"));

            movimiento nuevoMovimiento = new movimiento(
                    tipo, monto, cuenta, categoriaMovimiento, fecha, descripcion
            );

            nuevoMovimiento.setId(id);

            listaMovimientos.add(nuevoMovimiento);
        }

        cursor.close();

        return listaMovimientos;
    }
    public ArrayList<movimiento> consultarPorCuenta(String cuenta) {

        ArrayList<movimiento> listaMovimientos = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MOVIMIENTOS +
                        " WHERE cuenta = ? ORDER BY fecha DESC",
                new String[]{cuenta}
        );

        while (cursor.moveToNext()) {

            long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
            String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));
            long monto = cursor.getLong(cursor.getColumnIndexOrThrow("monto"));
            String cuentaMovimiento = cursor.getString(cursor.getColumnIndexOrThrow("cuenta"));
            String categoria = cursor.getString(cursor.getColumnIndexOrThrow("categoria"));
            String fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha"));
            String descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"));

            movimiento nuevoMovimiento = new movimiento(
                    tipo, monto, cuentaMovimiento, categoria, fecha, descripcion
            );

            nuevoMovimiento.setId(id);

            listaMovimientos.add(nuevoMovimiento);
        }

        cursor.close();

        return listaMovimientos;
    }
    public ArrayList<movimiento> consultarPorFecha(String fechaInicial, String fechaFinal) {

        ArrayList<movimiento> listaMovimientos = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MOVIMIENTOS +
                        " WHERE fecha >= ? AND fecha <= ? ORDER BY fecha DESC",
                new String[]{fechaInicial, fechaFinal}
        );

        while (cursor.moveToNext()) {

            long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
            String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));
            long monto = cursor.getLong(cursor.getColumnIndexOrThrow("monto"));
            String cuenta = cursor.getString(cursor.getColumnIndexOrThrow("cuenta"));
            String categoria = cursor.getString(cursor.getColumnIndexOrThrow("categoria"));
            String fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha"));
            String descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"));

            movimiento nuevoMovimiento = new movimiento(
                    tipo, monto, cuenta, categoria, fecha, descripcion
            );

            nuevoMovimiento.setId(id);

            listaMovimientos.add(nuevoMovimiento);
        }

        cursor.close();

        return listaMovimientos;
    }

    public ArrayList<movimiento> consultarConFiltros(
            String categoria,
            String cuenta,
            String fechaInicial,
            String fechaFinal) {

        ArrayList<movimiento> listaMovimientos = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder consulta = new StringBuilder(
                "SELECT * FROM " + TABLE_MOVIMIENTOS + " WHERE 1=1"
        );

        ArrayList<String> parametros = new ArrayList<>();

        // Filtro por categoría
        if (categoria != null && !categoria.trim().isEmpty()) {
            consulta.append(" AND categoria = ?");
            parametros.add(categoria.trim());
        }

        // Filtro por cuenta
        if (cuenta != null && !cuenta.trim().isEmpty()) {
            consulta.append(" AND cuenta = ?");
            parametros.add(cuenta.trim());
        }

        // Filtro por fecha inicial y final
        if (fechaInicial != null && !fechaInicial.trim().isEmpty()
                && fechaFinal != null && !fechaFinal.trim().isEmpty()) {

            consulta.append(" AND fecha >= ? AND fecha <= ?");
            parametros.add(fechaInicial.trim());
            parametros.add(fechaFinal.trim());
        }

        consulta.append(" ORDER BY fecha DESC");

        Cursor cursor = db.rawQuery(
                consulta.toString(),
                parametros.toArray(new String[0])
        );

        while (cursor.moveToNext()) {

            long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
            String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));
            long monto = cursor.getLong(cursor.getColumnIndexOrThrow("monto"));
            String cuentaMovimiento = cursor.getString(cursor.getColumnIndexOrThrow("cuenta"));
            String categoriaMovimiento = cursor.getString(cursor.getColumnIndexOrThrow("categoria"));
            String fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha"));
            String descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"));

            movimiento nuevoMovimiento = new movimiento(
                    tipo,
                    monto,
                    cuentaMovimiento,
                    categoriaMovimiento,
                    fecha,
                    descripcion
            );

            nuevoMovimiento.setId(id);

            listaMovimientos.add(nuevoMovimiento);
        }

        cursor.close();

        return listaMovimientos;
    }

    public long consultarTotalPorTipo(
            String tipo,
            String fechaInicial,
            String fechaFinal) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(monto), 0) FROM movimientos " +
                        "WHERE tipo = ? AND fecha >= ? AND fecha <= ?",
                new String[]{tipo, fechaInicial, fechaFinal}
        );

        long total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getLong(0);
        }

        cursor.close();

        return total;
    }


}
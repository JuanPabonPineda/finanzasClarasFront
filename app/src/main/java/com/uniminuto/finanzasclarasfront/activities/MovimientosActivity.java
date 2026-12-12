package com.uniminuto.finanzasclarasfront.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.uniminuto.finanzasclarasfront.R;
import com.uniminuto.finanzasclarasfront.adapter.MovimientoAdapter;
import com.uniminuto.finanzasclarasfront.model.movimientos.movimiento;
import com.uniminuto.finanzasclarasfront.model.movimientos.MovimientoDBHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import android.content.Intent;

import android.widget.TextView;

public class MovimientosActivity extends AppCompatActivity {

    private TextView tvTotalIngresos;
    private TextView tvTotalGastos;
    private MovimientoDBHelper dbHelper;
    private ArrayList<movimiento> listaMovimientos;
    private MovimientoAdapter adapter;

    private Spinner spinnerCategoria;
    private Spinner spinnerCuenta;
    private Spinner spinnerFecha;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movimientos);
        tvTotalIngresos = findViewById(R.id.tvTotalIngresos);
        tvTotalGastos = findViewById(R.id.tvTotalGastos);

        dbHelper = new MovimientoDBHelper(this);

        RecyclerView recyclerMovimientos =
                findViewById(R.id.recyclerMovimientos);

        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        spinnerCuenta = findViewById(R.id.spinnerCuenta);
        spinnerFecha = findViewById(R.id.spinnerFecha);

        FloatingActionButton fabAgregarMovimiento =
                findViewById(R.id.fabAgregarMovimiento);

        fabAgregarMovimiento.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MovimientosActivity.this,
                    RegistroMovimientoActivity.class
            );
            startActivity(intent);
        });

        recyclerMovimientos.setLayoutManager(
                new LinearLayoutManager(this)
        );

        listaMovimientos = dbHelper.consultarMovimientos();

        adapter = new MovimientoAdapter(listaMovimientos);
        recyclerMovimientos.setAdapter(adapter);

        configurarFiltros();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (adapter != null) {
            aplicarFiltros();
        }

        actualizarTotales();
    }

    private void configurarFiltros() {

        AdapterView.OnItemSelectedListener listener =
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        aplicarFiltros();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                };

        spinnerCategoria.setOnItemSelectedListener(listener);
        spinnerCuenta.setOnItemSelectedListener(listener);
        spinnerFecha.setOnItemSelectedListener(listener);
    }

    private void aplicarFiltros() {

        String categoria = spinnerCategoria.getSelectedItem().toString();
        String cuenta = spinnerCuenta.getSelectedItem().toString();
        String periodo = spinnerFecha.getSelectedItem().toString();

        if (categoria.equals("Todas las categorías")) {
            categoria = null;
        }

        if (cuenta.equals("Todas las cuentas")) {
            cuenta = null;
        }

        String[] rangoFechas = obtenerRangoFechas(periodo);

        listaMovimientos = dbHelper.consultarConFiltros(
                categoria,
                cuenta,
                rangoFechas[0],
                rangoFechas[1]
        );

        adapter.actualizarLista(listaMovimientos);
    }


    private String[] obtenerRangoFechas(String periodo) {

        Calendar fechaInicial = Calendar.getInstance();
        Calendar fechaFinal = Calendar.getInstance();

        if (periodo.equals("Todos los periodos")) {
            return new String[]{null, null};
        } else if (periodo.equals("Este mes")) {

            fechaInicial.set(Calendar.DAY_OF_MONTH, 1);

        } else if (periodo.equals("Mes anterior")) {

            fechaInicial.add(Calendar.MONTH, -1);
            fechaInicial.set(Calendar.DAY_OF_MONTH, 1);

            fechaFinal.set(Calendar.DAY_OF_MONTH, 1);
            fechaFinal.add(Calendar.DAY_OF_MONTH, -1);

        } else if (periodo.equals("Últimos 3 meses")) {

            fechaInicial.add(Calendar.MONTH, -3);
        }

        SimpleDateFormat formatoFecha =
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        return new String[]{
                formatoFecha.format(fechaInicial.getTime()),
                formatoFecha.format(fechaFinal.getTime())
        };
    }


    private void actualizarTotales() {

        Calendar fechaInicial = Calendar.getInstance();
        fechaInicial.set(Calendar.DAY_OF_MONTH, 1);

        Calendar fechaFinal = Calendar.getInstance();
        fechaFinal.set(
                Calendar.DAY_OF_MONTH,
                fechaFinal.getActualMaximum(Calendar.DAY_OF_MONTH)
        );

        SimpleDateFormat formatoFecha =
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        String inicioMes = formatoFecha.format(fechaInicial.getTime());
        String finMes = formatoFecha.format(fechaFinal.getTime());

        long totalIngresos = dbHelper.consultarTotalPorTipo(
                movimiento.INGRESO,
                inicioMes,
                finMes
        );

        long totalGastos = dbHelper.consultarTotalPorTipo(
                movimiento.GASTO,
                inicioMes,
                finMes
        );

        java.text.NumberFormat formatoMonto =
                java.text.NumberFormat.getIntegerInstance(
                        new Locale("es", "CO")
                );

        tvTotalIngresos.setText("$" + formatoMonto.format(totalIngresos));
        tvTotalGastos.setText("$" + formatoMonto.format(totalGastos));
    }

}




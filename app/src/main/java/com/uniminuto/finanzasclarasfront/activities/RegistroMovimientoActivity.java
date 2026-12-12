package com.uniminuto.finanzasclarasfront.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.uniminuto.finanzasclarasfront.R;
import com.uniminuto.finanzasclarasfront.model.movimientos.MovimientoDBHelper;
import com.uniminuto.finanzasclarasfront.model.movimientos.movimiento;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RegistroMovimientoActivity extends AppCompatActivity {

    private TextView tvFechaMovimiento;
    private EditText etMontoMovimiento;
    private EditText etDescripcionMovimiento;

    private Spinner spinnerTipoMovimiento;
    private Spinner spinnerCuentaMovimiento;
    private Spinner spinnerCategoriaMovimiento;

    private MovimientoDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_movimiento);

        dbHelper = new MovimientoDBHelper(this);

        spinnerTipoMovimiento = findViewById(R.id.spinnerTipoMovimiento);
        spinnerCuentaMovimiento = findViewById(R.id.spinnerCuentaMovimiento);
        spinnerCategoriaMovimiento = findViewById(R.id.spinnerCategoriaMovimiento);

        tvFechaMovimiento = findViewById(R.id.tvFechaMovimiento);
        etMontoMovimiento = findViewById(R.id.etMontoMovimiento);
        etDescripcionMovimiento = findViewById(R.id.etDescripcionMovimiento);

        Button btnGuardarMovimiento =
                findViewById(R.id.btnGuardarMovimiento);

        configurarSelectores();
        configurarFecha();

        btnGuardarMovimiento.setOnClickListener(v -> guardarMovimiento());
    }

    private void configurarSelectores() {

        ArrayAdapter<CharSequence> adapterTipo =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.tipos_movimiento,
                        android.R.layout.simple_spinner_item
                );

        adapterTipo.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerTipoMovimiento.setAdapter(adapterTipo);

        ArrayAdapter<CharSequence> adapterCuenta =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.cuentas_movimiento,
                        android.R.layout.simple_spinner_item
                );

        adapterCuenta.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerCuentaMovimiento.setAdapter(adapterCuenta);

        ArrayAdapter<CharSequence> adapterCategoria =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.categorias_movimiento,
                        android.R.layout.simple_spinner_item
                );

        adapterCategoria.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerCategoriaMovimiento.setAdapter(adapterCategoria);
    }

    private void configurarFecha() {

        tvFechaMovimiento.setOnClickListener(v -> {

            Calendar calendario = Calendar.getInstance();

            DatePickerDialog selectorFecha = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {

                        Calendar fechaSeleccionada = Calendar.getInstance();
                        fechaSeleccionada.set(year, month, dayOfMonth);

                        SimpleDateFormat formatoFecha =
                                new SimpleDateFormat(
                                        "yyyy-MM-dd",
                                        Locale.getDefault()
                                );

                        tvFechaMovimiento.setText(
                                formatoFecha.format(fechaSeleccionada.getTime())
                        );
                    },
                    calendario.get(Calendar.YEAR),
                    calendario.get(Calendar.MONTH),
                    calendario.get(Calendar.DAY_OF_MONTH)
            );

            selectorFecha.show();
        });
    }

    private void guardarMovimiento() {

        String tipoSeleccionado =
                spinnerTipoMovimiento.getSelectedItem().toString();

        String cuenta =
                spinnerCuentaMovimiento.getSelectedItem().toString();

        String categoria =
                spinnerCategoriaMovimiento.getSelectedItem().toString();

        String montoTexto =
                etMontoMovimiento.getText().toString().trim();

        String fecha = tvFechaMovimiento.getText().toString().trim();

        String descripcion =
                etDescripcionMovimiento.getText().toString().trim();

        if (spinnerTipoMovimiento.getSelectedItemPosition() == 0) {
            Toast.makeText(this, R.string.error_tipo_movimiento,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (montoTexto.isEmpty()) {
            etMontoMovimiento.setError(
                    getString(R.string.error_monto_vacio)
            );
            etMontoMovimiento.requestFocus();
            return;
        }

        long monto;

        try {
            monto = Long.parseLong(montoTexto);

            if (monto <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            etMontoMovimiento.setError(
                    getString(R.string.error_monto_invalido)
            );
            etMontoMovimiento.requestFocus();
            return;
        }

        if (spinnerCuentaMovimiento.getSelectedItemPosition() == 0) {
            Toast.makeText(this, R.string.error_cuenta,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (spinnerCategoriaMovimiento.getSelectedItemPosition() == 0) {
            Toast.makeText(this, R.string.error_categoria,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (fecha.equals(getString(R.string.seleccionar_fecha))
                || fecha.isEmpty()) {
            Toast.makeText(this, R.string.error_fecha,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String tipo;

        if (tipoSeleccionado.equals("Ingreso")) {
            tipo = movimiento.INGRESO;
        } else {
            tipo = movimiento.GASTO;
        }

        movimiento nuevoMovimiento = new movimiento(
                tipo,
                monto,
                cuenta,
                categoria,
                fecha,
                descripcion
        );

        long resultado = dbHelper.insertarMovimiento(nuevoMovimiento);

        if (resultado != -1) {

            Toast.makeText(this, R.string.movimiento_guardado,
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this, R.string.error_guardar_movimiento,
                    Toast.LENGTH_SHORT).show();
        }
    }
}



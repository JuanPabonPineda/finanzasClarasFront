package com.uniminuto.finanzasclarasfront.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.uniminuto.finanzasclarasfront.R;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.uniminuto.finanzasclarasfront.adapter.MovimientoAdapter;
import com.uniminuto.finanzasclarasfront.model.movimientos.movimiento;
import java.util.ArrayList;

public class MovimientosActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_movimientos);

        RecyclerView recyclerMovimientos = findViewById(R.id.recyclerMovimientos);

        // Crear la lista que almacenará los movimientos
        ArrayList<movimiento> listaMovimientos = new ArrayList<>();
        // movimientos de prueba
        listaMovimientos.add(new movimiento(
                movimiento.INGRESO,
                2500000,
                "Cuenta de ahorros",
                "Salario",
                "10 dic 2026",
                "Pago de salario"
        ));

        listaMovimientos.add(new movimiento(
                movimiento.GASTO,
                85000,
                "Efectivo",
                "Alimentación",
                "10 dic 2026",
                "Compra de mercado"
        ));

        listaMovimientos.add(new movimiento(
                movimiento.GASTO,
                45000,
                "Cuenta de ahorros",
                "Transporte",
                "9 dic 2026",
                "Transporte semanal"
        ));

        // Configurar la organización vertical de la lista
        recyclerMovimientos.setLayoutManager(new LinearLayoutManager(this));

        // Conectar la lista con el adaptador
        MovimientoAdapter adapter = new MovimientoAdapter(listaMovimientos);
        recyclerMovimientos.setAdapter(adapter);

    }
}

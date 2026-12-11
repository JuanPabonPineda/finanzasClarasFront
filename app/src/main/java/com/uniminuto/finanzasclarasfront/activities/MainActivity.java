package com.uniminuto.finanzasclarasfront.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uniminuto.finanzasclarasfront.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // HU-03: "Ver cuentas" abre la gestión de cuentas
        findViewById(R.id.tvSeeAccounts).setOnClickListener(v ->
                startActivity(new Intent(this, AccountsActivity.class)));

        // HU-04: la tarjeta "Gastos por categoría" abre la gestión de categorías
        findViewById(R.id.categoryList).setOnClickListener(v ->
                startActivity(new Intent(this, CategoriesActivity.class)));
    }
}
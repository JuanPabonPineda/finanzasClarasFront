package com.uniminuto.finanzasclarasfront.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uniminuto.finanzasclarasfront.R;

import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.uniminuto.finanzasclarasfront.activities.MovimientosActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        // Configurar los espacios de la pantalla
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_moves) {

                Intent intent = new Intent(
                        MainActivity.this,
                        MovimientosActivity.class
                );

                // Abrir la pantalla de movimientos
                startActivity(intent);

                return true;
            }

            return true;
        });
    }
}
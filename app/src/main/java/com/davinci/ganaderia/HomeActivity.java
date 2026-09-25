package com.davinci.ganaderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.davinci.ganaderia.data.RodeoMock;

/**
 * Pantalla principal.
 *
 * Cuatro accesos grandes a las secciones del sistema y una tira de resumen
 * del rodeo. Los numeros del resumen no estan escritos en el XML: se leen
 * del repositorio en onResume, asi vuelven actualizados cuando el usuario
 * regresa de agregar un animal o de marcar un descarte.
 */
public class HomeActivity extends AppCompatActivity {

    private RodeoMock rodeo;

    private TextView txtTotalCabezas;
    private TextView txtDescarte;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        rodeo = RodeoMock.getInstancia();

        txtTotalCabezas = findViewById(R.id.txtTotalCabezas);
        txtDescarte = findViewById(R.id.txtDescarte);

        configurarNavegacion();
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarResumen();
    }

    private void configurarNavegacion() {
        LinearLayout btnAnimales = findViewById(R.id.btnAnimales);
        LinearLayout btnProductividad = findViewById(R.id.btnProductividad);
        LinearLayout btnParicion = findViewById(R.id.btnParicion);
        LinearLayout btnVacunacion = findViewById(R.id.btnVacunacion);

        btnAnimales.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, AnimalesActivity.class));
            }
        });

        btnProductividad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, ProductividadActivity.class));
            }
        });

        // Estas dos secciones existen en el sistema real pero quedan fuera
        // del alcance de este parcial: se avisa en vez de dejar el boton mudo.
        View.OnClickListener pendiente = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(HomeActivity.this,
                        "Esta sección no entra en el parcial",
                        Toast.LENGTH_SHORT).show();
            }
        };
        btnParicion.setOnClickListener(pendiente);
        btnVacunacion.setOnClickListener(pendiente);
    }

    private void actualizarResumen() {
        txtTotalCabezas.setText(String.valueOf(rodeo.getTotalCabezas()));
        txtDescarte.setText(String.valueOf(rodeo.getCandidatasDescarte().size()));
    }
}

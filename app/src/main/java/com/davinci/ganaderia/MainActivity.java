package com.davinci.ganaderia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvCabezas;
    private TextView tvPariciones;
    private TextView tvADescartar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvCabezas = findViewById(R.id.tvCabezas);
        tvPariciones = findViewById(R.id.tvPariciones);
        tvADescartar = findViewById(R.id.tvADescartar);

        findViewById(R.id.btnAnimales).setOnClickListener(v ->
                startActivity(new Intent(this, AnimalesActivity.class)));

        findViewById(R.id.btnProductividad).setOnClickListener(v ->
                startActivity(new Intent(this, ProductividadActivity.class)));

        // Estas dos secciones no forman parte de las tres pantallas del parcial
        findViewById(R.id.btnParicion).setOnClickListener(v ->
                Toast.makeText(this, R.string.proximamente, Toast.LENGTH_SHORT).show());

        findViewById(R.id.btnVacunacion).setOnClickListener(v ->
                Toast.makeText(this, R.string.proximamente, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Se actualiza al volver de las otras pantallas
        tvCabezas.setText(String.valueOf(Rodeo.cabezas()));
        tvPariciones.setText(String.valueOf(Rodeo.pariciones()));
        tvADescartar.setText(String.valueOf(Rodeo.aDescartar()));
    }
}

package com.davinci.ganaderia;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class ProductividadActivity extends AppCompatActivity {

    private TextView tvKpiParicion;
    private TextView tvKpiVientres;
    private TextView tvKpiDescarte;
    private LinearLayout llDescarte;
    private LinearLayout llRodeo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_productividad);

        tvKpiParicion = findViewById(R.id.tvKpiParicion);
        tvKpiVientres = findViewById(R.id.tvKpiVientres);
        tvKpiDescarte = findViewById(R.id.tvKpiDescarte);
        llDescarte = findViewById(R.id.llDescarte);
        llRodeo = findViewById(R.id.llRodeo);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        render();
    }

    private void render() {
        List<Animal> vientres = Rodeo.vientres();

        tvKpiParicion.setText(getString(R.string.formato_porcentaje, Rodeo.porcentajeParicion()));
        tvKpiVientres.setText(String.valueOf(vientres.size()));
        tvKpiDescarte.setText(String.valueOf(Rodeo.aDescartar()));

        llDescarte.removeAllViews();
        llRodeo.removeAllViews();

        for (Animal vientre : vientres) {
            if (vientre.isDescarte()) {
                llDescarte.addView(crearFilaDescarte(vientre));
            } else {
                llRodeo.addView(crearFilaRodeo(vientre));
            }
        }
    }

    private View crearFilaRodeo(final Animal vientre) {
        View fila = LayoutInflater.from(this).inflate(R.layout.item_vientre, llRodeo, false);

        ((TextView) fila.findViewById(R.id.tvNombreVientre)).setText(vientre.getNombre());
        ((TextView) fila.findViewById(R.id.tvDetalleVientre)).setText(
                getString(R.string.productividad_detalle_rodeo,
                        vientre.getCaravana(), vientre.getMesesSinParir()));
        UiUtil.estilizarEstado(this, (TextView) fila.findViewById(R.id.tvEstadoVientre),
                vientre.isPrenada());

        fila.findViewById(R.id.btnMarcarDescarte).setOnClickListener(v -> {
            vientre.setDescarte(true);
            Toast.makeText(this, getString(R.string.productividad_toast_marcado,
                    vientre.getNombre()), Toast.LENGTH_SHORT).show();
            render();
        });
        return fila;
    }

    private View crearFilaDescarte(final Animal vientre) {
        View fila = LayoutInflater.from(this)
                .inflate(R.layout.item_vientre_descarte, llDescarte, false);

        ((TextView) fila.findViewById(R.id.tvNombreVientre)).setText(vientre.getNombre());
        ((TextView) fila.findViewById(R.id.tvDetalleVientre)).setText(
                getString(R.string.productividad_detalle_descarte,
                        vientre.getCaravana(), vientre.getMesesSinParir()));
        // El badge rojo "Vacía" ya viene en el layout; si esta preñada se muestra en verde
        if (vientre.isPrenada()) {
            UiUtil.estilizarEstado(this, (TextView) fila.findViewById(R.id.tvEstadoVientre), true);
        }

        fila.findViewById(R.id.btnQuitarDescarte).setOnClickListener(v -> {
            vientre.setDescarte(false);
            Toast.makeText(this, getString(R.string.productividad_toast_desmarcado,
                    vientre.getNombre()), Toast.LENGTH_SHORT).show();
            render();
        });
        return fila;
    }
}

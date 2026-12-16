package com.davinci.ganaderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.davinci.ganaderia.data.RodeoMock;
import com.davinci.ganaderia.model.Animal;

import java.util.List;

/**
 * Productividad de vientres.
 *
 * Es la pantalla que le da sentido al sistema: cruza cuanto hace que cada
 * vaca no pare contra el umbral de 18 meses y separa las candidatas a
 * descarte del resto del rodeo. Marcar o desmarcar una vaca mueve la card
 * de una seccion a la otra y recalcula los indicadores de arriba.
 */
public class ProductividadActivity extends AppCompatActivity {

    private RodeoMock rodeo;

    private TextView tvKpiParicion;
    private TextView tvKpiVientres;
    private TextView tvKpiDescarte;

    private LinearLayout llDescarte;
    private LinearLayout llRodeo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_productividad);

        rodeo = RodeoMock.getInstancia();

        tvKpiParicion = findViewById(R.id.tvKpiParicion);
        tvKpiVientres = findViewById(R.id.tvKpiVientres);
        tvKpiDescarte = findViewById(R.id.tvKpiDescarte);

        llDescarte = findViewById(R.id.llDescarte);
        llRodeo = findViewById(R.id.llRodeo);

        ImageView btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        dibujarPantalla();
    }

    /** Recalcula indicadores y rehace las dos listas. */
    private void dibujarPantalla() {
        actualizarIndicadores();

        llDescarte.removeAllViews();
        llRodeo.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);

        List<Animal> candidatas = rodeo.getCandidatasDescarte();
        if (candidatas.isEmpty()) {
            llDescarte.addView(crearMensajeVacio(
                    getString(R.string.productividad_sin_candidatas)));
        } else {
            for (Animal a : candidatas) {
                View card = inflater.inflate(R.layout.item_vientre, llDescarte, false);
                completarCard(card, a, true);
                llDescarte.addView(card);
            }
        }

        for (Animal a : rodeo.getVientresSanos()) {
            View card = inflater.inflate(R.layout.item_vientre, llRodeo, false);
            completarCard(card, a, false);
            llRodeo.addView(card);
        }
    }

    private void actualizarIndicadores() {
        tvKpiParicion.setText(getString(R.string.formato_porcentaje, rodeo.getPorcentajeParicion()));
        tvKpiVientres.setText(String.valueOf(rodeo.getVientres().size()));
        tvKpiDescarte.setText(String.valueOf(rodeo.getCandidatasDescarte().size()));
    }

    private void completarCard(View card, final Animal animal, boolean esCandidata) {
        TextView tvNombre = card.findViewById(R.id.tvNombreVientre);
        TextView tvDetalle = card.findViewById(R.id.tvDetalleVientre);
        TextView tvEstado = card.findViewById(R.id.tvEstadoVientre);
        Button btnMarcar = card.findViewById(R.id.btnMarcarDescarte);

        tvNombre.setText(animal.getTitulo());

        // El layout tiene una sola linea de detalle, asi que se combina el
        // tiempo sin parir con el historial del vientre.
        tvDetalle.setText(animal.getTextoSinParir() + " · " + animal.getTextoHistorial());

        if (esCandidata) {
            tvDetalle.setTextColor(ContextCompat.getColor(this, R.color.rojo_descarte));
        } else {
            tvDetalle.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
        }

        if (animal.isPrenada()) {
            tvEstado.setText(R.string.productividad_etiqueta_prenada);
            tvEstado.setBackgroundResource(R.drawable.bg_badge_verde);
            tvEstado.setTextColor(ContextCompat.getColor(this, R.color.verde_oscuro));
        } else {
            tvEstado.setText(R.string.productividad_etiqueta_vacia);
            tvEstado.setBackgroundResource(R.drawable.bg_badge_rojo);
            tvEstado.setTextColor(ContextCompat.getColor(this, R.color.rojo_descarte));
        }

        if (animal.isMarcadaDescarte()) {
            btnMarcar.setText(R.string.productividad_btn_desmarcar);
            btnMarcar.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
        } else {
            btnMarcar.setText(R.string.productividad_btn_marcar);
            btnMarcar.setTextColor(ContextCompat.getColor(this, R.color.rojo_descarte));
        }

        // Tocar la card (fuera del boton) abre la ficha del animal.
        // Los datos viajan en el Intent como extras, igual que desde el listado.
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(AnimalDetalleActivity.crearIntent(
                        ProductividadActivity.this, animal));
            }
        });

        btnMarcar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean marcadaAhora = !animal.isMarcadaDescarte();
                animal.setMarcadaDescarte(marcadaAhora);

                // El cambio tambien se guarda en Firestore
                rodeo.actualizarDescarte(animal, new RodeoMock.ResultadoListener() {
                    @Override
                    public void onResultado(boolean ok) {
                        if (!ok) {
                            Toast.makeText(ProductividadActivity.this,
                                    R.string.error_guardar_nube,
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                int mensaje = marcadaAhora
                        ? R.string.productividad_toast_marcado
                        : R.string.productividad_toast_desmarcado;
                Toast.makeText(ProductividadActivity.this,
                        getString(mensaje, animal.getTitulo()),
                        Toast.LENGTH_SHORT).show();

                // La card cambia de seccion, asi que se redibuja todo
                dibujarPantalla();
            }
        });
    }

    /** TextView armado en Java para el caso de lista vacia. */
    private TextView crearMensajeVacio(String texto) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        tv.setLayoutParams(params);
        tv.setText(texto);
        tv.setTextColor(ContextCompat.getColor(this, R.color.texto_terciario));
        tv.setTextSize(14);
        tv.setPadding(
                getResources().getDimensionPixelSize(R.dimen.espacio_m),
                getResources().getDimensionPixelSize(R.dimen.espacio_l),
                getResources().getDimensionPixelSize(R.dimen.espacio_m),
                getResources().getDimensionPixelSize(R.dimen.espacio_l));
        tv.setBackgroundResource(R.drawable.bg_card);
        return tv;
    }
}
package com.davinci.ganaderia;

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

    private TextView kpiParicion;
    private TextView kpiVientres;
    private TextView kpiDescarte;

    private LinearLayout contenedorDescarte;
    private LinearLayout contenedorRodeo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_productividad);

        rodeo = RodeoMock.getInstancia();

        kpiParicion = findViewById(R.id.kpiParicion);
        kpiVientres = findViewById(R.id.kpiVientres);
        kpiDescarte = findViewById(R.id.kpiDescarte);

        contenedorDescarte = findViewById(R.id.contenedorDescarte);
        contenedorRodeo = findViewById(R.id.contenedorRodeo);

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

        contenedorDescarte.removeAllViews();
        contenedorRodeo.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);

        List<Animal> candidatas = rodeo.getCandidatasDescarte();
        if (candidatas.isEmpty()) {
            contenedorDescarte.addView(crearMensajeVacio(
                    "Ningún vientre supera los 18 meses sin parir"));
        } else {
            for (Animal a : candidatas) {
                View card = inflater.inflate(R.layout.item_vientre, contenedorDescarte, false);
                completarCard(card, a, true);
                contenedorDescarte.addView(card);
            }
        }

        for (Animal a : rodeo.getVientresSanos()) {
            View card = inflater.inflate(R.layout.item_vientre, contenedorRodeo, false);
            completarCard(card, a, false);
            contenedorRodeo.addView(card);
        }
    }

    private void actualizarIndicadores() {
        kpiParicion.setText(getString(R.string.formato_porcentaje, rodeo.getPorcentajeParicion()));
        kpiVientres.setText(String.valueOf(rodeo.getVientres().size()));
        kpiDescarte.setText(String.valueOf(rodeo.getCandidatasDescarte().size()));
    }

    private void completarCard(View card, final Animal animal, boolean esCandidata) {
        TextView txtCaravana = card.findViewById(R.id.txtCaravana);
        TextView txtSinParir = card.findViewById(R.id.txtSinParir);
        TextView txtDatos = card.findViewById(R.id.txtDatos);
        TextView badge = card.findViewById(R.id.badgeEstado);
        Button btnDescarte = card.findViewById(R.id.btnDescarte);

        txtCaravana.setText(animal.getTitulo());
        txtSinParir.setText(animal.getTextoSinParir());
        txtDatos.setText(animal.getTextoHistorial());

        if (esCandidata) {
            card.setBackgroundResource(R.drawable.bg_card_descarte);
            txtSinParir.setTextColor(ContextCompat.getColor(this, R.color.rojo_descarte));
        } else {
            card.setBackgroundResource(R.drawable.bg_card);
            txtSinParir.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
        }

        if (animal.isPrenada()) {
            badge.setText(R.string.productividad_etiqueta_prenada);
            badge.setBackgroundResource(R.drawable.bg_badge_verde);
            badge.setTextColor(ContextCompat.getColor(this, R.color.verde_oscuro));
        } else {
            badge.setText(R.string.productividad_etiqueta_vacia);
            badge.setBackgroundResource(R.drawable.bg_badge_rojo);
            badge.setTextColor(ContextCompat.getColor(this, R.color.rojo_descarte));
        }

        if (animal.isMarcadaDescarte()) {
            btnDescarte.setText(R.string.productividad_btn_desmarcar);
            btnDescarte.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
        } else {
            btnDescarte.setText(R.string.productividad_btn_marcar);
            btnDescarte.setTextColor(ContextCompat.getColor(this, R.color.rojo_descarte));
        }

        btnDescarte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean marcadaAhora = !animal.isMarcadaDescarte();
                animal.setMarcadaDescarte(marcadaAhora);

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

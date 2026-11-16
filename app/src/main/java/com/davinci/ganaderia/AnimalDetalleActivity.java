package com.davinci.ganaderia;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.davinci.ganaderia.model.Animal;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;

public class AnimalDetalleActivity extends AppCompatActivity {

    // ===== Claves de los extras =====
    public static final String EXTRA_CARAVANA = "extra_caravana";
    public static final String EXTRA_NOMBRE = "extra_nombre";
    public static final String EXTRA_CATEGORIA = "extra_categoria";
    public static final String EXTRA_RAZA = "extra_raza";
    public static final String EXTRA_EDAD = "extra_edad";
    public static final String EXTRA_ES_VIENTRE = "extra_es_vientre";
    public static final String EXTRA_PRENADA = "extra_prenada";
    public static final String EXTRA_DESCARTE = "extra_descarte";
    public static final String EXTRA_MESES_SIN_PARIR = "extra_meses_sin_parir";
    public static final String EXTRA_CRIAS = "extra_crias";
    public static final String EXTRA_ULTIMO_PARTO = "extra_ultimo_parto";
    public static final String EXTRA_FOTO_URL = "extra_foto_url";

    /**
     * Arma el Intent con todos los extras de un animal.
     *
     * Se expone como metodo estatico de esta clase para que las pantallas
     * que abren la ficha no tengan que conocer las claves una por una: le
     * pasan el animal y reciben el Intent listo para lanzar.
     */
    public static Intent crearIntent(Context origen, Animal animal) {
        Intent intent = new Intent(origen, AnimalDetalleActivity.class);

        intent.putExtra(EXTRA_CARAVANA, animal.getCaravana());
        intent.putExtra(EXTRA_NOMBRE, animal.getNombre());
        intent.putExtra(EXTRA_CATEGORIA, animal.getCategoria());
        intent.putExtra(EXTRA_RAZA, animal.getRaza());
        intent.putExtra(EXTRA_EDAD, animal.getEdadAnios());
        intent.putExtra(EXTRA_ES_VIENTRE, animal.esVientre());
        intent.putExtra(EXTRA_PRENADA, animal.isPrenada());
        intent.putExtra(EXTRA_DESCARTE,
                animal.isMarcadaDescarte() || animal.superaUmbralDescarte());
        intent.putExtra(EXTRA_MESES_SIN_PARIR, animal.getMesesSinParir());
        intent.putExtra(EXTRA_CRIAS, animal.getCriasTotales());
        intent.putExtra(EXTRA_ULTIMO_PARTO, animal.getUltimoParto());

        intent.putExtra(EXTRA_FOTO_URL, animal.getFotoUrl());

        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animal_detalle);

        leerExtrasYMostrar();
        configurarBotones();
    }

    private void leerExtrasYMostrar() {
        Intent intent = getIntent();

        String caravana = intent.getStringExtra(EXTRA_CARAVANA);
        String nombre = intent.getStringExtra(EXTRA_NOMBRE);
        String categoria = intent.getStringExtra(EXTRA_CATEGORIA);
        String raza = intent.getStringExtra(EXTRA_RAZA);
        int edad = intent.getIntExtra(EXTRA_EDAD, 0);
        boolean esVientre = intent.getBooleanExtra(EXTRA_ES_VIENTRE, false);
        boolean prenada = intent.getBooleanExtra(EXTRA_PRENADA, false);
        boolean enDescarte = intent.getBooleanExtra(EXTRA_DESCARTE, false);
        int mesesSinParir = intent.getIntExtra(EXTRA_MESES_SIN_PARIR, -1);
        int crias = intent.getIntExtra(EXTRA_CRIAS, 0);
        String ultimoParto = intent.getStringExtra(EXTRA_ULTIMO_PARTO);

        // ----- Identificacion -----
        TextView tvCaravana = findViewById(R.id.tvCaravana);
        TextView tvSubtitulo = findViewById(R.id.tvSubtitulo);

        if (nombre == null || nombre.isEmpty()) {
            tvCaravana.setText(caravana);
        } else {
            tvCaravana.setText(getString(R.string.detalle_formato_titulo, caravana, nombre));
        }
        tvSubtitulo.setText(getString(R.string.detalle_formato_subtitulo, categoria, raza));

        FrameLayout flAvatar = findViewById(R.id.flAvatar);
        flAvatar.setBackgroundResource(colorAvatar(categoria, enDescarte));

        String fotoUrl = intent.getStringExtra(EXTRA_FOTO_URL);
        ImageView imgFoto = findViewById(R.id.imgFoto);
        if (fotoUrl != null && !fotoUrl.isEmpty()) {
            GlideUrl glideUrl = new GlideUrl(fotoUrl,
                    new LazyHeaders.Builder()
                            .addHeader("User-Agent", "GanaderiaApp/1.0 (Android)")
                            .build());
            Glide.with(this).load(glideUrl).circleCrop().into(imgFoto);
        }

        // ----- Badge de estado -----
        TextView tvBadge = findViewById(R.id.tvBadge);
        if (enDescarte) {
            tvBadge.setVisibility(View.VISIBLE);
            tvBadge.setText(R.string.home_descarte);
            tvBadge.setBackgroundResource(R.drawable.bg_badge_rojo);
            tvBadge.setTextColor(ContextCompat.getColor(this, R.color.rojo_descarte));
        } else if (prenada) {
            tvBadge.setVisibility(View.VISIBLE);
            tvBadge.setText(R.string.productividad_etiqueta_prenada);
            tvBadge.setBackgroundResource(R.drawable.bg_badge_verde);
            tvBadge.setTextColor(ContextCompat.getColor(this, R.color.verde_oscuro));
        } else {
            tvBadge.setVisibility(View.GONE);
        }

        // ----- Datos generales -----
        TextView tvCategoria = findViewById(R.id.tvCategoria);
        TextView tvEdad = findViewById(R.id.tvEdad);
        TextView tvRaza = findViewById(R.id.tvRaza);
        TextView tvEstado = findViewById(R.id.tvEstado);

        tvCategoria.setText(categoria);
        tvEdad.setText(getResources().getQuantityString(R.plurals.anios, edad, edad));
        tvRaza.setText(raza);
        tvEstado.setText(enDescarte
                ? R.string.detalle_estado_descarte
                : R.string.detalle_estado_activo);

        // ----- Datos reproductivos: solo tienen sentido en un vientre -----
        LinearLayout llReproductivos = findViewById(R.id.llReproductivos);
        if (!esVientre) {
            llReproductivos.setVisibility(View.GONE);
            return;
        }

        llReproductivos.setVisibility(View.VISIBLE);

        TextView tvSinParir = findViewById(R.id.tvSinParir);
        TextView tvCrias = findViewById(R.id.tvCrias);
        TextView tvUltimoParto = findViewById(R.id.tvUltimoParto);

        if (mesesSinParir < 0) {
            tvSinParir.setText(R.string.detalle_sin_partos);
            tvSinParir.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
        } else {
            tvSinParir.setText(getString(R.string.detalle_sin_parir, mesesSinParir));
            tvSinParir.setTextColor(ContextCompat.getColor(this,
                    enDescarte ? R.color.rojo_descarte : R.color.texto_primario));
        }

        tvCrias.setText(getResources().getQuantityString(R.plurals.crias, crias, crias));

        if (ultimoParto == null || ultimoParto.isEmpty()) {
            tvUltimoParto.setVisibility(View.GONE);
        } else {
            tvUltimoParto.setVisibility(View.VISIBLE);
            tvUltimoParto.setText(getString(R.string.detalle_ultimo_parto, ultimoParto));
        }

        LinearLayout llAviso = findViewById(R.id.llAvisoDescarte);
        llAviso.setVisibility(enDescarte ? View.VISIBLE : View.GONE);
    }

    private void configurarBotones() {
        View.OnClickListener volver = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };

        ImageView btnVolver = findViewById(R.id.btnVolver);
        Button btnVolverPie = findViewById(R.id.btnVolverPie);

        btnVolver.setOnClickListener(volver);
        btnVolverPie.setOnClickListener(volver);
    }

    /** Mismo codigo de color que usa el listado, para no perder la referencia visual. */
    private int colorAvatar(String categoria, boolean enDescarte) {
        if (Animal.CAT_TORO.equals(categoria)) {
            return R.drawable.bg_avatar_amarillo;
        }
        if (Animal.CAT_TERNERO.equals(categoria) || Animal.CAT_TERNERA.equals(categoria)) {
            return R.drawable.bg_avatar_verde;
        }
        if (enDescarte) {
            return R.drawable.bg_avatar_rojo;
        }
        if (Animal.CAT_VACA.equals(categoria) || Animal.CAT_VAQUILLONA.equals(categoria)) {
            return R.drawable.bg_avatar_naranja;
        }
        return R.drawable.bg_avatar_azul;
    }
}

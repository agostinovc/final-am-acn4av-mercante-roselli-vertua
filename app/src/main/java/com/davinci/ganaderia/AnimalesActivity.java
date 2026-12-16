package com.davinci.ganaderia;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.davinci.ganaderia.data.RodeoMock;
import com.davinci.ganaderia.model.Animal;

import java.util.List;

/**
 * Listado de animales del rodeo.
 *
 * Toda la lista se construye en runtime: el XML solo define un LinearLayout
 * vacio dentro de un ScrollView, y las cards se inflan y agregan desde aca.
 * El boton de alta agrega un animal nuevo al rodeo y la lista se redibuja
 * con el animal incluido, que es el comportamiento dinamico de la pantalla.
 */
public class AnimalesActivity extends AppCompatActivity {

    private RodeoMock rodeo;

    private LinearLayout llAnimales;
    private EditText etBuscar;
    private TextView tvContador;

    private TextView chipTodos;
    private TextView chipVientres;
    private TextView chipTerneros;
    private TextView chipToros;

    private String filtroActivo = "todos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animales);

        rodeo = RodeoMock.getInstancia();

        llAnimales = findViewById(R.id.llAnimales);
        etBuscar = findViewById(R.id.etBuscar);
        tvContador = findViewById(R.id.tvContador);

        chipTodos = findViewById(R.id.chipTodos);
        chipVientres = findViewById(R.id.chipVientres);
        chipTerneros = findViewById(R.id.chipTerneros);
        chipToros = findViewById(R.id.chipToros);

        configurarVolver();
        configurarBuscador();
        configurarChips();
        configurarBotonAgregar();

        dibujarLista();
    }

    private void configurarVolver() {
        View btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /** La lista se refiltra con cada tecla, sin boton de buscar. */
    private void configurarBuscador() {
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                dibujarLista();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void configurarChips() {
        chipTodos.setOnClickListener(crearListenerChip("todos"));
        chipVientres.setOnClickListener(crearListenerChip("vientres"));
        chipTerneros.setOnClickListener(crearListenerChip("terneros"));
        chipToros.setOnClickListener(crearListenerChip("toros"));
    }

    private View.OnClickListener crearListenerChip(final String filtro) {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                filtroActivo = filtro;
                pintarChips();
                dibujarLista();
            }
        };
    }

    /** Marca visualmente cual de los cuatro filtros esta activo. */
    private void pintarChips() {
        aplicarEstiloChip(chipTodos, filtroActivo.equals("todos"));
        aplicarEstiloChip(chipVientres, filtroActivo.equals("vientres"));
        aplicarEstiloChip(chipTerneros, filtroActivo.equals("terneros"));
        aplicarEstiloChip(chipToros, filtroActivo.equals("toros"));
    }

    private void aplicarEstiloChip(TextView chip, boolean activo) {
        if (activo) {
            chip.setBackgroundResource(R.drawable.bg_chip_activo);
            chip.setTextColor(ContextCompat.getColor(this, R.color.blanco));
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip);
            chip.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
        }
    }

    private void configurarBotonAgregar() {
        findViewById(R.id.btnAgregarAnimal).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogoAgregar();
            }
        });
    }

    private void mostrarDialogoAgregar() {
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(pad, pad / 2, pad, 0);

        final EditText etCaravana = new EditText(this);
        etCaravana.setHint(R.string.nuevo_hint_caravana);
        form.addView(etCaravana);

        final EditText etNombre = new EditText(this);
        etNombre.setHint(R.string.nuevo_hint_nombre);
        form.addView(etNombre);

        final Spinner spCategoria = new Spinner(this);
        final String[] categorias = {Animal.CAT_TERNERO, Animal.CAT_TERNERA,
                Animal.CAT_VAQUILLONA, Animal.CAT_NOVILLITO, Animal.CAT_VACA, Animal.CAT_TORO};
        spCategoria.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categorias));
        form.addView(spCategoria);

        final Spinner spRaza = new Spinner(this);
        final String[] razas = {"Aberdeen Angus", "Hereford", "Braford", "Brangus"};
        spRaza.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, razas));
        form.addView(spRaza);

        final EditText etEdad = new EditText(this);
        etEdad.setHint(R.string.nuevo_hint_edad);
        etEdad.setInputType(InputType.TYPE_CLASS_NUMBER);
        form.addView(etEdad);

        final AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle(R.string.nuevo_titulo)
                .setView(form)
                .setPositiveButton(R.string.nuevo_guardar, null)
                .setNegativeButton(R.string.nuevo_cancelar, null)
                .create();
        dialogo.show();

        // Se sobreescribe el click para que no se cierre si hay errores
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String caravana = etCaravana.getText().toString().trim();
                String edadTxt = etEdad.getText().toString().trim();
                if (caravana.isEmpty() || edadTxt.isEmpty()) {
                    Toast.makeText(AnimalesActivity.this, R.string.nuevo_error_campos,
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                if (rodeo.existeCaravana(caravana)) {
                    Toast.makeText(AnimalesActivity.this, R.string.nuevo_error_repetida,
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                String nombre = etNombre.getText().toString().trim();
                if (nombre.isEmpty()) nombre = null;
                String categoria = (String) spCategoria.getSelectedItem();
                String raza = (String) spRaza.getSelectedItem();
                int edad = Integer.parseInt(edadTxt);

                boolean vientre = Animal.CAT_VACA.equals(categoria)
                        || Animal.CAT_VAQUILLONA.equals(categoria);
                Animal nuevo = new Animal(caravana, nombre, categoria, raza, edad,
                        vientre ? 0 : -1, 0, vientre ? "sin registro" : null,
                        false, false, null);

                rodeo.agregarAnimal(nuevo);
                rodeo.guardarAnimal(nuevo, new RodeoMock.ResultadoListener() {
                    @Override
                    public void onResultado(boolean ok) {
                        if (!ok) {
                            Toast.makeText(AnimalesActivity.this,
                                    R.string.error_guardar_nube, Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                filtroActivo = "todos";
                pintarChips();
                etBuscar.setText("");
                dibujarLista();
                Toast.makeText(AnimalesActivity.this,
                        getString(R.string.animales_toast_agregado, nuevo.getTitulo()),
                        Toast.LENGTH_SHORT).show();
                dialogo.dismiss();
            }
        });
    }

    /**
     * Rehace la lista completa: limpia el contenedor y vuelve a inflar una
     * card por cada animal que pase los filtros activos.
     */
    private void dibujarLista() {
        llAnimales.removeAllViews();

        String texto = etBuscar.getText().toString();
        List<Animal> visibles = rodeo.filtrar(texto, filtroActivo);

        tvContador.setText(getString(R.string.animales_contador, visibles.size()));

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Animal animal : visibles) {
            View card = inflater.inflate(R.layout.item_animal, llAnimales, false);
            completarCard(card, animal);
            llAnimales.addView(card);
        }
    }

    /** Llena una card inflada con los datos de un animal. */
    private void completarCard(View card, final Animal animal) {
        TextView tvNombre = card.findViewById(R.id.tvNombreAnimal);
        TextView tvDetalle = card.findViewById(R.id.tvDetalleAnimal);
        TextView tvEstado = card.findViewById(R.id.tvEstadoAnimal);
        ImageView imgAvatar = card.findViewById(R.id.imgAvatarAnimal);

        tvNombre.setText(animal.getTitulo());
        tvDetalle.setText(animal.getDetalle());

        imgAvatar.setBackgroundResource(colorAvatarSegunCategoria(animal));

        GlideUrl glideUrl = new GlideUrl(
                animal.getFotoUrl(),
                new LazyHeaders.Builder()
                        .addHeader("User-Agent", "GanaderiaApp/1.0 (Android)")
                        .build()
        );

        Glide.with(this)
                .load(glideUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_animal)
                .error(R.drawable.ic_animal)
                .into(imgAvatar);

        // El estado solo aparece cuando hay algo que avisar
        if (animal.isMarcadaDescarte() || animal.superaUmbralDescarte()) {
            tvEstado.setVisibility(View.VISIBLE);
            tvEstado.setText(R.string.home_descarte);
            tvEstado.setBackgroundResource(R.drawable.bg_badge_rojo);
            tvEstado.setTextColor(ContextCompat.getColor(this, R.color.rojo_descarte));
        } else if (animal.isPrenada()) {
            tvEstado.setVisibility(View.VISIBLE);
            tvEstado.setText(R.string.productividad_etiqueta_prenada);
            tvEstado.setBackgroundResource(R.drawable.bg_badge_verde);
            tvEstado.setTextColor(ContextCompat.getColor(this, R.color.verde_oscuro));
        } else {
            tvEstado.setVisibility(View.GONE);
        }

        card.setOnClickListener(v -> startActivity(
                AnimalDetalleActivity.crearIntent(this, animal)));
    }

    /** Cada categoria tiene su color de avatar para leer la lista de un vistazo. */
    private int colorAvatarSegunCategoria(Animal animal) {
        if (animal.esToro()) {
            return R.drawable.bg_avatar_amarillo;
        }
        if (animal.esTernero()) {
            return R.drawable.bg_avatar_verde;
        }
        if (animal.isMarcadaDescarte() || animal.superaUmbralDescarte()) {
            return R.drawable.bg_avatar_rojo;
        }
        if (animal.esVientre()) {
            return R.drawable.bg_avatar_naranja;
        }
        return R.drawable.bg_avatar_azul;
    }
}
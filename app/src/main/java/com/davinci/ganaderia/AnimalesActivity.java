package com.davinci.ganaderia;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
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
 * Listado de animales del rodeo.
 *
 * Toda la lista se construye en runtime: el XML solo define un LinearLayout
 * vacio dentro de un ScrollView, y las cards se inflan y agregan desde aca.
 * El boton de alta agrega un animal nuevo al rodeo y la lista se redibuja
 * con el animal incluido, que es el comportamiento dinamico de la pantalla.
 */
public class AnimalesActivity extends AppCompatActivity {

    private RodeoMock rodeo;

    private LinearLayout contenedorAnimales;
    private EditText inputBuscar;
    private TextView txtContador;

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

        contenedorAnimales = findViewById(R.id.contenedorAnimales);
        inputBuscar = findViewById(R.id.inputBuscar);
        txtContador = findViewById(R.id.txtContador);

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
        ImageView btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /** La lista se refiltra con cada tecla, sin boton de buscar. */
    private void configurarBuscador() {
        inputBuscar.addTextChangedListener(new TextWatcher() {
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
        Button btnAgregar = findViewById(R.id.btnAgregar);
        btnAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Animal nuevo = rodeo.agregarAnimalNuevo();

                // Si hay un filtro puesto que esconderia al animal recien
                // creado, se limpia para que el usuario vea el resultado.
                if (!filtroActivo.equals("todos") && !filtroActivo.equals("terneros")) {
                    filtroActivo = "todos";
                    pintarChips();
                }
                inputBuscar.setText("");

                dibujarLista();

                Toast.makeText(AnimalesActivity.this,
                        getString(R.string.animales_toast_agregado, nuevo.getTitulo()),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Rehace la lista completa: limpia el contenedor y vuelve a inflar una
     * card por cada animal que pase los filtros activos.
     */
    private void dibujarLista() {
        contenedorAnimales.removeAllViews();

        String texto = inputBuscar.getText().toString();
        List<Animal> visibles = rodeo.filtrar(texto, filtroActivo);

        txtContador.setText(getString(R.string.animales_contador, visibles.size()));

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Animal animal : visibles) {
            View card = inflater.inflate(R.layout.item_animal, contenedorAnimales, false);
            completarCard(card, animal);
            contenedorAnimales.addView(card);
        }
    }

    /** Llena una card inflada con los datos de un animal. */
    private void completarCard(View card, final Animal animal) {
        TextView txtCaravana = card.findViewById(R.id.txtCaravana);
        TextView txtDetalle = card.findViewById(R.id.txtDetalle);
        TextView badge = card.findViewById(R.id.badgeEstado);
        FrameLayout avatar = card.findViewById(R.id.contenedorAvatar);

        txtCaravana.setText(animal.getTitulo());
        txtDetalle.setText(animal.getDetalle());

        avatar.setBackgroundResource(colorAvatarSegunCategoria(animal));

        // El badge solo aparece cuando hay algo que avisar
        if (animal.isMarcadaDescarte() || animal.superaUmbralDescarte()) {
            badge.setVisibility(View.VISIBLE);
            badge.setText(R.string.home_descarte);
            badge.setBackgroundResource(R.drawable.bg_badge_rojo);
            badge.setTextColor(ContextCompat.getColor(this, R.color.rojo_descarte));
        } else if (animal.isPrenada()) {
            badge.setVisibility(View.VISIBLE);
            badge.setText(R.string.productividad_etiqueta_prenada);
            badge.setBackgroundResource(R.drawable.bg_badge_verde);
            badge.setTextColor(ContextCompat.getColor(this, R.color.verde_oscuro));
        } else {
            badge.setVisibility(View.GONE);
        }

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AnimalesActivity.this,
                        getString(R.string.animales_toast_seleccion,
                                animal.getTitulo(), animal.getDetalle()),
                        Toast.LENGTH_SHORT).show();
            }
        });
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

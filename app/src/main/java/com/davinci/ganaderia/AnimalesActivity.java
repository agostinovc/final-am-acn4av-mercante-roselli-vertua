package com.davinci.ganaderia;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class AnimalesActivity extends AppCompatActivity {

    private LinearLayout llAnimales;
    private EditText etBuscar;
    private TextView tvContador;
    private TextView chipTodos;
    private TextView chipVientres;
    private TextView chipTerneros;
    private TextView chipToros;

    /** null = todos */
    private Animal.Categoria filtro = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animales);

        llAnimales = findViewById(R.id.llAnimales);
        etBuscar = findViewById(R.id.etBuscar);
        tvContador = findViewById(R.id.tvContador);
        chipTodos = findViewById(R.id.chipTodos);
        chipVientres = findViewById(R.id.chipVientres);
        chipTerneros = findViewById(R.id.chipTerneros);
        chipToros = findViewById(R.id.chipToros);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
        findViewById(R.id.btnAgregarAnimal).setOnClickListener(v -> mostrarDialogoNuevo());

        chipTodos.setOnClickListener(v -> seleccionarFiltro(null));
        chipVientres.setOnClickListener(v -> seleccionarFiltro(Animal.Categoria.VIENTRE));
        chipTerneros.setOnClickListener(v -> seleccionarFiltro(Animal.Categoria.TERNERO));
        chipToros.setOnClickListener(v -> seleccionarFiltro(Animal.Categoria.TORO));

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                render();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        seleccionarFiltro(null);
    }

    private void seleccionarFiltro(Animal.Categoria categoria) {
        filtro = categoria;
        estilizarChip(chipTodos, categoria == null);
        estilizarChip(chipVientres, categoria == Animal.Categoria.VIENTRE);
        estilizarChip(chipTerneros, categoria == Animal.Categoria.TERNERO);
        estilizarChip(chipToros, categoria == Animal.Categoria.TORO);
        render();
    }

    private void estilizarChip(TextView chip, boolean activo) {
        chip.setBackgroundResource(activo ? R.drawable.bg_chip_activo : R.drawable.bg_chip);
        chip.setTextColor(ContextCompat.getColor(this,
                activo ? R.color.blanco : R.color.texto_primario));
        chip.setTypeface(null, activo ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void render() {
        tvContador.setText(getString(R.string.animales_contador, Rodeo.cabezas()));

        llAnimales.removeAllViews();
        String busqueda = etBuscar.getText().toString().trim().toLowerCase(Locale.getDefault());
        LayoutInflater inflater = LayoutInflater.from(this);

        for (final Animal animal : Rodeo.todos()) {
            if (filtro != null && animal.getCategoria() != filtro) {
                continue;
            }
            if (!busqueda.isEmpty()
                    && !animal.getNombre().toLowerCase(Locale.getDefault()).contains(busqueda)
                    && !animal.getCaravana().toLowerCase(Locale.getDefault()).contains(busqueda)) {
                continue;
            }

            View fila = inflater.inflate(R.layout.item_animal, llAnimales, false);
            String categoria = getString(animal.getCategoriaResId());

            ((TextView) fila.findViewById(R.id.tvNombreAnimal)).setText(animal.getNombre());
            ((TextView) fila.findViewById(R.id.tvDetalleAnimal)).setText(
                    getString(R.string.animales_detalle, animal.getCaravana(), categoria));

            estilizarAvatar((ImageView) fila.findViewById(R.id.imgAvatarAnimal),
                    animal.getCategoria());

            TextView estado = fila.findViewById(R.id.tvEstadoAnimal);
            if (animal.getCategoria() == Animal.Categoria.VIENTRE) {
                UiUtil.estilizarEstado(this, estado, animal.isPrenada());
            } else {
                estado.setVisibility(View.GONE);
            }

            fila.setOnClickListener(v -> Toast.makeText(this,
                    getString(R.string.animales_toast_seleccion, animal.getNombre(), categoria),
                    Toast.LENGTH_SHORT).show());

            llAnimales.addView(fila);
        }
    }

    /** Vientres en verde, terneros en azul, toros en naranja. */
    private void estilizarAvatar(ImageView avatar, Animal.Categoria categoria) {
        int fondo;
        int color;
        switch (categoria) {
            case TERNERO:
                fondo = R.drawable.bg_avatar_azul;
                color = R.color.azul_vacunacion;
                break;
            case TORO:
                fondo = R.drawable.bg_avatar_naranja;
                color = R.color.naranja_animales;
                break;
            default:
                fondo = R.drawable.bg_avatar_verde;
                color = R.color.verde_oscuro;
                break;
        }
        avatar.setBackgroundResource(fondo);
        avatar.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, color)));
    }

    private void mostrarDialogoNuevo() {
        int margen = (int) (16 * getResources().getDisplayMetrics().density);

        LinearLayout formulario = new LinearLayout(this);
        formulario.setOrientation(LinearLayout.VERTICAL);
        formulario.setPadding(margen, margen, margen, 0);

        final EditText etNombre = new EditText(this);
        etNombre.setHint(R.string.dialogo_nombre);
        etNombre.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        formulario.addView(etNombre);

        final EditText etCaravana = new EditText(this);
        etCaravana.setHint(R.string.dialogo_caravana);
        etCaravana.setInputType(InputType.TYPE_CLASS_NUMBER);
        formulario.addView(etCaravana);

        final Spinner spCategoria = new Spinner(this);
        spCategoria.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{
                        getString(R.string.categoria_vaca),
                        getString(R.string.categoria_ternero),
                        getString(R.string.categoria_toro)}));
        formulario.addView(spCategoria);

        final AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle(R.string.animales_btn_nuevo)
                .setView(formulario)
                .setNegativeButton(R.string.dialogo_cancelar, null)
                .setPositiveButton(R.string.dialogo_guardar, null)
                .create();

        // Se define el click aca para que el dialogo no se cierre si faltan datos
        dialogo.setOnShowListener(d -> dialogo.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String nombre = etNombre.getText().toString().trim();
                    String caravana = etCaravana.getText().toString().trim();
                    if (nombre.isEmpty() || caravana.isEmpty()) {
                        Toast.makeText(this, R.string.dialogo_error_vacio,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Animal.Categoria categoria;
                    switch (spCategoria.getSelectedItemPosition()) {
                        case 1:
                            categoria = Animal.Categoria.TERNERO;
                            break;
                        case 2:
                            categoria = Animal.Categoria.TORO;
                            break;
                        default:
                            categoria = Animal.Categoria.VIENTRE;
                            break;
                    }

                    Rodeo.agregar(new Animal(nombre, caravana, categoria, false, 0));
                    Toast.makeText(this, getString(R.string.animales_toast_agregado, nombre),
                            Toast.LENGTH_SHORT).show();
                    dialogo.dismiss();
                    render();
                }));

        dialogo.show();
    }
}

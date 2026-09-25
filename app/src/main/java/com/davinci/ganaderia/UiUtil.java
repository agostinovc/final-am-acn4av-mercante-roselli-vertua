package com.davinci.ganaderia;

import android.content.Context;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

final class UiUtil {

    private UiUtil() { }

    /** Badge de estado: Preñada (verde) o Vacía (amarillo). */
    static void estilizarEstado(Context contexto, TextView badge, boolean prenada) {
        if (prenada) {
            badge.setText(R.string.productividad_etiqueta_prenada);
            badge.setBackgroundResource(R.drawable.bg_badge_verde);
            badge.setTextColor(ContextCompat.getColor(contexto, R.color.verde_oscuro));
        } else {
            badge.setText(R.string.productividad_etiqueta_vacia);
            badge.setBackgroundResource(R.drawable.bg_badge_amarillo);
            badge.setTextColor(ContextCompat.getColor(contexto, R.color.amarillo_alerta));
        }
    }
}

package com.davinci.ganaderia;

import java.util.ArrayList;
import java.util.List;

/** Datos del rodeo en memoria (sin base de datos), compartidos entre pantallas. */
public final class Rodeo {

    private static final List<Animal> ANIMALES = new ArrayList<>();

    static {
        ANIMALES.add(new Animal("Lucera", "0231", Animal.Categoria.VIENTRE, true, 8));
        ANIMALES.add(new Animal("Morocha", "0114", Animal.Categoria.VIENTRE, false, 22));
        ANIMALES.add(new Animal("Clavelina", "0187", Animal.Categoria.VIENTRE, true, 5));
        ANIMALES.add(new Animal("Estrella", "0203", Animal.Categoria.VIENTRE, false, 11));
        ANIMALES.add(new Animal("Paloma", "0145", Animal.Categoria.VIENTRE, true, 9));
        ANIMALES.add(new Animal("Negra", "0098", Animal.Categoria.VIENTRE, false, 20));
        ANIMALES.add(new Animal("Colorada", "0256", Animal.Categoria.VIENTRE, true, 6));
        ANIMALES.add(new Animal("Tito", "0301", Animal.Categoria.TERNERO, false, 0));
        ANIMALES.add(new Animal("Manchita", "0302", Animal.Categoria.TERNERO, false, 0));
        ANIMALES.add(new Animal("Bruno", "0303", Animal.Categoria.TERNERO, false, 0));
        ANIMALES.add(new Animal("Rey", "0011", Animal.Categoria.TORO, false, 0));
        ANIMALES.add(new Animal("Tornado", "0012", Animal.Categoria.TORO, false, 0));
    }

    private Rodeo() { }

    public static List<Animal> todos() { return ANIMALES; }

    public static void agregar(Animal animal) { ANIMALES.add(animal); }

    public static int cabezas() { return ANIMALES.size(); }

    public static List<Animal> vientres() {
        List<Animal> resultado = new ArrayList<>();
        for (Animal a : ANIMALES) {
            if (a.getCategoria() == Animal.Categoria.VIENTRE) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    /** Vientres que parieron en los ultimos 12 meses. */
    public static int pariciones() {
        int total = 0;
        for (Animal a : vientres()) {
            if (a.getMesesSinParir() <= 12) {
                total++;
            }
        }
        return total;
    }

    /** Porcentaje de parición = pariciones del año / vientres. */
    public static int porcentajeParicion() {
        int vientres = vientres().size();
        if (vientres == 0) {
            return 0;
        }
        return Math.round(100f * pariciones() / vientres);
    }

    public static int aDescartar() {
        int total = 0;
        for (Animal a : vientres()) {
            if (a.isDescarte()) {
                total++;
            }
        }
        return total;
    }
}

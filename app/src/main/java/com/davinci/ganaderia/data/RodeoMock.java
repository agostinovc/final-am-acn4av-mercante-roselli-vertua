package com.davinci.ganaderia.data;

import com.davinci.ganaderia.model.Animal;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Datos de prueba en memoria.
 *
 * Este parcial no usa base de datos: el rodeo vive en un singleton para que
 * las tres pantallas compartan el mismo estado mientras la app esta abierta.
 * Los datos imitan un rodeo de cria real de unas 50 cabezas: mayoria de
 * vientres, un toro, terneros del año y algunos novillitos para venta.
 */
public class RodeoMock {

    private static RodeoMock instancia;

    private final List<Animal> animales = new ArrayList<>();
    private final Random random = new Random();

    // Nombres y razas para generar animales nuevos con contenido realista
    private final String[] nombresPosibles = {
            "La Overa", "La Tostada", "La Rubia", "La Parda", "La Cebruna",
            "La Tapada", "La Gateada", "La Barcina", "La Yaguané", "La Rosilla"
    };
    private final String[] razasPosibles = {
            "Aberdeen Angus", "Hereford", "Braford", "Brangus"
    };

    private RodeoMock() {
        cargarRodeoInicial();
    }

    public static synchronized RodeoMock getInstancia() {
        if (instancia == null) {
            instancia = new RodeoMock();
        }
        return instancia;
    }

    private void cargarRodeoInicial() {
        // --- Toro de servicio ---
        animales.add(new Animal("T-01", "El Morocho", Animal.CAT_TORO, "Aberdeen Angus", 4));

        // --- Vientres productivos ---
        animales.add(new Animal("0142", "La Rosa", Animal.CAT_VACA, "Aberdeen Angus",
                6, 3, 5, "mar 2026", true, false));
        animales.add(new Animal("0098", "La Manchada", Animal.CAT_VACA, "Hereford",
                5, 5, 4, "ene 2026", true, false));
        animales.add(new Animal("0156", "La Colorada", Animal.CAT_VACA, "Aberdeen Angus",
                7, 4, 6, "feb 2026", true, false));
        animales.add(new Animal("0177", "La Blanca", Animal.CAT_VACA, "Braford",
                4, 6, 3, "dic 2025", true, false));
        animales.add(new Animal("0183", "La Pintada", Animal.CAT_VACA, "Hereford",
                5, 8, 4, "oct 2025", false, false));
        animales.add(new Animal("0201", "La Oscura", Animal.CAT_VACA, "Brangus",
                6, 11, 5, "jul 2025", false, false));

        // --- Vientres candidatos a descarte (mas de 18 meses sin parir) ---
        animales.add(new Animal("0089", "La Negra", Animal.CAT_VACA, "Hereford",
                8, 28, 4, "feb 2024", false, true));
        animales.add(new Animal("0134", null, Animal.CAT_VACA, "Aberdeen Angus",
                6, 24, 3, "jun 2024", false, true));
        animales.add(new Animal("0067", "La Pampita", Animal.CAT_VACA, "Braford",
                10, 22, 7, "ago 2024", false, true));

        // --- Vaquillona de reposicion ---
        animales.add(new Animal("0210", null, Animal.CAT_VAQUILLONA, "Aberdeen Angus",
                2, -1, 0, null, false, false));

        // --- Terneros del año ---
        animales.add(new Animal("0231", null, Animal.CAT_TERNERA, "Aberdeen Angus", 1));
        animales.add(new Animal("0232", null, Animal.CAT_TERNERO, "Hereford", 1));
        animales.add(new Animal("0233", null, Animal.CAT_TERNERA, "Braford", 1));

        // --- Novillitos para invernada ---
        animales.add(new Animal("0215", null, Animal.CAT_NOVILLITO, "Aberdeen Angus", 2));
        animales.add(new Animal("0216", null, Animal.CAT_NOVILLITO, "Hereford", 2));
    }

    public List<Animal> getTodos() {
        return animales;
    }

    /** Vientres en edad reproductiva, para la pantalla de productividad. */
    public List<Animal> getVientres() {
        List<Animal> resultado = new ArrayList<>();
        for (Animal a : animales) {
            if (a.esVientre()) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    public List<Animal> getCandidatasDescarte() {
        List<Animal> resultado = new ArrayList<>();
        for (Animal a : getVientres()) {
            if (a.isMarcadaDescarte() || a.superaUmbralDescarte()) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    public List<Animal> getVientresSanos() {
        List<Animal> resultado = new ArrayList<>();
        for (Animal a : getVientres()) {
            if (!a.isMarcadaDescarte() && !a.superaUmbralDescarte()) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    /**
     * Filtra el listado por texto libre y por categoria.
     * Imita el filtro que hace el backend del sistema real.
     */
    public List<Animal> filtrar(String texto, String filtroCategoria) {
        List<Animal> resultado = new ArrayList<>();
        String busqueda = texto == null ? "" : texto.trim().toLowerCase();

        for (Animal a : animales) {
            boolean coincideTexto = busqueda.isEmpty()
                    || a.getCaravana().toLowerCase().contains(busqueda)
                    || (a.getNombre() != null && a.getNombre().toLowerCase().contains(busqueda));

            boolean coincideCategoria;
            switch (filtroCategoria) {
                case "vientres":
                    coincideCategoria = a.esVientre();
                    break;
                case "terneros":
                    coincideCategoria = a.esTernero();
                    break;
                case "toros":
                    coincideCategoria = a.esToro();
                    break;
                default:
                    coincideCategoria = true;
            }

            if (coincideTexto && coincideCategoria) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    /**
     * Da de alta un animal nuevo con datos verosimiles.
     * Lo usa el boton "Agregar animal" del listado para demostrar el
     * comportamiento dinamico de la pantalla.
     */
    public Animal agregarAnimalNuevo() {
        int numero = 240 + animales.size();
        String caravana = String.format("%04d", numero);
        boolean hembra = random.nextBoolean();
        String categoria = hembra ? Animal.CAT_TERNERA : Animal.CAT_TERNERO;
        String raza = razasPosibles[random.nextInt(razasPosibles.length)];

        // Las terneras a veces llevan nombre, los machos no
        String nombre = null;
        if (hembra && random.nextBoolean()) {
            nombre = nombresPosibles[random.nextInt(nombresPosibles.length)];
        }

        Animal nuevo = new Animal(caravana, nombre, categoria, raza, 1);
        animales.add(nuevo);
        return nuevo;
    }

    public int getTotalCabezas() {
        return animales.size();
    }

    /**
     * Porcentaje de pariciones del ultimo año: vientres que parieron en los
     * ultimos 12 meses sobre el total de vientres. Es el indicador principal
     * de eficiencia de un rodeo de cria.
     */
    public int getPorcentajeParicion() {
        List<Animal> vientres = getVientres();
        if (vientres.isEmpty()) {
            return 0;
        }
        int parieron = 0;
        for (Animal a : vientres) {
            int meses = a.getMesesSinParir();
            if (meses >= 0 && meses <= 12) {
                parieron++;
            }
        }
        return Math.round((parieron * 100f) / vientres.size());
    }
}

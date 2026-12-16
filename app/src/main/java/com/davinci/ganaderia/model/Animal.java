package com.davinci.ganaderia.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Representa un animal del rodeo.
 *
 * La estructura refleja el modelo real del sistema de gestion ganadera
 * (caravana, categoria derivada de edad y sexo, trazabilidad de partos e imagen).
 */
public class Animal {

    // Categorias posibles, derivadas de edad + sexo en el sistema real
    public static final String CAT_TERNERO = "Ternero";
    public static final String CAT_TERNERA = "Ternera";
    public static final String CAT_VAQUILLONA = "Vaquillona";
    public static final String CAT_NOVILLITO = "Novillito";
    public static final String CAT_VACA = "Vaca";
    public static final String CAT_TORO = "Toro";

    private static final String FOTO_DEFAULT =
            "https://commons.wikimedia.org/wiki/Special:FilePath/Cow_female_black_white.jpg?width=600";

    private final String caravana;
    private final String nombre;
    private final String categoria;
    private final String raza;
    private final int edadAnios;
    private final String fotoUrl;

    // Solo aplica a vientres
    private final int mesesSinParir;   // -1 = nunca pario
    private final int criasTotales;
    private final String ultimoParto;  // texto legible, ej "feb 2024"
    private final boolean prenada;

    private boolean marcadaDescarte;

    public Animal(String caravana, String nombre, String categoria, String raza,
                  int edadAnios, int mesesSinParir, int criasTotales,
                  String ultimoParto, boolean prenada, boolean marcadaDescarte,
                  String fotoUrl) {
        this.caravana = caravana;
        this.nombre = nombre;
        this.categoria = categoria;
        this.raza = raza;
        this.edadAnios = edadAnios;
        this.mesesSinParir = mesesSinParir;
        this.criasTotales = criasTotales;
        this.ultimoParto = ultimoParto;
        this.prenada = prenada;
        this.marcadaDescarte = marcadaDescarte;
        this.fotoUrl = (fotoUrl == null || fotoUrl.isEmpty()) ? FOTO_DEFAULT : fotoUrl;
    }

    /** Constructor completo sin URL explicita (compatibilidad). */
    public Animal(String caravana, String nombre, String categoria, String raza,
                  int edadAnios, int mesesSinParir, int criasTotales,
                  String ultimoParto, boolean prenada, boolean marcadaDescarte) {
        this(caravana, nombre, categoria, raza, edadAnios, mesesSinParir,
                criasTotales, ultimoParto, prenada, marcadaDescarte, FOTO_DEFAULT);
    }

    /** Constructor corto con foto para animales que no son vientres. */
    public Animal(String caravana, String nombre, String categoria, String raza,
                  int edadAnios, String fotoUrl) {
        this(caravana, nombre, categoria, raza, edadAnios, -1, 0, null, false, false, fotoUrl);
    }

    /** Constructor corto sin URL explicita (compatibilidad). */
    public Animal(String caravana, String nombre, String categoria, String raza, int edadAnios) {
        this(caravana, nombre, categoria, raza, edadAnios, -1, 0, null, false, false, FOTO_DEFAULT);
    }

    public String getCaravana() { return caravana; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public String getRaza() { return raza; }
    public int getEdadAnios() { return edadAnios; }
    public String getFotoUrl() { return fotoUrl; }
    public int getMesesSinParir() { return mesesSinParir; }
    public int getCriasTotales() { return criasTotales; }
    public String getUltimoParto() { return ultimoParto; }
    public boolean isPrenada() { return prenada; }

    public boolean isMarcadaDescarte() { return marcadaDescarte; }
    public void setMarcadaDescarte(boolean marcadaDescarte) {
        this.marcadaDescarte = marcadaDescarte;
    }

    /**
     * Datos del animal tal como se guardan en Firestore
     * (un documento por animal dentro de usuarios/{uid}/animales).
     */
    public Map<String, Object> toMap() {
        Map<String, Object> datos = new HashMap<>();
        datos.put("caravana", caravana);
        datos.put("nombre", nombre);
        datos.put("categoria", categoria);
        datos.put("raza", raza);
        datos.put("edadAnios", edadAnios);
        datos.put("mesesSinParir", mesesSinParir);
        datos.put("criasTotales", criasTotales);
        datos.put("ultimoParto", ultimoParto);
        datos.put("prenada", prenada);
        datos.put("marcadaDescarte", marcadaDescarte);
        datos.put("fotoUrl", fotoUrl);
        return datos;
    }

    /** Reconstruye un animal a partir de un documento de Firestore. */
    public static Animal desdeMapa(Map<String, Object> datos) {
        return new Animal(
                (String) datos.get("caravana"),
                (String) datos.get("nombre"),
                (String) datos.get("categoria"),
                (String) datos.get("raza"),
                entero(datos.get("edadAnios"), 0),
                entero(datos.get("mesesSinParir"), -1),
                entero(datos.get("criasTotales"), 0),
                (String) datos.get("ultimoParto"),
                Boolean.TRUE.equals(datos.get("prenada")),
                Boolean.TRUE.equals(datos.get("marcadaDescarte")),
                (String) datos.get("fotoUrl"));
    }

    /** Firestore devuelve los numeros como Long; se pasan a int con un valor por defecto. */
    private static int entero(Object valor, int porDefecto) {
        return valor instanceof Number ? ((Number) valor).intValue() : porDefecto;
    }

    /** Titulo para mostrar: caravana y, si tiene, el nombre del animal. */
    public String getTitulo() {
        if (nombre == null || nombre.isEmpty()) {
            return caravana;
        }
        return caravana + " · " + nombre;
    }

    /** Linea secundaria del listado: categoria, edad y raza. */
    public String getDetalle() {
        String edad = edadAnios == 1 ? "1 año" : edadAnios + " años";
        return categoria + " · " + edad + " · " + raza;
    }

    /** Es un vientre en edad reproductiva (vaca o vaquillona). */
    public boolean esVientre() {
        return CAT_VACA.equals(categoria) || CAT_VAQUILLONA.equals(categoria);
    }

    /** Es una cria joven, menor a un año. */
    public boolean esTernero() {
        return CAT_TERNERO.equals(categoria) || CAT_TERNERA.equals(categoria);
    }

    public boolean esToro() {
        return CAT_TORO.equals(categoria);
    }

    /**
     * Umbral de descarte del sistema real: una vaca deberia parir una vez
     * por año. Pasados 18 meses sin parir se vuelve candidata a descarte.
     */
    public boolean superaUmbralDescarte() {
        return mesesSinParir >= 18;
    }

    public String getTextoSinParir() {
        if (mesesSinParir < 0) {
            return "Sin partos registrados";
        }
        return "Sin parir hace " + mesesSinParir + " meses";
    }

    public String getTextoHistorial() {
        String edad = edadAnios == 1 ? "1 año" : edadAnios + " años";
        String crias = criasTotales == 1 ? "1 cría" : criasTotales + " crías";
        if (ultimoParto == null) {
            return edad + " · " + crias;
        }
        return edad + " · " + crias + " · último parto " + ultimoParto;
    }
}
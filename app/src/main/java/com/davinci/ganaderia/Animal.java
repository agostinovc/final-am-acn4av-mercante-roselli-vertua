package com.davinci.ganaderia;

public class Animal {

    public enum Categoria { VIENTRE, TERNERO, TORO }

    private final String nombre;
    private final String caravana;
    private final Categoria categoria;
    private final boolean prenada;
    private final int mesesSinParir;
    private boolean descarte;

    public Animal(String nombre, String caravana, Categoria categoria,
                  boolean prenada, int mesesSinParir) {
        this.nombre = nombre;
        this.caravana = caravana;
        this.categoria = categoria;
        this.prenada = prenada;
        this.mesesSinParir = mesesSinParir;
        // Candidata a descarte: vientre que no pare hace mas de 18 meses
        this.descarte = categoria == Categoria.VIENTRE && mesesSinParir > 18;
    }

    public String getNombre() { return nombre; }

    public String getCaravana() { return caravana; }

    public Categoria getCategoria() { return categoria; }

    public boolean isPrenada() { return prenada; }

    public int getMesesSinParir() { return mesesSinParir; }

    public boolean isDescarte() { return descarte; }

    public void setDescarte(boolean descarte) { this.descarte = descarte; }

    /** Nombre de la categoria en singular (Vaca / Ternero / Toro). */
    public int getCategoriaResId() {
        switch (categoria) {
            case VIENTRE:
                return R.string.categoria_vaca;
            case TERNERO:
                return R.string.categoria_ternero;
            default:
                return R.string.categoria_toro;
        }
    }
}

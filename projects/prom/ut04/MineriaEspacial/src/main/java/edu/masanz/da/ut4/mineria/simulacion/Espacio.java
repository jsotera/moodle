package edu.masanz.da.ut4.mineria.simulacion;

import edu.masanz.da.ut4.mineria.modelo.Asteroide;

/** Universo cargado: objetos nuevos para cada partida y metadatos de su mapa. */
public class Espacio {
    private Asteroide base;
    private String idUniverso;
    private String nombre;
    private String categoria;
    private int numeroAsteroides;
    private int profundidad;

    /** Conserva la base y los datos del universo, sin incluir BASE en numeroAsteroides. */
    public Espacio(Asteroide base, String idUniverso, String nombre, String categoria, int numeroAsteroides, int profundidad) {
        this.base = base;
        this.idUniverso = idUniverso;
        this.nombre = nombre;
        this.categoria = categoria;
        this.numeroAsteroides = numeroAsteroides;
        this.profundidad = profundidad;
    }
    /** Devuelve el objeto BASE. */
    public Asteroide getBase() { return base; }
    /** Devuelve el ID estable del universo. */
    public String getIdUniverso() { return idUniverso; }
    /** Devuelve el nombre del universo. */
    public String getNombre() { return nombre; }
    /** Devuelve la categoría del catálogo. */
    public String getCategoria() { return categoria; }
    /** Devuelve el número de asteroides, sin contar BASE. */
    public int getNumeroAsteroides() { return numeroAsteroides; }
    /** Devuelve la mayor distancia mínima desde BASE, medida en saltos. */
    public int getProfundidad() { return profundidad; }
    /** Describe los metadatos del mapa cargado. */
    @Override public String toString() {
        return "Universo " + idUniverso + " | " + nombre + " | " + categoria
                + " | Asteroides: " + numeroAsteroides + " | Profundidad: " + profundidad;
    }
}

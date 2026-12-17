package edu.masanz.da.ut4.mineria.modelo;

/** Almacén de un único tipo de mineral, inicialmente vacío. */
public class Bodega {
    private int capacidad;
    private int carga;

    /** Crea una bodega vacía; capacidad debe ser positiva. */
    public Bodega(int capacidad) {
        this.capacidad = capacidad;
        this.carga = 0;
    }

    /**
     * Guarda la cantidad completa si es positiva y cabe. No admite una parte.
     * Ante un rechazo, no modifica la carga.
     * @param cantidad unidades que se intentan almacenar
     * @return true si se ha guardado toda la cantidad
     */
    public boolean almacenar(int cantidad) {

        if (cantidad <= 0 || cantidad > getEspacioDisponible()) return false;
        carga += cantidad;
        return true;
    }

    /** Vacía la bodega y devuelve la carga que tenía antes de descargar. */
    public int descargar() {

        int anterior = carga;
        carga = 0;
        return anterior;
    }

    /** Devuelve cuántas unidades de mineral caben todavía. */
    public int getEspacioDisponible() {

        return capacidad - carga;
    }

    /** Devuelve la capacidad máxima. */
    public int getCapacidad() { return capacidad; }
    /** Devuelve la carga actual. */
    public int getCarga() { return carga; }
    /** Describe carga y capacidad. */
    @Override public String toString() { return carga + "/" + capacidad; }
}

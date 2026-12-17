package edu.masanz.da.ut4.mineria.modelo;

/** Depósito de energía. Se construye lleno y con capacidad positiva. */
public class Bateria {
    private int capacidad;
    private int energia;

    /** Crea una batería llena; capacidad debe ser mayor que cero. */
    public Bateria(int capacidad) {
        this.capacidad = capacidad;
        this.energia = capacidad;
    }

    /**
     * Intenta consumir una cantidad positiva. Si no alcanza la energía o la
     * cantidad no es positiva, devuelve false y no cambia el estado.
     * @param cantidad energía solicitada
     * @return true si se ha realizado el consumo completo
     */
    public boolean consumir(int cantidad) {

        if (cantidad <= 0 || cantidad > energia) return false;
        energia -= cantidad;
        return true;
    }

    /**
     * Añade energía hasta la capacidad máxima. Una cantidad no positiva no
     * modifica la batería. Devuelve lo añadido realmente, no lo solicitado.
     * @param cantidad energía ofrecida
     * @return unidades admitidas
     */
    public int recargar(int cantidad) {

        if (cantidad <= 0) return 0;
        int admitida = Math.min(cantidad, getEspacioDisponible());
        energia += admitida;
        return admitida;
    }

    /** Devuelve cuánta energía cabe todavía en la batería. */
    public int getEspacioDisponible() {

        return capacidad - energia;
    }

    /** Devuelve la capacidad máxima. */
    public int getCapacidad() { return capacidad; }
    /** Devuelve la energía actual. */
    public int getEnergia() { return energia; }
    /** Describe energía actual y capacidad. */
    @Override public String toString() { return energia + "/" + capacidad; }
}

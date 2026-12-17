package edu.masanz.da.ut4.mineria.modelo;

import edu.masanz.da.ut4.mineria.util.Conf;
import java.util.Random;

/** Nodo suministrado: recursos persistentes y hasta cuatro vecinos. */
public class Asteroide {
    private String id;
    private int minimo;
    private int maximo;
    private int totalMineral;
    private Random azar;
    private int ultimaExtraccion;
    private int combustible;
    private Asteroide conexion1;
    private Asteroide conexion2;
    private Asteroide conexion3;
    private Asteroide conexion4;

    /**
     * Construye un nodo con una fuente de azar nueva para sus extracciones.
     * totalMineral es la reserva inicial y puede superar el máximo por intento.
     * Con mineral, el intervalo debe cumplir 1 <= minimo <= maximo.
     * La base y los nodos sin mineral pueden usar intervalo 0..0.
     */
    public Asteroide(String id, int minimo, int maximo, int totalMineral, int combustible) {
        this.id = id;
        this.minimo = minimo;
        this.maximo = maximo;
        this.totalMineral = Math.max(0, totalMineral);
        this.combustible = Math.max(0, Math.min(combustible, Conf.MAX_COMBUSTIBLE_ASTEROIDE));
        this.azar = new Random();
    }

    /**
     * Une dos nodos con las opciones locales indicadas, ambas entre 1 y 4.
     * Los huecos deben estar libres. Crea también el enlace de vuelta.
     */
    public void conectar(int opcion, Asteroide otro, int opcionInversa) {
        if (otro == null || opcion < 1 || opcion > 4 || opcionInversa < 1 || opcionInversa > 4) {
            throw new IllegalArgumentException("Las conexiones deben estar entre 1 y 4 y apuntar a un nodo.");
        }
        if (getConexion(opcion) != null || otro.getConexion(opcionInversa) != null) {
            throw new IllegalArgumentException("No se puede ocupar una conexión que ya está asignada.");
        }
        asignarConexion(opcion, otro);
        otro.asignarConexion(opcionInversa, this);
    }

    /** Devuelve la conexión local 1..4, o null si está vacía o la opción no existe. */
    public Asteroide getConexion(int opcion) {
        return switch (opcion) {
            case 1 -> conexion1;
            case 2 -> conexion2;
            case 3 -> conexion3;
            case 4 -> conexion4;
            default -> null;
        };
    }

    /** Devuelve la opción local que apunta al objeto recibido, o 0 si no está conectado. */
    public int getOpcionHacia(Asteroide destino) {
        if (destino == null) return 0;
        if (conexion1 == destino) return 1;
        if (conexion2 == destino) return 2;
        if (conexion3 == destino) return 3;
        if (conexion4 == destino) return 4;
        return 0;
    }

    private void asignarConexion(int opcion, Asteroide destino) {
        switch (opcion) {
            case 1 -> conexion1 = destino;
            case 2 -> conexion2 = destino;
            case 3 -> conexion3 = destino;
            case 4 -> conexion4 = destino;
            default -> throw new IllegalArgumentException("Conexión no válida.");
        }
    }

    /**
     * Sortea una extracción dentro del intervalo efectivo y la resta de la
     * reserva, aunque después no quepa en la nave. Con reserva inferior al
     * mínimo se extrae entre 1 y lo restante; en otro caso, entre el mínimo
     * configurado y el menor de máximo y reserva. Ambos extremos se incluyen.
     * Un nodo vacío devuelve 0 y registra 0 como último resultado.
     */
    public int intentarExtraccion() {
        if (totalMineral == 0) {
            ultimaExtraccion = 0;
            return 0;
        }
        int desde = getMinimoExtraccion();
        int hasta = getMaximoExtraccion();
        ultimaExtraccion = desde + azar.nextInt(hasta - desde + 1);
        totalMineral -= ultimaExtraccion;
        return ultimaExtraccion;
    }

    /** Retira hasta la cantidad positiva solicitada; devuelve lo retirado. */
    public int retirarCombustible(int cantidad) {
        if (cantidad <= 0) return 0;
        int retirada = Math.min(cantidad, combustible);
        combustible -= retirada;
        return retirada;
    }

    /** Devuelve el identificador público. */
    public String getId() { return id; }
    /** Devuelve el mínimo configurado del intervalo nominal. */
    public int getMinimo() { return minimo; }
    /** Devuelve el máximo configurado por intento. */
    public int getMaximo() { return maximo; }
    /** Devuelve el mineral que todavía queda en el asteroide. */
    public int getTotalMineral() { return totalMineral; }
    /** Devuelve el mínimo efectivo del siguiente intento, o 0 si no queda mineral. */
    public int getMinimoExtraccion() {
        if (totalMineral == 0) return 0;
        return totalMineral < minimo ? 1 : minimo;
    }
    /** Devuelve el máximo efectivo del siguiente intento, o 0 si no queda mineral. */
    public int getMaximoExtraccion() { return Math.min(maximo, totalMineral); }
    /** Devuelve el último resultado revelado, o 0 antes de extraer. */
    public int getUltimaExtraccion() { return ultimaExtraccion; }
    /** Devuelve el combustible restante. */
    public int getCombustible() { return combustible; }
    /** Devuelve el identificador del nodo. */
    @Override public String toString() { return id; }
}

package edu.masanz.da.ut4.mineria.modelo;

import edu.masanz.da.ut4.mineria.util.Conf;

/** Modelo de la expedición. No lee ni imprime en la consola. */
public class Nave {
    private String nombre;
    private Bateria bateria;
    private Bodega bodega;
    private Asteroide base;
    private Asteroide actual;
    private String ruta;
    private int entregado;

    /** Crea una nave en base con los objetos recibidos y una ruta vacía. */
    public Nave(String nombre, Bateria bateria, Bodega bodega, Asteroide base) {
        this.nombre = nombre;
        this.bateria = bateria;
        this.bodega = bodega;
        this.base = base;
        this.actual = base;
        this.ruta = "";
        this.entregado = 0;
    }

    /**
     * Realiza un salto de coste Conf.COSTE_SALTO por una conexión local 1..4.
     * Rechaza opción inexistente, enlace vacío, falta de enlace de vuelta o
     * energía insuficiente sin cambios. Al llegar al destino añade a ruta
     * la opción local que permite volver al nodo anterior, como un carácter.
     * También registra saltos por lugares ya visitados, sin simplificarlos.
     * Al llegar a la base entrega la carga, repone la batería y vacía la ruta.
     * @param conexion número local entre 1 y 4
     * @return true si se ha realizado el salto
     */
    public boolean saltar(int conexion) {

        Asteroide destino = actual.getConexion(conexion);
        if (destino == null) return false;
        int vuelta = destino.getOpcionHacia(actual);
        if (vuelta == 0 || !bateria.consumir(Conf.COSTE_SALTO)) return false;
        actual = destino;
        ruta += vuelta;
        if (estaEnBase()) {
            entregado += bodega.descargar();
            bateria.recargar(bateria.getCapacidad());
            ruta = "";
        }
        return true;
    }

    /**
     * Rechaza la base o energía insuficiente sin cambiar nada. En cualquier
     * otro asteroide gasta Conf.COSTE_EXTRACCION, aunque esté vacío. El nodo
     * sortea la cantidad según su intervalo efectivo y la resta de su reserva.
     * Solo se almacena si es positiva y cabe completa; en otro caso devuelve
     * false. El mineral descartado y la energía gastada no se recuperan.
     * @return true si el mineral extraído se ha almacenado
     */
    public boolean extraer() {

        if (estaEnBase() || !bateria.consumir(Conf.COSTE_EXTRACCION)) return false;
        int cantidad = actual.intentarExtraccion();
        return bodega.almacenar(cantidad);
    }

    /**
     * Repone energía desde la reserva finita del nodo. Rechaza la base,
     * batería llena o reserva vacía sin cambios. No consume energía.
     * El combustible que no cabe permanece en el asteroide.
     * @return true si se ha incorporado alguna unidad de energía
     */
    public boolean repostar() {

        if (estaEnBase() || bateria.getEspacioDisponible() == 0
                || actual.getCombustible() == 0) return false;
        int cantidad = actual.retirarCombustible(bateria.getEspacioDisponible());
        return bateria.recargar(cantidad) > 0;
    }

    /**
     * Deshace solo el último salto, usando la opción guardada al final de ruta y
     * consumiendo Conf.COSTE_SALTO. Rechaza estar en base, ruta vacía,
     * enlace inexistente o falta de energía sin cambios. Al llegar a base
     * entrega la carga, llena la batería y deja la ruta vacía. Cada ejecución de la opción 7 realiza un solo salto.
     * @return true si se ha deshecho un salto
     */
    public boolean regresarPaso() {

        if (estaEnBase() || ruta.isEmpty()) return false;
        int vuelta = Integer.parseInt(ruta.substring(ruta.length() - 1));
        Asteroide anterior = actual.getConexion(vuelta);
        if (anterior == null || !bateria.consumir(Conf.COSTE_SALTO)) return false;
        actual = anterior;
        ruta = ruta.substring(0, ruta.length() - 1);
        if (estaEnBase()) {
            entregado += bodega.descargar();
            bateria.recargar(bateria.getCapacidad());
            ruta = "";
        }
        return true;
    }

    /** Energía necesaria para recorrer a la inversa todos los saltos guardados. */
    public int getCosteRegreso() {

        return ruta.length() * Conf.COSTE_SALTO;
    }

    /** Indica si la ubicación actual y la base son el mismo objeto. */
    public boolean estaEnBase() {

        return actual == base;
    }

    /** Devuelve el nombre de la nave. */
    public String getNombre() { return nombre; }
    /** Devuelve la referencia al asteroide actual. */
    public Asteroide getActual() { return actual; }
    /** Devuelve la referencia a la batería. */
    public Bateria getBateria() { return bateria; }
    /** Devuelve la referencia a la bodega. */
    public Bodega getBodega() { return bodega; }
    /** Devuelve el historial de opciones locales de regreso. */
    public String getRuta() { return ruta; }
    /** Devuelve las unidades ya entregadas. */
    public int getEntregado() { return entregado; }
    /** Describe el nombre y la ubicación actual. */
    @Override public String toString() { return nombre + " en " + actual; }
}

package edu.masanz.da.ut4.mineria.simulacion;

import edu.masanz.da.ut4.mineria.gui.GUI;
import edu.masanz.da.ut4.mineria.modelo.Asteroide;
import edu.masanz.da.ut4.mineria.modelo.Bateria;
import edu.masanz.da.ut4.mineria.modelo.Bodega;
import edu.masanz.da.ut4.mineria.modelo.Nave;
import edu.masanz.da.ut4.mineria.util.Conf;

/** Simulación automática: el alumnado desarrolla únicamente la toma de decisiones. */
public class Simulador10 {
    /** Ejecuta la estrategia de esta pareja con la configuración escrita en Conf. */
    public static void main(String[] args) {
        try {
            GUI.mostrarTitulo("automático", Conf.UNIVERSO_PREDETERMINADO);
            new Simulador10(Conf.NOMBRE_NAVE, Conf.CAPACIDAD_BODEGA)
                    .resolver(Conf.UNIVERSO_PREDETERMINADO, Conf.TURNOS);
        } catch (IllegalArgumentException | IllegalStateException e) {
            GUI.mostrarError(e.getMessage());
        }
    }

    private String nombre;
    private int capacidadBodega;
    private Nave nave;
    private MotorExpedicion motor;

    /** Crea un simulador con el nombre Equipo y la capacidad predeterminada. */
    public Simulador10() { this("Equipo", Conf.CAPACIDAD_BODEGA); }
    /** Conserva el nombre y utiliza la capacidad predeterminada. */
    public Simulador10(String nombre) { this(nombre, Conf.CAPACIDAD_BODEGA); }
    /** Permite comparar una misma lógica con capacidades de bodega positivas distintas. */
    public Simulador10(String nombre, int capacidadBodega) {
        if (capacidadBodega <= 0) throw new IllegalArgumentException("La capacidad de bodega debe ser positiva.");
        this.nombre = nombre;
        this.capacidadBodega = capacidadBodega;
    }
    /** Devuelve la capacidad configurada para sus partidas. */
    public int getCapacidadBodega() { return capacidadBodega; }

    /**
     * Crea una partida nueva, elige y ejecuta una acción por ronda y devuelve
     * la nave final. Cada llamada reconstruye espacio, nave y motor, incluso
     * si se reutiliza el mismo Simulador10. Con cero rondas devuelve la nave inicial.
     * @param idUniverso ID concreto o selector random, dimi-random, peque-random,
     *                   medio-random, grande-random o gigante-random
     * @param maxRondas presupuesto global no negativo
     * @return la nave de esta simulación, con su estado final y mineral entregado
     */
    public Nave resolver(String idUniverso, int maxRondas) {
        if (maxRondas < 0) throw new IllegalArgumentException("El límite de rondas no puede ser negativo.");
        Espacio espacio = GeneradorEspacio.generar(idUniverso);
        GUI.mostrarMensaje(espacio.toString());
        nave = new Nave(nombre, new Bateria(Conf.CAPACIDAD_ENERGIA),
                new Bodega(capacidadBodega), espacio.getBase());
        motor = new MotorExpedicion(nave, maxRondas);
        while (motor.puedeContinuar()) {
            motor.mostrarEstado();
            int opcion = elegirAccion();
            motor.ejecutarAccion(opcion);
        }
        motor.mostrarResultado();
        return nave;
    }

    /** Devuelve las rondas usadas en la última simulación, o 0 antes de la primera. */
    public int getRondasUtilizadas() { return motor == null ? 0 : motor.getRondasUtilizadas(); }
    /** Devuelve las rondas que quedan, o 0 antes de la primera simulación. */
    public int getRondasRestantes() { return motor == null ? 0 : motor.getRondasRestantes(); }

    /**
     * Decide sin modificar los objetos de la partida ni ejecutar acciones.
     * Puede consultar nave, batería, bodega, asteroides y rondas restantes.
     * Devuelve 1..4 para navegar, 5 para extraer, 6 para repostar,
     * 7 para regresar un salto o 0 para terminar. Puede utilizar auxiliares privados.
     * @return opción que ejecutará el motor en esta ronda
     */
    private int elegirAccion() {
        // TODO 01: Elegir una acción numérica a partir del estado de la nave y las rondas restantes, consultando los objetos sin modificarlos ni ejecutar acciones; se pueden crear los métodos privados necesarios.
        return 0;
    }

}

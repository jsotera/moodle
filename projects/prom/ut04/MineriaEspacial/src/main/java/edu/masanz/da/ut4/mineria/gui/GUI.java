package edu.masanz.da.ut4.mineria.gui;

import java.util.Scanner;

/** Entrada/salida suministrada. Solo recibe datos simples. */
public class GUI {
    private static Scanner scanner = new Scanner(System.in);
    public static final String RESET = "\u001B[0m";
    public static final String ROJO = "\u001B[31m";
    public static final String VERDE = "\u001B[32m";
    public static final String AMARILLO = "\u001B[33m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CIAN = "\u001B[36m";
    public static final String NEGRITA = "\u001B[1m";

    /** Muestra el nombre de la actividad, el modo y el identificador de universo. */
    public static void mostrarTitulo(String modo, String idUniverso) {
        System.out.println(CIAN + NEGRITA + "MINERÍA ESPACIAL | " + modo + " | universo " + idUniverso + RESET);
    }
    /** Encabeza la lista de conexiones locales que facilita el motor. */
    public static void mostrarConexiones() {
        System.out.println(CIAN + "CONEXIONES" + RESET);
    }
    /** Muestra las acciones disponibles después de las conexiones 1..4. */
    public static void mostrarMenu() {
        System.out.println(NEGRITA + "ACCIONES" + RESET);
        System.out.println("  5. Extraer mineral");
        System.out.println("  6. Repostar energía");
        System.out.println("  7. Regresar un salto hacia BASE");
        System.out.println("  8. Mostrar opciones");
        System.out.println("  0. Finalizar la partida");
    }
    /** Lee el texto sin aceptar alias. Intro devuelve vacío; fin de entrada devuelve 0. */
    public static String pedirAccion() {
        System.out.print(CIAN + "Acción: " + RESET);
        if (!scanner.hasNextLine()) return "0";
        return scanner.nextLine().trim();
    }
    /** Separa visualmente dos estados. */
    public static void separador() {
        System.out.println(CIAN + "--------------------------------------------------" + RESET);
    }
    /** Muestra el presupuesto global de turnos. */
    public static void mostrarRondas(int usados, int maximo) {
        System.out.println("Rondas utilizadas: " + usados + "/" + maximo);
    }
    /** Muestra la nave y su energía en verde. */
    public static void mostrarEnergia(String nombre, int energia, int capacidad) {
        System.out.println("Nave: " + nombre + " | " + VERDE + "Energía: " + energia + "/" + capacidad + RESET);
    }
    /** Muestra la bodega en magenta y el mineral ya entregado en amarillo. */
    public static void mostrarCarga(int carga, int capacidad, int entregado) {
        System.out.println(MAGENTA + "Bodega: " + carga + "/" + capacidad + RESET
                + " | " + AMARILLO + "Entregado: " + entregado + RESET);
    }
    /** Muestra ubicación, número de saltos pendientes y coste energético de regreso. */
    public static void mostrarRuta(String asteroide, int saltos, int coste) {
        System.out.println(CIAN + "Ubicación: " + asteroide + RESET
                + " | Regreso: " + saltos + " saltos | " + VERDE + "Energía necesaria: " + coste + RESET);
    }
    /** Muestra una conexión numerada y marca en rojo los huecos sin destino. */
    public static void mostrarConexion(int opcion, String destino) {
        System.out.println("  " + opcion + ". " + (destino == null
                ? ROJO + "Sin conexión" + RESET : CIAN + destino + RESET));
    }
    /** Muestra la reserva restante y el intervalo efectivo del próximo intento. */
    public static void mostrarMineral(int minimo, int maximo, int totalMineral) {
        System.out.println(AMARILLO + "Mineral restante: " + totalMineral
                + " | Extracción por intento: " + minimo + ".." + maximo + RESET);
    }
    /** Muestra la reserva finita de combustible en verde. */
    public static void mostrarCombustible(int cantidad) {
        System.out.println(VERDE + "Combustible disponible: " + cantidad + RESET);
    }
    /** Encabeza el resultado de una acción de partida. */
    public static void mostrarRonda(int turno, String accion) {
        System.out.println(NEGRITA + "Ronda " + turno + " | " + accion + RESET);
    }
    /** Muestra explícitamente las cantidades extraídas, guardadas, perdidas y restantes. */
    public static void mostrarExtraccion(int extraido, int guardado, int descartado, int restante) {
        String color = extraido == 0 || descartado > 0 ? ROJO : MAGENTA;
        System.out.println(color + "Mineral extraído: " + extraido + " | Guardado: " + guardado
                + " | Descartado: " + descartado + RESET);
        if (extraido == 0) mostrarError("El asteroide está vacío: no se obtiene mineral y se gasta energía.");
        else if (descartado > 0) mostrarError("La extracción no cabe completa: se pierde el mineral extraído.");
        System.out.println(AMARILLO + "Mineral restante en el asteroide: " + restante + RESET);
    }
    /** Muestra la energía gastada en una operación y la que queda. */
    public static void mostrarConsumoEnergia(int gastada, int actual) {
        System.out.println(VERDE + "Energía gastada: " + gastada + " | Energía actual: " + actual + RESET);
    }
    /** Muestra cuánto se ha repuesto y qué combustible queda en el asteroide. */
    public static void mostrarRepostaje(int recuperada, int combustibleRestante) {
        System.out.println(VERDE + "Energía recuperada: " + recuperada + " unidades."
                + " Combustible restante en el asteroide: " + combustibleRestante + RESET);
    }
    /** Muestra el destino alcanzado y el coste del salto. */
    public static void mostrarNavegacion(String destino, int coste) {
        System.out.println(CIAN + "Has viajado a " + destino + ". Coste del salto: " + coste + " de energía." + RESET);
    }
    /** Muestra la entrega de mineral y la cantidad exacta de energía repuesta en BASE. */
    public static void mostrarEntrega(int cantidad, int total, int energiaRestablecida) {
        System.out.println(AMARILLO + "BASE: entregadas " + cantidad + " unidades. Total entregado: " + total + RESET);
        System.out.println(VERDE + "Energía restablecida en BASE: " + energiaRestablecida + " unidades. Batería llena." + RESET);
    }
    /** Muestra un error en rojo y restablece el color al terminar. */
    public static void mostrarError(String mensaje) { System.out.println(ROJO + mensaje + RESET); }
    /** Muestra un mensaje informativo. */
    public static void mostrarMensaje(String mensaje) { System.out.println(AMARILLO + mensaje + RESET); }
    /** Muestra la puntuación y la carga que no llegó a BASE. */
    public static void mostrarResultado(int entregado, int sinEntregar) {
        System.out.println(NEGRITA + AMARILLO + "RESULTADO | Mineral entregado: " + entregado + RESET);
        System.out.println(MAGENTA + "Mineral sin entregar: " + sinEntregar + " (no puntúa)" + RESET);
    }
}

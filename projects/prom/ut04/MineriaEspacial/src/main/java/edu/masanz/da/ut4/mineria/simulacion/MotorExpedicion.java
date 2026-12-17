package edu.masanz.da.ut4.mineria.simulacion;

import edu.masanz.da.ut4.mineria.gui.GUI;
import edu.masanz.da.ut4.mineria.modelo.Asteroide;
import edu.masanz.da.ut4.mineria.modelo.Nave;
import edu.masanz.da.ut4.mineria.util.Conf;

/** Motor suministrado: valida y ejecuta una acción por ronda. */
public class MotorExpedicion {
    private Nave nave;
    private int limite;
    private int rondas;
    private boolean finalizada;

    /** Crea un motor para la nave recibida y un límite de rondas no negativo. */
    public MotorExpedicion(Nave nave, int maxRondas) {
        if (nave == null || maxRondas < 0) {
            throw new IllegalArgumentException("Se necesita una nave y un límite de rondas no negativo.");
        }
        this.nave = nave;
        this.limite = maxRondas;
    }

    /** Indica si queda una ronda y la nave puede seguir operando. No modifica nada. */
    public boolean puedeContinuar() {
        return !finalizada && rondas < limite && !( !nave.estaEnBase()
                && nave.getBateria().getEnergia() < Conf.COSTE_SALTO
                && nave.getActual().getCombustible() == 0);
    }

    /** Devuelve cuántas rondas se han utilizado. */
    public int getRondasUtilizadas() { return rondas; }
    /** Devuelve el presupuesto global restante. */
    public int getRondasRestantes() { return Math.max(0, limite - rondas); }

    /**
     * Ejecuta una decisión: 1..4 navegar, 5 extraer, 6 repostar, 7 regresar
     * un salto, 0 finalizar. Cada intento 1..7 y cada opción no válida consume
     * una ronda; 0 finaliza sin consumirla. Si ya terminó, no modifica nada.
     * La opción 8 solo está disponible en la lectura del modo manual.
     */
    public void ejecutarAccion(int opcion) {
        if (!puedeContinuar()) return;
        if (opcion == 0) {
            finalizada = true;
            return;
        }
        if (opcion >= 1 && opcion <= 6) actuar(Integer.toString(opcion));
        else if (opcion == 7) regresarUnPaso();
        else {
            rondas++;
            GUI.mostrarRonda(rondas, "Decisión no válida");
            GUI.mostrarError("La decisión automática debe ser un número del 0 al 7. Se consume una ronda.");
        }
    }

    /** Ejecuta una partida por teclado usando las mismas acciones que la simulación. */
    public Nave ejecutarManual() {
        while (puedeContinuar()) {
            mostrarEstado();
            mostrarOpciones();
            String texto = pedirOpcionValida();
            if ("8".equals(texto)) continue;
            ejecutarAccion(Integer.parseInt(texto));
        }
        mostrarResultado();
        return nave;
    }

    /** Muestra el estado final, la causa del cierre y el mineral entregado. */
    public void mostrarResultado() {
        if (rondas >= limite) GUI.mostrarMensaje("Se ha agotado el presupuesto global de rondas.");
        else if (!finalizada && !puedeContinuar()) {
            GUI.mostrarError("No queda energía para saltar ni combustible local: fin de la partida.");
        }
        mostrarEstado();
        GUI.mostrarResultado(nave.getEntregado(), nave.getBodega().getCarga());
    }

    private boolean esOpcionValida(String opcion) {
        return opcion != null && opcion.matches("[0-8]");
    }

    private String pedirOpcionValida() {
        String opcion = GUI.pedirAccion();
        while (!esOpcionValida(opcion)) {
            GUI.mostrarError("Opción no válida. Introduce un número del 0 al 8.");
            mostrarOpciones();
            opcion = GUI.pedirAccion();
        }
        return opcion;
    }

    private void actuar(String opcion) {
        Asteroide antes = nave.getActual();
        int energiaAntes = nave.getBateria().getEnergia();
        int entregadoAntes = nave.getEntregado();
        int mineralAntes = antes.getTotalMineral();
        int cargaAntes = nave.getBodega().getCarga();
        boolean enBase = nave.estaEnBase();
        rondas++;
        if (opcion.matches("[1-4]")) {
            int conexion = Integer.parseInt(opcion);
            Asteroide destino = antes.getConexion(conexion);
            boolean resultado = nave.saltar(conexion);
            GUI.mostrarRonda(rondas, "Navegación por la opción " + opcion);
            if (resultado) {
                GUI.mostrarNavegacion(nave.getActual().getId(), Conf.COSTE_SALTO);
                informarEntrega(antes, entregadoAntes, energiaAntes);
            } else if (destino == null) {
                GUI.mostrarError("No hay conexión en la opción " + opcion + " de " + antes.getId() + ". No se ha viajado.");
            } else if (energiaAntes < Conf.COSTE_SALTO) {
                GUI.mostrarError("Energía insuficiente para viajar: necesitas " + Conf.COSTE_SALTO + " unidades.");
            } else {
                GUI.mostrarError("No se ha podido realizar el salto.");
            }
        } else if ("5".equals(opcion)) {
            boolean resultado = nave.extraer();
            GUI.mostrarRonda(rondas, "Extracción");
            int gastada = energiaAntes - nave.getBateria().getEnergia();
            if (gastada == Conf.COSTE_EXTRACCION) {
                int extraido = mineralAntes - antes.getTotalMineral();
                int guardado = nave.getBodega().getCarga() - cargaAntes;
                GUI.mostrarExtraccion(extraido, guardado, extraido - guardado, antes.getTotalMineral());
                GUI.mostrarConsumoEnergia(gastada, nave.getBateria().getEnergia());
            } else if (enBase) {
                GUI.mostrarError("En BASE no se puede extraer mineral.");
            } else if (energiaAntes < Conf.COSTE_EXTRACCION) {
                GUI.mostrarError("Energía insuficiente para extraer: necesitas " + Conf.COSTE_EXTRACCION + " unidades.");
            } else if (!resultado) {
                GUI.mostrarError("No se ha realizado la extracción.");
            }
        } else if ("6".equals(opcion)) {
            boolean resultado = nave.repostar();
            GUI.mostrarRonda(rondas, "Repostaje");
            if (resultado) {
                GUI.mostrarRepostaje(nave.getBateria().getEnergia() - energiaAntes, antes.getCombustible());
            } else if (enBase) {
                GUI.mostrarError("En BASE la batería se repone automáticamente al llegar.");
            } else if (antes.getCombustible() == 0) {
                GUI.mostrarError("Este asteroide no tiene combustible disponible.");
            } else if (nave.getBateria().getEspacioDisponible() == 0) {
                GUI.mostrarError("La batería ya está llena: no se puede añadir energía.");
            } else {
                GUI.mostrarError("No se ha realizado el repostaje.");
            }
        }
    }

    private void regresarUnPaso() {
        Asteroide antes = nave.getActual();
        int entregadoAntes = nave.getEntregado();
        int energiaAntes = nave.getBateria().getEnergia();
        boolean enBase = nave.estaEnBase();
        boolean resultado = nave.regresarPaso();
        rondas++;
        GUI.mostrarRonda(rondas, "Regresar un salto");
        if (resultado) {
            GUI.mostrarNavegacion(nave.getActual().getId(), Conf.COSTE_SALTO);
            informarEntrega(antes, entregadoAntes, energiaAntes);
        } else if (enBase) GUI.mostrarError("Ya estás en BASE.");
        else if (energiaAntes < Conf.COSTE_SALTO) {
            GUI.mostrarError("Energía insuficiente para regresar un salto: necesitas " + Conf.COSTE_SALTO + ".");
        } else GUI.mostrarError("No se ha podido realizar el salto de regreso registrado.");
    }

    private void informarEntrega(Asteroide antes, int entregadoAntes, int energiaAntes) {
        if (antes != nave.getActual() && nave.estaEnBase()) {
            int repuesta = nave.getBateria().getEnergia() - (energiaAntes - Conf.COSTE_SALTO);
            GUI.mostrarEntrega(nave.getEntregado() - entregadoAntes, nave.getEntregado(), repuesta);
        }
    }

    public void mostrarEstado() {
        Asteroide nodo = nave.getActual();
        GUI.separador();
        GUI.mostrarRondas(rondas, limite);
        GUI.mostrarEnergia(nave.getNombre(), nave.getBateria().getEnergia(), nave.getBateria().getCapacidad());
        GUI.mostrarCarga(nave.getBodega().getCarga(), nave.getBodega().getCapacidad(), nave.getEntregado());
        GUI.mostrarRuta(nodo.getId(), nave.getRuta().length(), nave.getCosteRegreso());
        GUI.mostrarMineral(nodo.getMinimoExtraccion(), nodo.getMaximoExtraccion(), nodo.getTotalMineral());
        GUI.mostrarCombustible(nodo.getCombustible());
    }

    private void mostrarOpciones() {
        Asteroide nodo = nave.getActual();
        GUI.mostrarConexiones();
        for (int opcion = 1; opcion <= 4; opcion++) {
            Asteroide vecino = nodo.getConexion(opcion);
            GUI.mostrarConexion(opcion, vecino == null ? null : vecino.getId());
        }
        GUI.mostrarMenu();
    }
}

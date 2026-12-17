package edu.masanz.da.ut4.mineria.app;

import edu.masanz.da.ut4.mineria.gui.GUI;
import edu.masanz.da.ut4.mineria.modelo.Bateria;
import edu.masanz.da.ut4.mineria.modelo.Bodega;
import edu.masanz.da.ut4.mineria.modelo.Nave;
import edu.masanz.da.ut4.mineria.simulacion.Espacio;
import edu.masanz.da.ut4.mineria.simulacion.GeneradorEspacio;
import edu.masanz.da.ut4.mineria.simulacion.MotorExpedicion;
import edu.masanz.da.ut4.mineria.util.Conf;

/** Arranque del juego manual con la configuración escrita en Conf. */
public class Main {
    /** Inicia una partida por teclado para conocer las reglas y probar el juego. */
    public static void main(String[] args) {
        try {
            Espacio espacio = GeneradorEspacio.generar(Conf.UNIVERSO_PREDETERMINADO);
            GUI.mostrarTitulo("manual", espacio.getIdUniverso());
            GUI.mostrarMensaje(espacio.toString());
            Nave nave = new Nave(Conf.NOMBRE_NAVE, new Bateria(Conf.CAPACIDAD_ENERGIA),
                    new Bodega(Conf.CAPACIDAD_BODEGA), espacio.getBase());
            new MotorExpedicion(nave, Conf.TURNOS).ejecutarManual();
        } catch (IllegalArgumentException | IllegalStateException e) {
            GUI.mostrarError(e.getMessage());
        }
    }
}

package edu.masanz.da.ut4.mineria.simulacion;

import edu.masanz.da.ut4.mineria.modelo.Asteroide;
import edu.masanz.da.ut4.mineria.util.Conf;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.LinkedHashMap;
import java.util.Map;

/** Cargador suministrado del catálogo de universos almacenados en recursos CSV. */
public class GeneradorEspacio {
    /**
     * Carga un ID concreto o elige uno al azar con random, dimi-random,
     * peque-random, medio-random, grande-random o gigante-random.
     * El espacio devuelto siempre contiene el ID concreto elegido.
     * @param idUniverso ID del catálogo o selector aleatorio
     * @return universo con objetos y recursos nuevos para la partida
     */
    public static Espacio generar(String idUniverso) {
        if (idUniverso == null) throw new IllegalArgumentException("Debes indicar un ID o selector de universo.");
        return switch (idUniverso) {
            case "dimi-random" -> cargarDiminuto();
            case "peque-random" -> cargarPequeno();
            case "medio-random" -> cargarMediano();
            case "grande-random" -> cargarGrande();
            case "gigante-random" -> cargarGigante();
            case "random" -> cargarAleatorio();
            default -> cargar(idUniverso);
        };
    }

    /** Elige con la misma probabilidad uno de los 20 universos diminutos. */
    public static Espacio cargarDiminuto() { return cargarAleatorio("dimi"); }

    /** Elige con la misma probabilidad uno de los 20 universos pequeños. */
    public static Espacio cargarPequeno() { return cargarAleatorio("peque"); }

    /** Elige con la misma probabilidad uno de los 20 universos medianos. */
    public static Espacio cargarMediano() { return cargarAleatorio("medio"); }

    /** Elige con la misma probabilidad uno de los 20 universos grandes. */
    public static Espacio cargarGrande() { return cargarAleatorio("grande"); }

    /** Elige con la misma probabilidad uno de los 20 universos gigantes. */
    public static Espacio cargarGigante() { return cargarAleatorio("gigante"); }

    /** Elige con la misma probabilidad uno de los 100 universos del catálogo. */
    public static Espacio cargarAleatorio() { return cargarAleatorio(null); }

    private static Espacio cargarAleatorio(String prefijo) {
        ArrayList<String> candidatos = new ArrayList<>();
        try (BufferedReader lector = abrir("/universos/indice.csv")) {
            lector.readLine();
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.isBlank()) continue;
                String id = linea.split(";", -1)[0];
                if (prefijo == null || id.startsWith(prefijo + "-")) candidatos.add(id);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se ha podido leer el catálogo.", e);
        }
        if (candidatos.isEmpty()) throw new IllegalStateException("No hay universos disponibles para esa selección.");
        String id = candidatos.get(ThreadLocalRandom.current().nextInt(candidatos.size()));
        return cargar(id);
    }

    /**
     * Carga el mapa y sus recursos iniciales por ID. Crea objetos nuevos cada vez.
     * El ID no fija el azar de las extracciones: cada asteroide usa un Random nuevo.
     * @param idUniverso identificador que figura en indice.csv
     * @return universo listo para una partida nueva
     */
    public static Espacio cargar(String idUniverso) {
        if (idUniverso == null || !idUniverso.matches("(?:dimi|peque|medio|grande|gigante)-[0-9]{4}")) {
            throw new IllegalArgumentException("ID de universo no válido. Usa un ID del catálogo, como dimi-8450. Consulta GeneradorEspacio.listarUniversos().");
        }
        String recurso = "/universos/U-" + idUniverso + ".csv";
        try (BufferedReader lector = abrir(recurso)) {
            String[] meta = lector.readLine().split(";", -1);
            if (meta.length != 5 || !"# universo".equals(meta[0]) || !idUniverso.equals(meta[1])) {
                throw new IllegalStateException("Cabecera de universo no válida.");
            }
            lector.readLine();
            Map<String, Asteroide> nodos = new LinkedHashMap<>();
            Map<String, String[]> filas = new LinkedHashMap<>();
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] datos = linea.split(";", -1);
                if (datos.length != 9 || nodos.containsKey(datos[0])) throw new IllegalStateException("Nodo no válido en " + recurso);
                int total = Integer.parseInt(datos[1]);
                int minimo = Integer.parseInt(datos[2]);
                int maximo = Integer.parseInt(datos[3]);
                int combustible = Integer.parseInt(datos[4]);
                if (total < 0 || combustible < 0 || combustible > Conf.MAX_COMBUSTIBLE_ASTEROIDE || minimo < 0 || maximo < minimo
                        || (total > 0 && minimo < 1)) throw new IllegalStateException("Recursos no válidos en " + datos[0]);
                nodos.put(datos[0], new Asteroide(datos[0], minimo, maximo, total, combustible));
                filas.put(datos[0], datos);
            }
            for (String id : filas.keySet()) {
                Asteroide actual = nodos.get(id);
                String[] datos = filas.get(id);
                for (int opcion = 1; opcion <= 4; opcion++) {
                    String destinoId = datos[4 + opcion];
                    if ("-".equals(destinoId)) continue;
                    Asteroide destino = nodos.get(destinoId);
                    if (destino == null || destino == actual) throw new IllegalStateException("Destino no válido: " + destinoId);
                    int vuelta = buscarVuelta(filas.get(destinoId), id);
                    if (actual.getConexion(opcion) == null) actual.conectar(opcion, destino, vuelta);
                    else if (actual.getConexion(opcion) != destino) throw new IllegalStateException("Conexiones incompatibles.");
                }
            }
            Asteroide base = nodos.get("BASE");
            if (base == null) throw new IllegalStateException("Falta BASE en el universo.");
            int profundidad = calcularProfundidad(base, nodos.size());
            if (profundidad != Integer.parseInt(meta[4])) throw new IllegalStateException("Profundidad del mapa incorrecta.");
            return new Espacio(base, idUniverso, meta[2], meta[3], nodos.size() - 1, profundidad);
        } catch (IOException e) {
            throw new IllegalStateException("No se ha podido leer el universo " + idUniverso, e);
        }
    }

    /** Devuelve el catálogo con los ID, categorías, tamaños y profundidades disponibles. */
    public static String listarUniversos() {
        try (BufferedReader lector = abrir("/universos/indice.csv")) {
            StringBuilder tabla = new StringBuilder("ID             CATEGORÍA   ASTEROIDES PROFUNDIDAD NOMBRE\n");
            lector.readLine();
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] fila = linea.split(";", -1);
                tabla.append(String.format("%-14s %-11s %-10s %-11s %s%n", fila[0], fila[2], fila[3], fila[4], fila[1]));
            }
            return tabla.toString();
        } catch (IOException e) {
            throw new IllegalStateException("No se ha podido leer el catálogo.", e);
        }
    }

    private static BufferedReader abrir(String recurso) {
        InputStream entrada = GeneradorEspacio.class.getResourceAsStream(recurso);
        if (entrada == null) throw new IllegalArgumentException("Universo o catálogo no encontrado: " + recurso + ". Consulta GeneradorEspacio.listarUniversos().");
        return new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
    }

    private static int buscarVuelta(String[] fila, String idOrigen) {
        int vuelta = 0;
        for (int opcion = 1; opcion <= 4; opcion++) {
            if (idOrigen.equals(fila[4 + opcion])) {
                if (vuelta != 0) throw new IllegalStateException("Enlace duplicado hacia " + idOrigen);
                vuelta = opcion;
            }
        }
        if (vuelta == 0) throw new IllegalStateException("Falta el enlace de vuelta hacia " + idOrigen);
        return vuelta;
    }

    private static int calcularProfundidad(Asteroide base, int total) {
        Map<Asteroide, Integer> distancias = new LinkedHashMap<>();
        ArrayDeque<Asteroide> pendientes = new ArrayDeque<>();
        distancias.put(base, 0);
        pendientes.add(base);
        int profundidad = 0;
        while (!pendientes.isEmpty()) {
            Asteroide actual = pendientes.remove();
            int distancia = distancias.get(actual);
            profundidad = Math.max(profundidad, distancia);
            for (int opcion = 1; opcion <= 4; opcion++) {
                Asteroide vecino = actual.getConexion(opcion);
                if (vecino != null && !distancias.containsKey(vecino)) {
                    distancias.put(vecino, distancia + 1);
                    pendientes.add(vecino);
                }
            }
        }
        if (distancias.size() != total) throw new IllegalStateException("Hay asteroides que no se alcanzan desde BASE.");
        return profundidad;
    }
}
